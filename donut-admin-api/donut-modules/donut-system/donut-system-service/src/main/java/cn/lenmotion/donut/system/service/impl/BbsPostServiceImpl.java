package cn.lenmotion.donut.system.service.impl;

import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import cn.lenmotion.donut.core.entity.BaseUpdateStatus;
import cn.lenmotion.donut.core.service.impl.DonutServiceImpl;
import cn.lenmotion.donut.core.utils.AssertUtils;
import cn.lenmotion.donut.system.entity.converter.BbsPostConverter;
import cn.lenmotion.donut.system.entity.po.*;
import cn.lenmotion.donut.system.entity.query.AppPostQuery;
import cn.lenmotion.donut.system.entity.query.BbsPostQuery;
import cn.lenmotion.donut.system.entity.request.AppPostRequest;
import cn.lenmotion.donut.system.entity.request.AppPostShareRequest;
import cn.lenmotion.donut.system.entity.request.BbsPostRequest;
import cn.lenmotion.donut.system.entity.vo.app.*;
import cn.lenmotion.donut.system.mapper.*;
import cn.lenmotion.donut.system.service.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BbsPostServiceImpl extends DonutServiceImpl<BbsPostMapper, BbsPost> implements BbsPostService {

    private static final int STATUS_DRAFT = 0;
    private static final int STATUS_PENDING = 1;
    private static final int STATUS_PUBLISHED = 2;
    private static final String HOT_SCORE_SQL = "("
            + "COALESCE(comment_count, 0) * 5"
            + " + COALESCE(like_count, 0) * 3"
            + " + COALESCE(view_count, 0) * 0.2"
            + " + (SELECT COUNT(1) FROM bbs_post_collect c WHERE c.tenant_id = bbs_post.tenant_id AND c.post_id = bbs_post.id) * 4"
            + " + (SELECT COUNT(1) FROM bbs_post_share s WHERE s.tenant_id = bbs_post.tenant_id AND s.post_id = bbs_post.id) * 6"
            + " + CASE WHEN is_essence = 1 THEN 20 ELSE 0 END"
            + " + CASE WHEN is_top = 1 THEN 12 ELSE 0 END"
            + ") / POW(GREATEST(TIMESTAMPDIFF(HOUR, create_time, NOW()), 1), 0.35)";

    private final SysUserService sysUserService;
    private final BbsForumMapper bbsForumMapper;
    private final BbsUserFollowService bbsUserFollowService;
    private final BbsNoticeService bbsNoticeService;
    private final BbsChatService bbsChatService;
    private final BbsPostLikeMapper bbsPostLikeMapper;
    private final BbsPostCollectMapper bbsPostCollectMapper;
    private final BbsPostShareMapper bbsPostShareMapper;
    private final BbsPostVisitMapper bbsPostVisitMapper;
    private final BbsUserProfileMapper bbsUserProfileMapper;

    @Override
    public IPage<BbsPost> selectPageList(BbsPostQuery query) {
        String status = query.getStatus();
        Integer statusCode = ObjUtil.isNotEmpty(status) ? Integer.valueOf(status) : null;
        LambdaQueryWrapper<BbsPost> queryWrapper = Wrappers.<BbsPost>lambdaQuery();
        queryWrapper
                .eq(ObjUtil.isNotEmpty(query.getTenantId()), BbsPost::getTenantId, query.getTenantId())
                .eq(ObjUtil.isNotEmpty(query.getForumId()), BbsPost::getForumId, query.getForumId())
                .like(ObjUtil.isNotEmpty(query.getTitle()), BbsPost::getTitle, query.getTitle())
                .eq(ObjUtil.isNotEmpty(query.getContent()), BbsPost::getContent, query.getContent())
                .eq(ObjUtil.isNotEmpty(query.getContentHtml()), BbsPost::getContentHtml, query.getContentHtml())
                .eq(ObjUtil.isNotEmpty(query.getCoverImage()), BbsPost::getCoverImage, query.getCoverImage())
                .eq(ObjUtil.isNotEmpty(query.getViewCount()), BbsPost::getViewCount, query.getViewCount())
                .eq(ObjUtil.isNotEmpty(query.getLikeCount()), BbsPost::getLikeCount, query.getLikeCount())
                .eq(ObjUtil.isNotEmpty(query.getCommentCount()), BbsPost::getCommentCount, query.getCommentCount())
                .eq(ObjUtil.isNotEmpty(query.getIsTop()), BbsPost::getIsTop, query.getIsTop())
                .eq(ObjUtil.isNotEmpty(query.getIsEssence()), BbsPost::getIsEssence, query.getIsEssence())
                .eq(ObjUtil.isNotEmpty(query.getAuditUserId()), BbsPost::getAuditUserId, query.getAuditUserId())
                .eq(ObjUtil.isNotEmpty(query.getAuditTime()), BbsPost::getAuditTime, query.getAuditTime())
                .eq(ObjUtil.isNotEmpty(query.getAuditRemark()), BbsPost::getAuditRemark, query.getAuditRemark())
                .eq(ObjUtil.isNotEmpty(statusCode), BbsPost::getStatus, statusCode)
                .orderByDesc(BbsPost::getCreateTime);
        IPage<BbsPost> page = this.page(query.toPage(), queryWrapper);
        fillForumName(page.getRecords());
        return page;
    }

    @Override
    public Boolean saveOrUpdate(BbsPostRequest request) {
        BbsPost oldPost = request.getId() == null ? null : this.getById(request.getId());
        BbsPost bbsPost = BbsPostConverter.INSTANCE.toPo(request);
        boolean result = super.saveOrUpdate(bbsPost);
        if (result) {
            refreshForumPostCount(oldPost == null ? null : oldPost.getForumId());
            refreshForumPostCount(bbsPost.getForumId());
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateStatus(BaseUpdateStatus request) {
        BbsPost oldPost = this.getById(request.getId());
        boolean result = super.updateStatus(request);
        if (result && oldPost != null) {
            refreshForumPostCount(oldPost.getForumId());
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeByIds(Collection<?> list) {
        List<Serializable> ids = list.stream()
                .filter(Objects::nonNull)
                .map(item -> (Serializable) item)
                .toList();
        List<BbsPost> posts = this.listByIds(ids);
        boolean result = super.removeByIds(list);
        if (result) {
            Set<Long> forumIds = posts.stream()
                    .map(BbsPost::getForumId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toCollection(HashSet::new));
            forumIds.forEach(this::refreshForumPostCount);
        }
        return result;
    }

    @Override
    public IPage<AppPostListVO> selectAppPage(AppPostQuery query, Long currentUserId) {
        IPage<BbsPost> page = this.page(query.toPage(), buildAppQuery(query, null, true, true));
        return copyPage(page, toListVOList(page.getRecords(), currentUserId));
    }

    @Override
    public IPage<AppPostListVO> selectMyPostPage(Long userId, AppPostQuery query) {
        IPage<BbsPost> page = this.page(query.toPage(), buildAppQuery(query, String.valueOf(userId), false, false));
        return copyPage(page, toListVOList(page.getRecords(), userId));
    }

    @Override
    public IPage<AppPostListVO> selectMyCollectPage(Long userId, AppPostQuery query) {
        IPage<BbsPostCollect> collectPage = bbsPostCollectMapper.selectPage(query.toPage(), Wrappers.<BbsPostCollect>lambdaQuery()
                .eq(BbsPostCollect::getUserId, userId)
                .orderByDesc(BbsPostCollect::getCreateTime));
        List<Long> postIds = collectPage.getRecords().stream()
                .map(BbsPostCollect::getPostId)
                .filter(Objects::nonNull)
                .toList();
        if (postIds.isEmpty()) {
            return new Page<AppPostListVO>(collectPage.getCurrent(), collectPage.getSize(), collectPage.getTotal())
                    .setRecords(List.of());
        }
        Map<Long, BbsPost> postMap = this.listByIds(postIds).stream()
                .filter(post -> Objects.equals(post.getStatus(), STATUS_PUBLISHED))
                .collect(Collectors.toMap(BbsPost::getId, Function.identity()));
        List<BbsPost> orderedPosts = postIds.stream()
                .map(postMap::get)
                .filter(Objects::nonNull)
                .toList();
        return new Page<AppPostListVO>(collectPage.getCurrent(), collectPage.getSize(), collectPage.getTotal())
                .setRecords(toListVOList(orderedPosts, userId));
    }

    @Override
    public IPage<AppPostListVO> selectMyLikePage(Long userId, AppPostQuery query) {
        IPage<BbsPostLike> likePage = bbsPostLikeMapper.selectPage(query.toPage(), Wrappers.<BbsPostLike>lambdaQuery()
                .eq(BbsPostLike::getUserId, userId)
                .orderByDesc(BbsPostLike::getCreateTime));
        List<Long> postIds = likePage.getRecords().stream()
                .map(BbsPostLike::getPostId)
                .filter(Objects::nonNull)
                .toList();
        if (postIds.isEmpty()) {
            return new Page<AppPostListVO>(likePage.getCurrent(), likePage.getSize(), likePage.getTotal())
                    .setRecords(List.of());
        }
        Map<Long, BbsPost> postMap = this.listByIds(postIds).stream()
                .filter(post -> Objects.equals(post.getStatus(), STATUS_PUBLISHED))
                .collect(Collectors.toMap(BbsPost::getId, Function.identity()));
        List<BbsPost> orderedPosts = postIds.stream()
                .map(postMap::get)
                .filter(Objects::nonNull)
                .toList();
        return new Page<AppPostListVO>(likePage.getCurrent(), likePage.getSize(), likePage.getTotal())
                .setRecords(toListVOList(orderedPosts, userId));
    }

    @Override
    public IPage<AppPostListVO> selectMyReceivedLikePage(Long userId, AppPostQuery query) {
        List<BbsPost> ownPosts = this.list(Wrappers.<BbsPost>lambdaQuery()
                .eq(BbsPost::getCreateBy, String.valueOf(userId))
                .eq(BbsPost::getStatus, STATUS_PUBLISHED)
                .gt(BbsPost::getLikeCount, 0));
        if (ownPosts.isEmpty()) {
            return new Page<AppPostListVO>(query.getPageNum(), query.getPageSize(), 0).setRecords(List.of());
        }

        List<Long> postIds = ownPosts.stream()
                .map(BbsPost::getId)
                .filter(Objects::nonNull)
                .toList();
        if (postIds.isEmpty()) {
            return new Page<AppPostListVO>(query.getPageNum(), query.getPageSize(), 0).setRecords(List.of());
        }

        Map<Long, LocalDateTime> latestLikeTimeMap = new HashMap<>();
        bbsPostLikeMapper.selectList(Wrappers.<BbsPostLike>lambdaQuery()
                        .in(BbsPostLike::getPostId, postIds)
                        .orderByDesc(BbsPostLike::getCreateTime))
                .forEach(item -> {
                    if (item.getPostId() == null || item.getCreateTime() == null) {
                        return;
                    }
                    latestLikeTimeMap.putIfAbsent(item.getPostId(), item.getCreateTime());
                });

        List<BbsPost> orderedPosts = ownPosts.stream()
                .sorted(Comparator
                        .comparing((BbsPost item) -> latestLikeTimeMap.getOrDefault(item.getId(), item.getCreateTime()), Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(BbsPost::getLikeCount, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(BbsPost::getCreateTime, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();

        long total = orderedPosts.size();
        long fromIndex = Math.max((query.getPageNum() - 1) * query.getPageSize(), 0);
        long toIndex = Math.min(fromIndex + query.getPageSize(), total);
        List<BbsPost> pageRecords = fromIndex >= total ? List.of() : orderedPosts.subList((int) fromIndex, (int) toIndex);

        return new Page<AppPostListVO>(query.getPageNum(), query.getPageSize(), total)
                .setRecords(toListVOList(pageRecords, userId));
    }

    @Override
    public AppPostDetailVO getAppDetail(Long id, Long currentUserId) {
        BbsPost post = this.getById(id);
        if (post == null) {
            return null;
        }

        Long authorId = post.getCreateBy() != null && StrUtil.isNumeric(post.getCreateBy())
                ? Long.valueOf(post.getCreateBy())
                : null;
        boolean isOwner = currentUserId != null && Objects.equals(currentUserId, authorId);
        boolean published = Objects.equals(post.getStatus(), STATUS_PUBLISHED);
        if (!published && !isOwner) {
            return null;
        }

        if (published) {
            BbsPost update = new BbsPost();
            update.setId(id);
            update.setViewCount(defaultInt(post.getViewCount()) + 1);
            this.updateById(update);
            post.setViewCount(update.getViewCount());
            recordPostVisit(post, currentUserId, isOwner);
        }

        Set<Long> followedAuthorIds = getFollowedAuthorIds(currentUserId, authorId != null ? List.of(authorId) : List.of());
        AppPostListVO listVO = toListVO(post, Map.of(), Map.of(), currentUserId, followedAuthorIds);
        AppPostDetailVO detailVO = new AppPostDetailVO();
        detailVO.setId(listVO.getId());
        detailVO.setForumId(listVO.getForumId());
        detailVO.setForumName(listVO.getForumName());
        detailVO.setTitle(listVO.getTitle());
        detailVO.setContent(listVO.getContent());
        detailVO.setCoverImage(listVO.getCoverImage());
        detailVO.setCoverUrl(listVO.getCoverUrl());
        detailVO.setAuthorId(listVO.getAuthorId());
        detailVO.setAuthorName(listVO.getAuthorName());
        detailVO.setAuthorAvatar(listVO.getAuthorAvatar());
        detailVO.setAuthorAvatarUrl(listVO.getAuthorAvatarUrl());
        detailVO.setAuthorFollowed(listVO.getAuthorFollowed());
        detailVO.setViewCount(listVO.getViewCount());
        detailVO.setLikeCount(listVO.getLikeCount());
        detailVO.setCommentCount(listVO.getCommentCount());
        detailVO.setCollectCount(listVO.getCollectCount());
        detailVO.setIsTop(listVO.getIsTop());
        detailVO.setIsEssence(listVO.getIsEssence());
        detailVO.setCreateTime(listVO.getCreateTime());
        detailVO.setContentHtml(StrUtil.blankToDefault(post.getContentHtml(), post.getContent()));
        detailVO.setLiked(hasPostLike(currentUserId, id));
        detailVO.setCollected(hasPostCollect(currentUserId, id));
        detailVO.setRecentLikeUsers(listRecentLikeUsers(post.getId()));
        return detailVO;
    }

    @Override
    public Boolean createAppPost(Long userId, AppPostRequest request) {
        BbsPost post = new BbsPost();
        // 封装帖子实体类
        post.setForumId(request.getForumId());
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setContentHtml(StrUtil.blankToDefault(request.getContentHtml(), request.getContent()));
        post.setCoverImage(request.getCoverImage());
        post.setViewCount(0);
        post.setLikeCount(0);
        post.setCommentCount(0);
        post.setIsTop(Boolean.FALSE);
        post.setIsEssence(Boolean.FALSE);
        post.setStatus(STATUS_PENDING);
        post.setCreateBy(String.valueOf(userId));
        post.setUpdateBy(String.valueOf(userId));
        // 往数据库表中插入数据
        boolean result = this.save(post);
        if (result) {
            refreshForumPostCount(post.getForumId());
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean likePost(Long userId, Long postId) {
        BbsPost post = requirePublishedPost(postId);
        if (hasPostLike(userId, postId)) {
            return Boolean.TRUE;
        }
        BbsPostLike like = new BbsPostLike();
        like.setPostId(postId);
        like.setUserId(userId);
        bbsPostLikeMapper.insert(like);
        updatePostLikeCount(postId, defaultInt(post.getLikeCount()) + 1);
        SysUser user = sysUserService.getById(userId);
        Long receiverId = post.getCreateBy() == null ? null : Long.valueOf(post.getCreateBy());
        bbsNoticeService.createNotice(receiverId, userId, 1, "你的帖子收到了赞", StrUtil.blankToDefault(user.getNickName(), user.getUsername()) + " 赞了你的帖子", 1, postId);
        return Boolean.TRUE;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean unlikePost(Long userId, Long postId) {
        BbsPost post = requirePublishedPost(postId);
        int removed = bbsPostLikeMapper.delete(Wrappers.<BbsPostLike>lambdaQuery()
                .eq(BbsPostLike::getTenantId, post.getTenantId())
                .eq(BbsPostLike::getPostId, postId)
                .eq(BbsPostLike::getUserId, userId));
        if (removed > 0) {
            updatePostLikeCount(postId, Math.max(defaultInt(post.getLikeCount()) - 1, 0));
        }
        return Boolean.TRUE;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean collectPost(Long userId, Long postId) {
        requirePublishedPost(postId);
        if (hasPostCollect(userId, postId)) {
            return Boolean.TRUE;
        }
        BbsPostCollect collect = new BbsPostCollect();
        collect.setPostId(postId);
        collect.setUserId(userId);
        bbsPostCollectMapper.insert(collect);
        return Boolean.TRUE;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean uncollectPost(Long userId, Long postId) {
        BbsPost post = requirePublishedPost(postId);
        int removed = bbsPostCollectMapper.delete(Wrappers.<BbsPostCollect>lambdaQuery()
                .eq(BbsPostCollect::getTenantId, post.getTenantId())
                .eq(BbsPostCollect::getPostId, postId)
                .eq(BbsPostCollect::getUserId, userId));
        return Boolean.TRUE;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean sharePost(Long userId, Long postId) {
        requirePublishedPost(postId);
        BbsPostShare share = new BbsPostShare();
        share.setPostId(postId);
        share.setUserId(userId);
        share.setChannel("miniapp");
        bbsPostShareMapper.insert(share);
        return Boolean.TRUE;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppPostShareVO sharePostToFriend(Long userId, Long postId, AppPostShareRequest request) {
        BbsPost post = requirePublishedPost(postId);
        AssertUtils.notNull(request, "分享参数不能为空");
        AssertUtils.notNull(request.getTargetUserId(), "请选择要分享的好友");
        AssertUtils.notEquals(userId, request.getTargetUserId(), "不能分享给自己");

        SysUser sender = sysUserService.getById(userId);
        SysUser targetUser = sysUserService.getById(request.getTargetUserId());
        AssertUtils.notNull(sender, "用户不存在");
        AssertUtils.notNull(targetUser, "分享目标不存在");
        AssertUtils.equals(sender.getTenantId(), targetUser.getTenantId(), "不能跨租户分享");

        boolean followed = bbsUserFollowService.getOne(Wrappers.<cn.lenmotion.donut.system.entity.po.BbsUserFollow>lambdaQuery()
                .eq(cn.lenmotion.donut.system.entity.po.BbsUserFollow::getTenantId, post.getTenantId())
                .eq(cn.lenmotion.donut.system.entity.po.BbsUserFollow::getUserId, userId)
                .eq(cn.lenmotion.donut.system.entity.po.BbsUserFollow::getFollowUserId, request.getTargetUserId())
                .last("limit 1")) != null;
        AssertUtils.isTrue(followed, "只能分享给已关注的好友");

        AppChatMessageVO chatMessage = bbsChatService.sendSharedPostMessage(userId, request.getTargetUserId(), postId, request.getShareNote());

        BbsPostShare share = new BbsPostShare();
        share.setPostId(postId);
        share.setUserId(userId);
        share.setTargetUserId(request.getTargetUserId());
        share.setSessionId(chatMessage.getSessionId());
        share.setChannel("friend-chat");
        share.setShareNote(StrUtil.blankToDefault(StrUtil.trim(request.getShareNote()), null));
        bbsPostShareMapper.insert(share);

        AppPostShareVO result = new AppPostShareVO();
        result.setMessageId(chatMessage.getId());
        result.setSessionId(chatMessage.getSessionId());
        result.setTargetUserId(request.getTargetUserId());
        return result;
    }


    @Override
    public AppCurrentUserVO buildCurrentUser(Long userId) {
        SysUser user = sysUserService.getById(userId);
        if (user == null) {
            return null;
        }
        BbsUserProfile profile = bbsUserProfileMapper.selectOne(Wrappers.<BbsUserProfile>lambdaQuery()
                .eq(BbsUserProfile::getTenantId, user.getTenantId())
                .eq(BbsUserProfile::getUserId, userId)
                .eq(BbsUserProfile::getDeleted, 0)
                .last("limit 1"));

        AppCurrentUserVO vo = new AppCurrentUserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickName(StrUtil.blankToDefault(user.getNickName(), user.getUsername()));
        vo.setRealName(user.getRealName());
        vo.setSex(user.getSex());
        vo.setAvatar(user.getAvatar());
        vo.setBio(resolveBio(user, profile));
        vo.setCollege(resolveCollege(profile));
        vo.setGrade(resolveGrade(profile));
        vo.setMajor(resolveMajor(user, profile));
        vo.setBackgroundUrl("https://images.unsplash.com/photo-1523050854058-8df90110c9f1?auto=format&fit=crop&w=1200&q=80");
        vo.setFans(bbsUserFollowService.countFollowers(userId));
        vo.setFollowing(bbsUserFollowService.countFollowing(userId));
        vo.setLikes(sumInt(userId, BbsPost::getLikeCount, STATUS_PUBLISHED));
        vo.setCollectCount(Math.toIntExact(bbsPostCollectMapper.selectCount(Wrappers.<BbsPostCollect>lambdaQuery()
                .eq(BbsPostCollect::getUserId, userId))));
        vo.setPostCount((int) this.count(Wrappers.<BbsPost>lambdaQuery()
                .eq(BbsPost::getCreateBy, String.valueOf(userId))
                .eq(BbsPost::getStatus, STATUS_PUBLISHED)));
        vo.setDraftCount((int) this.count(Wrappers.<BbsPost>lambdaQuery()
                .eq(BbsPost::getCreateBy, String.valueOf(userId))
                .eq(BbsPost::getStatus, STATUS_DRAFT)));
        vo.setVisitCount(countUniqueVisitors(userId));
        return vo;
    }

    @Override
    public AppUserProfileVO buildUserProfile(Long targetUserId, Long currentUserId) {
        SysUser user = sysUserService.getById(targetUserId);
        AssertUtils.notNull(user, "用户不存在");
        BbsUserProfile profile = bbsUserProfileMapper.selectOne(Wrappers.<BbsUserProfile>lambdaQuery()
                .eq(BbsUserProfile::getTenantId, user.getTenantId())
                .eq(BbsUserProfile::getUserId, targetUserId)
                .eq(BbsUserProfile::getDeleted, 0)
                .last("limit 1"));

        AppUserProfileVO vo = new AppUserProfileVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickName(StrUtil.blankToDefault(user.getNickName(), user.getUsername()));
        vo.setAvatar(user.getAvatar());
        vo.setBio(resolveBio(user, profile));
        vo.setCollege(resolveCollege(profile));
        vo.setGrade(resolveGrade(profile));
        vo.setMajor(resolveMajor(user, profile));
        vo.setFans(bbsUserFollowService.countFollowers(targetUserId));
        vo.setFollowing(bbsUserFollowService.countFollowing(targetUserId));
        vo.setPostCount((int) this.count(Wrappers.<BbsPost>lambdaQuery()
                .eq(BbsPost::getCreateBy, String.valueOf(targetUserId))
                .eq(BbsPost::getStatus, STATUS_PUBLISHED)));
        vo.setFollowed(isFollowed(currentUserId, targetUserId));
        return vo;
    }

    private LambdaQueryWrapper<BbsPost> buildAppQuery(AppPostQuery query, String createBy, boolean publishedOnly, boolean applyScene) {
        Integer statusCode = StrUtil.isNotBlank(query.getStatus()) ? Integer.valueOf(query.getStatus()) : null;
        LambdaQueryWrapper<BbsPost> wrapper = Wrappers.<BbsPost>lambdaQuery();
        wrapper.eq(ObjUtil.isNotEmpty(query.getForumId()), BbsPost::getForumId, query.getForumId())
                .eq(ObjUtil.isNotEmpty(query.getAuthorId()), BbsPost::getCreateBy, String.valueOf(query.getAuthorId()))
                .eq(StrUtil.isNotBlank(createBy), BbsPost::getCreateBy, createBy)
                .eq(!publishedOnly && statusCode != null, BbsPost::getStatus, statusCode)
                .eq("essence".equalsIgnoreCase(query.getSort()), BbsPost::getIsEssence, true);
        if (publishedOnly) {
            wrapper.eq(BbsPost::getStatus, STATUS_PUBLISHED);
        }
        if (applyScene) {
            applySceneFilter(query, wrapper);
        }
        if ("active".equalsIgnoreCase(query.getScene())) {
            wrapper.orderByDesc(BbsPost::getCommentCount)
                    .orderByDesc(BbsPost::getLikeCount)
                    .orderByDesc(BbsPost::getViewCount)
                    .orderByDesc(BbsPost::getCreateTime);
        } else if ("hot".equalsIgnoreCase(query.getSort())) {
            wrapper.last("ORDER BY " + HOT_SCORE_SQL + " DESC, create_time DESC");
        } else if ("essence".equalsIgnoreCase(query.getSort())) {
            wrapper.orderByDesc(BbsPost::getIsTop)
                    .orderByDesc(BbsPost::getCreateTime);
        } else {
            wrapper.orderByDesc(BbsPost::getIsTop)
                    .orderByDesc(BbsPost::getCreateTime);
        }
        return wrapper;
    }

    private void applySceneFilter(AppPostQuery query, LambdaQueryWrapper<BbsPost> wrapper) {
        String scene = StrUtil.blankToDefault(StrUtil.trim(query.getScene()), "");
        if ("today".equalsIgnoreCase(scene)) {
            wrapper.ge(BbsPost::getCreateTime, LocalDate.now().atStartOfDay());
            return;
        }
        if ("second-hand".equalsIgnoreCase(scene)) {
            List<Long> forumIds = bbsForumMapper.selectList(Wrappers.<BbsForum>lambdaQuery()
                            .eq(BbsForum::getStatus, 0)
                            .and(item -> item.like(BbsForum::getForumName, "二手")
                                    .or()
                                    .like(BbsForum::getForumName, "闲置")))
                    .stream()
                    .map(BbsForum::getId)
                    .filter(Objects::nonNull)
                    .toList();
            if (forumIds.isEmpty()) {
                wrapper.eq(BbsPost::getId, -1L);
                return;
            }
            wrapper.in(BbsPost::getForumId, forumIds)
                    .ge(BbsPost::getCreateTime, LocalDate.now().atStartOfDay());
            return;
        }
        if ("active".equalsIgnoreCase(scene)) {
            LocalDateTime start = LocalDateTime.now().minusHours(24);
            wrapper.ge(BbsPost::getCreateTime, start);
        }
    }

    private List<AppPostListVO> toListVOList(List<BbsPost> posts, Long currentUserId) {
        List<Long> forumIds = posts.stream().map(BbsPost::getForumId).filter(Objects::nonNull).distinct().toList();
        Map<Long, BbsForum> forumMap = forumIds.isEmpty()
                ? Map.of()
                : bbsForumMapper.selectBatchIds(forumIds).stream().collect(Collectors.toMap(BbsForum::getId, Function.identity()));

        List<Long> userIds = posts.stream()
                .map(BbsPost::getCreateBy)
                .filter(StrUtil::isNotBlank)
                .map(Long::valueOf)
                .distinct()
                .toList();
        Map<Long, SysUser> userMap = userIds.isEmpty()
                ? Map.of()
                : sysUserService.listByIds(userIds).stream().collect(Collectors.toMap(SysUser::getId, Function.identity()));

        Set<Long> followedAuthorIds = getFollowedAuthorIds(currentUserId, userIds);

        return posts.stream().map(post -> toListVO(post, forumMap, userMap, currentUserId, followedAuthorIds)).toList();
    }

    private AppPostListVO toListVO(BbsPost post, Map<Long, BbsForum> forumMap, Map<Long, SysUser> userMap, Long currentUserId, Set<Long> followedAuthorIds) {
        AppPostListVO vo = new AppPostListVO();
        vo.setId(post.getId());
        vo.setForumId(post.getForumId());
        vo.setTitle(post.getTitle());
        vo.setContent(post.getContent());
        vo.setCoverImage(post.getCoverImage());
        vo.setViewCount(defaultInt(post.getViewCount()));
        vo.setLikeCount(defaultInt(post.getLikeCount()));
        vo.setCommentCount(defaultInt(post.getCommentCount()));
        vo.setCollectCount(countPostCollect(post.getTenantId(), post.getId()));
        vo.setLiked(hasPostLike(currentUserId, post.getId()));
        vo.setCollected(hasPostCollect(currentUserId, post.getId()));
        vo.setIsTop(Boolean.TRUE.equals(post.getIsTop()));
        vo.setIsEssence(Boolean.TRUE.equals(post.getIsEssence()));
        vo.setCreateTime(post.getCreateTime());

        if (post.getForumId() != null) {
            BbsForum forum = forumMap.get(post.getForumId());
            if (forum == null) {
                forum = bbsForumMapper.selectById(post.getForumId());
            }
            if (forum != null) {
                vo.setForumName(forum.getForumName());
            }
        }

        if (StrUtil.isNotBlank(post.getCreateBy())) {
            Long authorId = safeParseLong(post.getCreateBy());
            if (authorId == null) {
                return vo;
            }
            vo.setAuthorId(authorId);
            SysUser user = userMap.get(authorId);
            if (user == null) {
                user = sysUserService.getById(authorId);
            }
            if (user != null) {
                vo.setAuthorName(StrUtil.blankToDefault(user.getNickName(), user.getUsername()));
                vo.setAuthorAvatar(user.getAvatar());
            }
            vo.setAuthorFollowed(currentUserId != null && !Objects.equals(currentUserId, authorId) && followedAuthorIds.contains(authorId));
        }

        return vo;
    }

    private boolean isFollowed(Long currentUserId, Long targetUserId) {
        if (currentUserId == null || targetUserId == null || Objects.equals(currentUserId, targetUserId)) {
            return false;
        }
        return bbsUserFollowService.getOne(Wrappers.<cn.lenmotion.donut.system.entity.po.BbsUserFollow>lambdaQuery()
                .eq(cn.lenmotion.donut.system.entity.po.BbsUserFollow::getUserId, currentUserId)
                .eq(cn.lenmotion.donut.system.entity.po.BbsUserFollow::getFollowUserId, targetUserId)
                .last("limit 1")) != null;
    }

    private Set<Long> getFollowedAuthorIds(Long currentUserId, List<Long> authorIds) {
        if (currentUserId == null || authorIds.isEmpty()) {
            return Set.of();
        }
        SysUser currentUser = sysUserService.getById(currentUserId);
        if (currentUser == null) {
            return Set.of();
        }
        return bbsUserFollowService.list(Wrappers.<cn.lenmotion.donut.system.entity.po.BbsUserFollow>lambdaQuery()
                        .eq(cn.lenmotion.donut.system.entity.po.BbsUserFollow::getTenantId, currentUser.getTenantId())
                        .eq(cn.lenmotion.donut.system.entity.po.BbsUserFollow::getUserId, currentUserId)
                        .in(cn.lenmotion.donut.system.entity.po.BbsUserFollow::getFollowUserId, authorIds))
                .stream()
                .map(cn.lenmotion.donut.system.entity.po.BbsUserFollow::getFollowUserId)
                .collect(Collectors.toSet());
    }

    private String resolveBio(SysUser user, BbsUserProfile profile) {
        if (profile != null && StrUtil.isNotBlank(profile.getBio())) {
            return profile.getBio();
        }
        return StrUtil.blankToDefault(user.getRemark(), "这个同学还没有填写个人简介。");
    }

    private String resolveMajor(SysUser user, BbsUserProfile profile) {
        if (profile != null) {
            String profileMajor = StrUtil.blankToDefault(profile.getMajor(), null);
            if (StrUtil.isNotBlank(profileMajor)) {
                if (StrUtil.isNotBlank(profile.getGrade())) {
                    return profile.getGrade() + " · " + profileMajor;
                }
                return profileMajor;
            }
        }
        return StrUtil.blankToDefault(user.getUserCode(), "校园认证");
    }

    private String resolveCollege(BbsUserProfile profile) {
        if (profile != null && StrUtil.isNotBlank(profile.getCollege())) {
            return profile.getCollege();
        }
        return "";
    }

    private String resolveGrade(BbsUserProfile profile) {
        if (profile != null && StrUtil.isNotBlank(profile.getGrade())) {
            return profile.getGrade();
        }
        return "";
    }

    private int sumInt(Long userId, Function<BbsPost, Integer> getter, Integer status) {
        return this.list(Wrappers.<BbsPost>lambdaQuery()
                        .eq(BbsPost::getCreateBy, String.valueOf(userId))
                        .eq(status != null, BbsPost::getStatus, status))
                .stream()
                .map(getter)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .sum();
    }

    private int defaultInt(Integer value) {
        return value == null ? 0 : value;
    }

    private Long safeParseLong(String value) {
        if (StrUtil.isBlank(value) || !StrUtil.isNumeric(value)) {
            return null;
        }
        return Long.valueOf(value);
    }

    private boolean hasPostLike(Long userId, Long postId) {
        if (userId == null) {
            return false;
        }
        return bbsPostLikeMapper.selectCount(Wrappers.<BbsPostLike>lambdaQuery()
                .eq(BbsPostLike::getUserId, userId)
                .eq(BbsPostLike::getPostId, postId)) > 0;
    }

    private boolean hasPostCollect(Long userId, Long postId) {
        if (userId == null) {
            return false;
        }
        return bbsPostCollectMapper.selectCount(Wrappers.<BbsPostCollect>lambdaQuery()
                .eq(BbsPostCollect::getUserId, userId)
                .eq(BbsPostCollect::getPostId, postId)) > 0;
    }

    private List<AppPostLikeUserVO> listRecentLikeUsers(Long postId) {
        if (postId == null) {
            return List.of();
        }
        List<BbsPostLike> likes = bbsPostLikeMapper.selectList(Wrappers.<BbsPostLike>lambdaQuery()
                .eq(BbsPostLike::getPostId, postId)
                .orderByDesc(BbsPostLike::getCreateTime)
                .last("limit 3"));
        if (likes.isEmpty()) {
            return List.of();
        }
        List<Long> userIds = likes.stream()
                .map(BbsPostLike::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (userIds.isEmpty()) {
            return List.of();
        }
        Map<Long, SysUser> userMap = sysUserService.listByIds(userIds).stream()
                .collect(Collectors.toMap(SysUser::getId, Function.identity()));
        return likes.stream()
                .map(item -> {
                    SysUser user = userMap.get(item.getUserId());
                    if (user == null) {
                        return null;
                    }
                    AppPostLikeUserVO vo = new AppPostLikeUserVO();
                    vo.setId(user.getId());
                    vo.setUsername(user.getUsername());
                    vo.setNickName(StrUtil.blankToDefault(user.getNickName(), user.getUsername()));
                    vo.setAvatar(user.getAvatar());
                    return vo;
                })
                .filter(Objects::nonNull)
                .toList();
    }

    private BbsPost requirePublishedPost(Long postId) {
        BbsPost post = this.getById(postId);
        AssertUtils.notNull(post, "帖子不存在");
        AssertUtils.equals(post.getStatus(), STATUS_PUBLISHED, "帖子不存在或不可操作");
        return post;
    }
    private void updatePostLikeCount(Long postId, int likeCount) {
        BbsPost update = new BbsPost();
        update.setId(postId);
        update.setLikeCount(likeCount);
        this.updateById(update);
    }

    private int countPostCollect(Long tenantId, Long postId) {
        return Math.toIntExact(bbsPostCollectMapper.selectCount(Wrappers.<BbsPostCollect>lambdaQuery()
                .eq(BbsPostCollect::getTenantId, tenantId)
                .eq(BbsPostCollect::getPostId, postId)));
    }

    private void recordPostVisit(BbsPost post, Long currentUserId, boolean isOwner) {
        if (currentUserId == null || isOwner || post.getId() == null) {
            return;
        }
        BbsPostVisit visit = bbsPostVisitMapper.selectOne(Wrappers.<BbsPostVisit>lambdaQuery()
                .eq(BbsPostVisit::getPostId, post.getId())
                .eq(BbsPostVisit::getVisitorUserId, currentUserId)
                .last("limit 1"));
        if (visit == null) {
            BbsPostVisit entity = new BbsPostVisit();
            entity.setPostId(post.getId());
            entity.setVisitorUserId(currentUserId);
            entity.setFirstVisitTime(java.time.LocalDateTime.now());
            entity.setLastVisitTime(java.time.LocalDateTime.now());
            entity.setVisitCount(1);
            bbsPostVisitMapper.insert(entity);
            return;
        }
        visit.setLastVisitTime(java.time.LocalDateTime.now());
        visit.setVisitCount(defaultInt(visit.getVisitCount()) + 1);
        bbsPostVisitMapper.updateById(visit);
    }

    private int countUniqueVisitors(Long userId) {
        List<Long> postIds = this.list(Wrappers.<BbsPost>lambdaQuery()
                        .eq(BbsPost::getCreateBy, String.valueOf(userId))
                        .eq(BbsPost::getStatus, STATUS_PUBLISHED))
                .stream()
                .map(BbsPost::getId)
                .filter(Objects::nonNull)
                .toList();
        if (postIds.isEmpty()) {
            return 0;
        }
        return (int) bbsPostVisitMapper.selectList(Wrappers.<BbsPostVisit>lambdaQuery()
                        .in(BbsPostVisit::getPostId, postIds)
                        .ne(BbsPostVisit::getVisitorUserId, userId))
                .stream()
                .map(BbsPostVisit::getVisitorUserId)
                .filter(Objects::nonNull)
                .distinct()
                .count();
    }

    private IPage<AppPostListVO> copyPage(IPage<BbsPost> source, List<AppPostListVO> records) {
        return new Page<AppPostListVO>(source.getCurrent(), source.getSize(), source.getTotal()).setRecords(records);
    }

    private void fillForumName(List<BbsPost> posts) {
        List<Long> forumIds = posts.stream()
                .map(BbsPost::getForumId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (forumIds.isEmpty()) {
            return;
        }
        Map<Long, String> forumNameMap = bbsForumMapper.selectBatchIds(forumIds).stream()
                .collect(Collectors.toMap(BbsForum::getId, BbsForum::getForumName));
        posts.forEach(post -> post.setForumName(forumNameMap.get(post.getForumId())));
    }

    private void refreshForumPostCount(Long forumId) {
        if (forumId == null) {
            return;
        }
        int postCount = Math.toIntExact(this.count(Wrappers.<BbsPost>lambdaQuery()
                .eq(BbsPost::getForumId, forumId)
                .eq(BbsPost::getStatus, STATUS_PUBLISHED)));
        BbsForum forum = new BbsForum();
        forum.setId(forumId);
        forum.setPostCount(postCount);
        bbsForumMapper.updateById(forum);
    }
}
