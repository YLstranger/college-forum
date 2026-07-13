package cn.lenmotion.donut.system.service.impl;

import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import cn.lenmotion.donut.core.entity.PageResult;
import cn.lenmotion.donut.core.service.impl.DonutServiceImpl;
import cn.lenmotion.donut.core.utils.AssertUtils;
import cn.lenmotion.donut.core.utils.PageUtils;
import cn.lenmotion.donut.system.entity.po.*;
import cn.lenmotion.donut.system.entity.query.AppChatMessageQuery;
import cn.lenmotion.donut.system.entity.query.AppChatSessionQuery;
import cn.lenmotion.donut.system.entity.request.AppChatMessageRequest;
import cn.lenmotion.donut.system.entity.vo.app.AppChatMessageVO;
import cn.lenmotion.donut.system.entity.vo.app.AppChatSessionVO;
import cn.lenmotion.donut.system.entity.vo.app.AppChatSharedPostVO;
import cn.lenmotion.donut.system.entity.vo.app.AppChatSocketEventVO;
import cn.lenmotion.donut.system.mapper.BbsChatMessageMapper;
import cn.lenmotion.donut.system.mapper.BbsChatSessionMapper;
import cn.lenmotion.donut.system.mapper.BbsForumMapper;
import cn.lenmotion.donut.system.mapper.BbsPostMapper;
import cn.lenmotion.donut.system.service.BbsChatService;
import cn.lenmotion.donut.system.service.SysUserService;
import cn.lenmotion.donut.system.websocket.ChatPublisher;
import cn.lenmotion.donut.system.websocket.ChatSocketPayload;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BbsChatServiceImpl extends DonutServiceImpl<BbsChatSessionMapper, BbsChatSession> implements BbsChatService {

    private static final String USER_STATUS_NORMAL = "0";
    private static final int MESSAGE_TYPE_TEXT = 1;
    private static final int MESSAGE_TYPE_SHARED_POST = 2;
    private static final int MESSAGE_TYPE_REVOKED = 9;
    private static final int BIZ_TYPE_POST = 1;
    private static final int STATUS_PUBLISHED = 2;
    private static final String REVOKED_CONTENT = "你撤回了一条消息";
    private static final String PEER_REVOKED_CONTENT = "对方撤回了一条消息";

    private final BbsChatMessageMapper bbsChatMessageMapper;
    private final BbsChatSessionMapper bbsChatSessionMapper;
    private final BbsPostMapper bbsPostMapper;
    private final BbsForumMapper bbsForumMapper;
    private final SysUserService sysUserService;
    private final ChatPublisher chatPublisher;

    @Override
    public PageResult<AppChatSessionVO> getSessionPage(Long userId, AppChatSessionQuery query) {
        SysUser currentUser = requireUser(userId);
        IPage<BbsChatSession> page = this.page(query.toPage(), Wrappers.<BbsChatSession>lambdaQuery()
                .eq(BbsChatSession::getTenantId, currentUser.getTenantId())
                .eq(BbsChatSession::getUserId, userId)
                .orderByDesc(BbsChatSession::getLastMessageTime)
                .orderByDesc(BbsChatSession::getUpdateTime));

        List<Long> targetUserIds = page.getRecords().stream()
                .map(BbsChatSession::getTargetUserId)
                .distinct()
                .toList();
        Map<Long, SysUser> userMap = getUserMap(targetUserIds);

        List<AppChatSessionVO> records = page.getRecords().stream()
                .map(session -> toSessionVO(session, userMap.get(session.getTargetUserId())))
                .toList();
        return PageUtils.getPageResult(new Page<AppChatSessionVO>(page.getCurrent(), page.getSize(), page.getTotal()).setRecords(records));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PageResult<AppChatMessageVO> getMessagePage(Long userId, Long sessionId, AppChatMessageQuery query) {
        BbsChatSession session = requireOwnedSession(userId, sessionId);
        IPage<BbsChatMessage> page = bbsChatMessageMapper.selectPage(query.toPage(), Wrappers.<BbsChatMessage>lambdaQuery()
                .eq(BbsChatMessage::getTenantId, session.getTenantId())
                .eq(BbsChatMessage::getSessionId, sessionId)
                .orderByDesc(BbsChatMessage::getCreateTime));

        List<BbsChatMessage> records = page.getRecords();
        Collections.reverse(records);

        List<Long> userIds = records.stream()
                .flatMap(item -> java.util.stream.Stream.of(item.getSenderId(), item.getReceiverId()))
                .distinct()
                .toList();
        Map<Long, SysUser> userMap = getUserMap(userIds);

        List<AppChatMessageVO> voList = records.stream()
                .map(item -> toMessageVO(item, userMap.get(item.getSenderId()), userId))
                .toList();

        markSessionRead(session, userId);
        return PageUtils.getPageResult(new Page<AppChatMessageVO>(page.getCurrent(), page.getSize(), page.getTotal()).setRecords(voList));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean readSession(Long userId, Long sessionId) {
        BbsChatSession session = requireOwnedSession(userId, sessionId);
        markSessionRead(session, userId);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteSession(Long userId, Long sessionId) {
        BbsChatSession session = requireOwnedSession(userId, sessionId);
        bbsChatMessageMapper.delete(Wrappers.<BbsChatMessage>lambdaQuery()
                .eq(BbsChatMessage::getSessionId, session.getId()));
        return this.removeById(session.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppChatMessageVO sendMessage(Long userId, AppChatMessageRequest request) {
        // 校验发送方用户是否存在，并检查消息内容不能为空
        SysUser sender = requireUser(userId);
        AssertUtils.notBlank(request.getContent(), "消息内容不能为空");

        // 获取发送方会话，并校验接收方用户信息
        BbsChatSession senderSession = resolveSenderSession(sender, userId, request);
        SysUser targetUser = requireUser(senderSession.getTargetUserId());

        // 校验租户一致，避免跨租户发送私聊消息
        AssertUtils.equals(sender.getTenantId(), targetUser.getTenantId(), "不能跨租户发送消息");

        // 获取或创建接收方视角下的会话记录
        BbsChatSession receiverSession = getOrCreateSession(sender.getTenantId(), targetUser.getId(), userId);

        // 处理消息内容、消息类型和发送时间
        String content = request.getContent().trim();
        Integer messageType = ObjUtil.defaultIfNull(request.getMessageType(), MESSAGE_TYPE_TEXT);
        LocalDateTime now = LocalDateTime.now();

        // 分别构建发送方和接收方的消息记录
        // 发送方消息用于自己聊天详情展示，接收方消息用于对方聊天详情展示
        BbsChatMessage senderMessage = buildMessage(sender.getTenantId(), senderSession.getId(), userId,
                targetUser.getId(), content, messageType, true, now);
        BbsChatMessage receiverMessage = buildMessage(sender.getTenantId(), receiverSession.getId(), userId,
                targetUser.getId(), content, messageType, false, now);

        // 保存双方视角下的消息记录
        bbsChatMessageMapper.insert(senderMessage);
        bbsChatMessageMapper.insert(receiverMessage);

        // 更新双方会话摘要、最后消息时间和未读数
        // 发送方未读数为0，接收方未读数加1
        updateSession(senderSession.getId(), content, now, 0);
        updateSession(receiverSession.getId(), content, now,
                ObjUtil.defaultIfNull(receiverSession.getUnreadCount(), 0) + 1);

        // 同步更新内存中的会话对象，方便后续实时推送使用
        senderSession.setLastMessage(content);
        senderSession.setLastMessageTime(now);
        senderSession.setUnreadCount(0);

        receiverSession.setLastMessage(content);
        receiverSession.setLastMessageTime(now);
        receiverSession.setUnreadCount(ObjUtil.defaultIfNull(receiverSession.getUnreadCount(), 0) + 1);

        // 推送实时消息事件，更新双方会话列表、聊天详情或未读状态
        pushRealtimeEvents(sender, targetUser, senderSession, receiverSession, senderMessage, receiverMessage, userId);

        // 返回发送方视角下的消息数据
        return toMessageVO(senderMessage, sender, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppChatMessageVO sendSharedPostMessage(Long userId, Long targetUserId, Long postId, String shareNote) {
        SysUser sender = requireUser(userId);
        AssertUtils.notNull(targetUserId, "目标用户不能为空");
        AssertUtils.notEquals(userId, targetUserId, "不能给自己发送消息");

        SysUser targetUser = requireUser(targetUserId);
        AssertUtils.equals(sender.getTenantId(), targetUser.getTenantId(), "不能跨租户发送消息");
        BbsPost post = requirePublishedPost(sender.getTenantId(), postId);

        BbsChatSession senderSession = getOrCreateSession(sender.getTenantId(), userId, targetUserId);
        BbsChatSession receiverSession = getOrCreateSession(sender.getTenantId(), targetUserId, userId);
        String messagePreview = buildSharedPostPreview(post);
        String normalizedShareNote = StrUtil.blankToDefault(StrUtil.trim(shareNote), null);
        LocalDateTime now = LocalDateTime.now();

        BbsChatMessage senderMessage = buildMessage(sender.getTenantId(), senderSession.getId(), userId, targetUserId,
                StrUtil.blankToDefault(normalizedShareNote, messagePreview), MESSAGE_TYPE_SHARED_POST, true, now);
        senderMessage.setBizType(BIZ_TYPE_POST);
        senderMessage.setBizId(postId);

        BbsChatMessage receiverMessage = buildMessage(sender.getTenantId(), receiverSession.getId(), userId, targetUserId,
                StrUtil.blankToDefault(normalizedShareNote, messagePreview), MESSAGE_TYPE_SHARED_POST, false, now);
        receiverMessage.setBizType(BIZ_TYPE_POST);
        receiverMessage.setBizId(postId);

        bbsChatMessageMapper.insert(senderMessage);
        bbsChatMessageMapper.insert(receiverMessage);

        updateSession(senderSession.getId(), messagePreview, now, 0);
        updateSession(receiverSession.getId(), messagePreview, now, ObjUtil.defaultIfNull(receiverSession.getUnreadCount(), 0) + 1);

        senderSession.setLastMessage(messagePreview);
        senderSession.setLastMessageTime(now);
        senderSession.setUnreadCount(0);
        receiverSession.setLastMessage(messagePreview);
        receiverSession.setLastMessageTime(now);
        receiverSession.setUnreadCount(ObjUtil.defaultIfNull(receiverSession.getUnreadCount(), 0) + 1);

        pushRealtimeEvents(sender, targetUser, senderSession, receiverSession, senderMessage, receiverMessage, userId);

        return toMessageVO(senderMessage, sender, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean revokeMessage(Long userId, Long messageId) {
        BbsChatMessage senderMessage = bbsChatMessageMapper.selectById(messageId);
        AssertUtils.notNull(senderMessage, "消息不存在");
        AssertUtils.equals(senderMessage.getSenderId(), userId, "只能撤回自己发送的消息");
        AssertUtils.notEquals(senderMessage.getMessageType(), MESSAGE_TYPE_REVOKED, "该消息已撤回");

        BbsChatSession senderSession = requireOwnedSession(userId, senderMessage.getSessionId());
        BbsChatSession receiverSession = getOrCreateSession(senderSession.getTenantId(), senderSession.getTargetUserId(), senderSession.getUserId());
        BbsChatMessage receiverMessage = bbsChatMessageMapper.selectOne(Wrappers.<BbsChatMessage>lambdaQuery()
                .eq(BbsChatMessage::getSessionId, receiverSession.getId())
                .eq(BbsChatMessage::getSenderId, senderMessage.getSenderId())
                .eq(BbsChatMessage::getReceiverId, senderMessage.getReceiverId())
                .eq(BbsChatMessage::getCreateTime, senderMessage.getCreateTime())
                .eq(BbsChatMessage::getDeleted, false)
                .last(" limit 1 "));

        updateRevokedMessage(senderMessage.getId(), REVOKED_CONTENT);
        if (receiverMessage != null) {
            updateRevokedMessage(receiverMessage.getId(), PEER_REVOKED_CONTENT);
        }

        refreshSessionLastMessageAfterRevoke(senderSession.getId());
        refreshSessionLastMessageAfterRevoke(receiverSession.getId());

        SysUser sender = requireUser(userId);
        SysUser targetUser = requireUser(senderSession.getTargetUserId());

        AppChatSocketEventVO senderEvent = new AppChatSocketEventVO();
        senderEvent.setType(AppChatSocketEventVO.TYPE_REVOKE);
        senderEvent.setMessage(toMessageVO(bbsChatMessageMapper.selectById(senderMessage.getId()), sender, userId));
        publishChatEvent(userId, senderEvent);

        if (receiverMessage != null) {
            AppChatSocketEventVO receiverEvent = new AppChatSocketEventVO();
            receiverEvent.setType(AppChatSocketEventVO.TYPE_REVOKE);
            receiverEvent.setMessage(toMessageVO(bbsChatMessageMapper.selectById(receiverMessage.getId()), sender, targetUser.getId()));
            publishChatEvent(targetUser.getId(), receiverEvent);
        }

        AppChatSocketEventVO senderSessionEvent = new AppChatSocketEventVO();
        senderSessionEvent.setType(AppChatSocketEventVO.TYPE_SESSION_UPDATE);
        senderSessionEvent.setSession(toSessionVO(this.getById(senderSession.getId()), targetUser));
        publishChatEvent(userId, senderSessionEvent);

        AppChatSocketEventVO receiverSessionEvent = new AppChatSocketEventVO();
        receiverSessionEvent.setType(AppChatSocketEventVO.TYPE_SESSION_UPDATE);
        receiverSessionEvent.setSession(toSessionVO(this.getById(receiverSession.getId()), sender));
        publishChatEvent(targetUser.getId(), receiverSessionEvent);
        return true;
    }

    private void pushRealtimeEvents(SysUser sender, SysUser targetUser, BbsChatSession senderSession, BbsChatSession receiverSession,
                                    BbsChatMessage senderMessage, BbsChatMessage receiverMessage, Long currentUserId) {
        AppChatSocketEventVO senderMessageEvent = new AppChatSocketEventVO();
        senderMessageEvent.setType(AppChatSocketEventVO.TYPE_MESSAGE);
        senderMessageEvent.setMessage(toMessageVO(senderMessage, sender, currentUserId));
        publishChatEvent(currentUserId, senderMessageEvent);

        AppChatSocketEventVO senderSessionEvent = new AppChatSocketEventVO();
        senderSessionEvent.setType(AppChatSocketEventVO.TYPE_SESSION_UPDATE);
        senderSessionEvent.setSession(toSessionVO(senderSession, targetUser));
        publishChatEvent(currentUserId, senderSessionEvent);

        AppChatSocketEventVO receiverMessageEvent = new AppChatSocketEventVO();
        receiverMessageEvent.setType(AppChatSocketEventVO.TYPE_MESSAGE);
        receiverMessageEvent.setMessage(toMessageVO(receiverMessage, sender, targetUser.getId()));
        publishChatEvent(targetUser.getId(), receiverMessageEvent);

        AppChatSocketEventVO receiverSessionEvent = new AppChatSocketEventVO();
        receiverSessionEvent.setType(AppChatSocketEventVO.TYPE_SESSION_UPDATE);
        receiverSessionEvent.setSession(toSessionVO(receiverSession, sender));
        publishChatEvent(targetUser.getId(), receiverSessionEvent);
    }

    private void publishChatEvent(Long userId, AppChatSocketEventVO event) {
        ChatSocketPayload payload = new ChatSocketPayload();
        payload.setUserId(userId);
        payload.setEvent(event);
        chatPublisher.publish(payload);
    }

    private BbsChatSession resolveSenderSession(SysUser sender, Long userId, AppChatMessageRequest request) {
        if (request.getSessionId() != null) {
            return requireOwnedSession(userId, request.getSessionId());
        }
        AssertUtils.notNull(request.getTargetUserId(), "目标用户不能为空");
        AssertUtils.notEquals(userId, request.getTargetUserId(), "不能给自己发送消息");
        return getOrCreateSession(sender.getTenantId(), userId, request.getTargetUserId());
    }

    private BbsChatSession requireOwnedSession(Long userId, Long sessionId) {
        BbsChatSession session = this.getById(sessionId);
        AssertUtils.notNull(session, "会话不存在");
        AssertUtils.equals(session.getUserId(), userId, "无权访问该会话");
        return session;
    }

    private void markSessionRead(BbsChatSession session, Long userId) {
        int updatedCount = bbsChatMessageMapper.update(null, Wrappers.<BbsChatMessage>lambdaUpdate()
                .eq(BbsChatMessage::getSessionId, session.getId())
                .eq(BbsChatMessage::getReceiverId, userId)
                .eq(BbsChatMessage::getIsRead, false)
                .set(BbsChatMessage::getIsRead, true));
        updateSession(session.getId(), session.getLastMessage(), session.getLastMessageTime(), 0);
        if (updatedCount > 0) {
            publishReadEvent(session, userId);
        }
    }

    private void publishReadEvent(BbsChatSession session, Long readerId) {
        BbsChatSession peerSession = getOrCreateSession(session.getTenantId(), session.getTargetUserId(), session.getUserId());
        AppChatSocketEventVO readEvent = new AppChatSocketEventVO();
        readEvent.setType(AppChatSocketEventVO.TYPE_READ);
        readEvent.setSessionId(peerSession.getId());
        readEvent.setReaderId(readerId);
        publishChatEvent(session.getTargetUserId(), readEvent);
    }

    private void updateSession(Long sessionId, String lastMessage, LocalDateTime lastMessageTime, Integer unreadCount) {
        BbsChatSession update = new BbsChatSession();
        update.setId(sessionId);
        update.setLastMessage(lastMessage);
        update.setLastMessageTime(lastMessageTime);
        update.setUnreadCount(unreadCount);
        this.updateById(update);
    }

    private void updateRevokedMessage(Long messageId, String content) {
        BbsChatMessage update = new BbsChatMessage();
        update.setId(messageId);
        update.setContent(content);
        update.setMessageType(MESSAGE_TYPE_REVOKED);
        update.setBizType(null);
        update.setBizId(null);
        bbsChatMessageMapper.updateById(update);
    }

    private void refreshSessionLastMessageAfterRevoke(Long sessionId) {
        BbsChatSession session = this.getById(sessionId);
        if (session == null) {
            return;
        }
        BbsChatMessage latestMessage = bbsChatMessageMapper.selectOne(Wrappers.<BbsChatMessage>lambdaQuery()
                .eq(BbsChatMessage::getSessionId, sessionId)
                .eq(BbsChatMessage::getDeleted, false)
                .orderByDesc(BbsChatMessage::getCreateTime)
                .last(" limit 1 "));
        String lastMessage = latestMessage != null ? latestMessage.getContent() : null;
        LocalDateTime lastMessageTime = latestMessage != null ? latestMessage.getCreateTime() : null;
        updateSession(sessionId, lastMessage, lastMessageTime, session.getUnreadCount());
    }

    private BbsChatMessage buildMessage(Long tenantId, Long sessionId, Long senderId, Long receiverId, String content,
                                        Integer messageType, Boolean isRead, LocalDateTime createTime) {
        BbsChatMessage message = new BbsChatMessage();
        message.setSessionId(sessionId);
        message.setSenderId(senderId);
        message.setReceiverId(receiverId);
        message.setContent(content);
        message.setMessageType(messageType);
        message.setIsRead(isRead);
        message.setCreateTime(createTime);
        return message;
    }

    private BbsChatSession getOrCreateSession(Long tenantId, Long userId, Long targetUserId) {
        BbsChatSession session = bbsChatSessionMapper.selectAnyStateSession(tenantId, userId, targetUserId);
        if (session != null) {
            if (Boolean.TRUE.equals(session.getDeleted())) {
                bbsChatSessionMapper.restoreDeletedSession(session.getId());
                session.setDeleted(Boolean.FALSE);
                session.setUnreadCount(0);
            }
            return session;
        }
        BbsChatSession created = new BbsChatSession();
        created.setUserId(userId);
        created.setTargetUserId(targetUserId);
        created.setUnreadCount(0);
        created.setDeleted(Boolean.FALSE);
        created.setUpdateTime(LocalDateTime.now());
        this.save(created);
        return created;
    }

    private AppChatSessionVO toSessionVO(BbsChatSession session, SysUser targetUser) {
        AppChatSessionVO vo = new AppChatSessionVO();
        vo.setId(session.getId());
        vo.setTargetUserId(session.getTargetUserId());
        vo.setLastMessage(session.getLastMessage());
        vo.setLastMessageTime(session.getLastMessageTime());
        vo.setUnreadCount(ObjUtil.defaultIfNull(session.getUnreadCount(), 0));
        if (targetUser != null) {
            vo.setTargetUserName(StrUtil.blankToDefault(targetUser.getNickName(), targetUser.getUsername()));
            vo.setTargetUserAvatar(targetUser.getAvatar());
            vo.setTargetUserBio(StrUtil.blankToDefault(targetUser.getRemark(), "这个同学还没有留下简介"));
            vo.setTargetUserMajor(StrUtil.blankToDefault(targetUser.getUserCode(), "校园好友"));
        }
        return vo;
    }

    private AppChatMessageVO toMessageVO(BbsChatMessage message, SysUser sender, Long currentUserId) {
        AppChatMessageVO vo = new AppChatMessageVO();
        vo.setId(message.getId());
        vo.setSessionId(message.getSessionId());
        vo.setSenderId(message.getSenderId());
        vo.setReceiverId(message.getReceiverId());
        vo.setContent(message.getContent());
        vo.setMessageType(message.getMessageType());
        vo.setBizType(message.getBizType());
        vo.setBizId(message.getBizId());
        vo.setSharedPost(resolveSharedPost(message));
        vo.setIsRead(Boolean.TRUE.equals(message.getIsRead()));
        vo.setSelf(message.getSenderId() != null && message.getSenderId().equals(currentUserId));
        vo.setCreateTime(message.getCreateTime());
        if (sender != null) {
            vo.setSenderName(StrUtil.blankToDefault(sender.getNickName(), sender.getUsername()));
            vo.setSenderAvatar(sender.getAvatar());
        }
        return vo;
    }

    private Map<Long, SysUser> getUserMap(List<Long> userIds) {
        if (userIds.isEmpty()) {
            return Map.of();
        }
        return sysUserService.list(Wrappers.<SysUser>lambdaQuery()
                        .in(SysUser::getId, userIds)
                        .eq(SysUser::getDeleted, 0)
                        .eq(SysUser::getStatus, USER_STATUS_NORMAL))
                .stream()
                .collect(Collectors.toMap(SysUser::getId, Function.identity()));
    }

    private SysUser requireUser(Long userId) {
        SysUser user = sysUserService.getById(userId);
        AssertUtils.notNull(user, "用户不存在");
        AssertUtils.equals(user.getDeleted(), 0, "用户不存在");
        return user;
    }

    private BbsPost requirePublishedPost(Long tenantId, Long postId) {
        BbsPost post = bbsPostMapper.selectById(postId);
        AssertUtils.notNull(post, "帖子不存在");
        AssertUtils.equals(post.getTenantId(), tenantId, "帖子不存在");
        AssertUtils.equals(post.getStatus(), STATUS_PUBLISHED, "帖子不存在或不可操作");
        return post;
    }

    private String buildSharedPostPreview(BbsPost post) {
        return "[帖子] " + StrUtil.blankToDefault(post.getTitle(), "校园帖子");
    }

    private AppChatSharedPostVO resolveSharedPost(BbsChatMessage message) {
        if (!Objects.equals(message.getMessageType(), MESSAGE_TYPE_SHARED_POST)
                || !Objects.equals(message.getBizType(), BIZ_TYPE_POST)
                || message.getBizId() == null) {
            return null;
        }
        BbsPost post = bbsPostMapper.selectById(message.getBizId());
        if (post == null || !Objects.equals(post.getStatus(), STATUS_PUBLISHED)) {
            return null;
        }
        AppChatSharedPostVO vo = new AppChatSharedPostVO();
        vo.setPostId(post.getId());
        vo.setTitle(StrUtil.blankToDefault(post.getTitle(), "校园帖子"));
        vo.setSummary(StrUtil.maxLength(StrUtil.blankToDefault(post.getContent(), ""), 56));
        vo.setCoverImage(post.getCoverImage());
        if (post.getForumId() != null) {
            BbsForum forum = bbsForumMapper.selectById(post.getForumId());
            if (forum != null) {
                vo.setForumName(forum.getForumName());
            }
        }
        Long authorId = StrUtil.isNumeric(post.getCreateBy()) ? Long.valueOf(post.getCreateBy()) : null;
        if (authorId != null) {
            SysUser author = sysUserService.getById(authorId);
            if (author != null) {
                vo.setAuthorName(StrUtil.blankToDefault(author.getNickName(), author.getUsername()));
            }
        }
        return vo;
    }
}
