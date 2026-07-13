package cn.lenmotion.donut.system.service.impl;

import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import cn.lenmotion.donut.core.entity.PageResult;
import cn.lenmotion.donut.core.service.impl.DonutServiceImpl;
import cn.lenmotion.donut.core.utils.AssertUtils;
import cn.lenmotion.donut.core.utils.PageUtils;
import cn.lenmotion.donut.system.entity.po.BbsComment;
import cn.lenmotion.donut.system.entity.po.BbsCommentLike;
import cn.lenmotion.donut.system.entity.po.BbsPost;
import cn.lenmotion.donut.system.entity.po.SysUser;
import cn.lenmotion.donut.system.entity.query.AppCommentQuery;
import cn.lenmotion.donut.system.entity.request.AppCommentRequest;
import cn.lenmotion.donut.system.entity.vo.app.AppCommentVO;
import cn.lenmotion.donut.system.mapper.BbsCommentLikeMapper;
import cn.lenmotion.donut.system.mapper.BbsCommentMapper;
import cn.lenmotion.donut.system.service.BbsCommentService;
import cn.lenmotion.donut.system.service.BbsNoticeService;
import cn.lenmotion.donut.system.service.BbsPostService;
import cn.lenmotion.donut.system.service.SysUserService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BbsCommentServiceImpl extends DonutServiceImpl<BbsCommentMapper, BbsComment> implements BbsCommentService {

    private static final int COMMENT_STATUS_NORMAL = 0;
    private static final int POST_STATUS_PUBLISHED = 2;
    private static final String DELETED_COMMENT_PLACEHOLDER = "该评论已删除";

    private final SysUserService sysUserService;
    private final BbsPostService bbsPostService;
    private final BbsCommentLikeMapper bbsCommentLikeMapper;
    private final BbsNoticeService bbsNoticeService;

    @Override
    public PageResult<AppCommentVO> getCommentPage(AppCommentQuery query, Long currentUserId) {
        AssertUtils.notNull(query.getPostId(), "帖子ID不能为空");

        IPage<BbsComment> page = this.page(query.toPage(), Wrappers.<BbsComment>lambdaQuery()
                .eq(BbsComment::getPostId, query.getPostId())
                .eq(BbsComment::getStatus, COMMENT_STATUS_NORMAL)
                .isNull(BbsComment::getParentId)
                .orderByAsc(BbsComment::getCreateTime));

        List<BbsComment> rootComments = page.getRecords();
        List<Long> rootIds = rootComments.stream()
                .map(BbsComment::getId)
                .filter(Objects::nonNull)
                .toList();

        List<BbsComment> replyComments = rootIds.isEmpty()
                ? List.of()
                : this.list(Wrappers.<BbsComment>lambdaQuery()
                .eq(BbsComment::getPostId, query.getPostId())
                .eq(BbsComment::getStatus, COMMENT_STATUS_NORMAL)
                .isNotNull(BbsComment::getParentId)
                .and(wrapper -> wrapper.in(BbsComment::getRootId, rootIds)
                        .or()
                        .in(BbsComment::getParentId, rootIds))
                .orderByAsc(BbsComment::getCreateTime));

        List<BbsComment> allComments = new ArrayList<>(rootComments);
        allComments.addAll(replyComments);
        Map<Long, SysUser> userMap = getUserMap(allComments);

        Map<Long, List<AppCommentVO>> childMap = replyComments.stream()
                .map(comment -> toCommentVO(comment, currentUserId, userMap))
                .collect(Collectors.groupingBy(AppCommentVO::getRootId));

        List<AppCommentVO> records = rootComments.stream()
                .map(comment -> {
                    AppCommentVO root = toCommentVO(comment, currentUserId, userMap);
                    List<AppCommentVO> children = childMap.getOrDefault(comment.getId(), List.of()).stream()
                            .sorted(Comparator.comparing(AppCommentVO::getCreateTime))
                            .toList();
                    root.setChildren(children);
                    root.setReplyCount(children.size());
                    return root;
                })
                .toList();

        return PageUtils.getPageResult(new Page<AppCommentVO>(page.getCurrent(), page.getSize(), page.getTotal()).setRecords(records));
    }

    @Override
    public AppCommentVO getCommentDetail(Long commentId, Long currentUserId) {
        BbsComment comment = this.getById(commentId);
        AssertUtils.notNull(comment, "评论不存在");
        AssertUtils.equals(comment.getStatus(), COMMENT_STATUS_NORMAL, "评论不存在");
        AssertUtils.isFalse(Boolean.TRUE.equals(comment.getDeleted()), "评论已删除");

        Map<Long, SysUser> userMap = getUserMap(List.of(comment));
        AppCommentVO vo = toCommentVO(comment, currentUserId, userMap);
        vo.setChildren(List.of());
        vo.setReplyCount(0);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean createComment(Long userId, AppCommentRequest request) {
        SysUser user = requireUser(userId);
        BbsPost post = requirePublishedPost(request.getPostId());
        AssertUtils.equals(user.getTenantId(), post.getTenantId(), "不能跨租户评论");

        // 封装评论实体类
        BbsComment comment = new BbsComment();
        comment.setPostId(request.getPostId());
        comment.setContent(request.getContent().trim());
        comment.setLikeCount(0);
        comment.setStatus(COMMENT_STATUS_NORMAL);
        comment.setDeleted(Boolean.FALSE);
        comment.setCreateBy(String.valueOf(userId));
        comment.setUpdateBy(String.valueOf(userId));

        // parentId 不为空，说明当前评论是回复评论
        if (request.getParentId() != null) {
            // 校验父评论是否存在且状态正常
            BbsComment parent = requireNormalComment(request.getParentId(), request.getPostId(), "父评论不存在");

            // 获取一级评论ID，用于将子回复统一归到同一楼层下
            Long rootId = parent.getRootId() != null ? parent.getRootId() : parent.getId();

            // 获取实际被回复的评论，若未指定则默认回复父评论
            BbsComment replyComment = request.getReplyCommentId() != null
                    ? requireNormalComment(request.getReplyCommentId(), request.getPostId(), "回复目标评论不存在")
                    : parent;

            // 获取被回复评论的作者ID
            Long replyAuthorId = safeParseLong(replyComment.getCreateBy());

            // 设置评论层级关系和回复对象
            comment.setParentId(rootId);
            comment.setRootId(rootId);
            comment.setReplyCommentId(replyComment.getId());
            comment.setReplyUserId(replyAuthorId != null ? replyAuthorId : request.getReplyUserId());
        }

        boolean saved = this.save(comment);
        if (!saved) {
            return false;
        }

        if (comment.getParentId() == null) {
            BbsComment update = new BbsComment();
            update.setId(comment.getId());
            update.setRootId(comment.getId());
            this.updateById(update);
        }

        updatePostCommentCount(post.getId(), defaultInt(post.getCommentCount()) + 1);

        Long receiverId = safeParseLong(post.getCreateBy());
        bbsNoticeService.createNotice(
                receiverId,
                userId,
                2,
                "你的帖子收到了评论",
                StrUtil.blankToDefault(user.getNickName(), user.getUsername()) + " 评论了你的帖子",
                1,
                post.getId()
        );
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteComment(Long userId, Long commentId) {
        BbsComment comment = this.getById(commentId);
        AssertUtils.notNull(comment, "评论不存在");
        BbsPost post = bbsPostService.getById(comment.getPostId());
        AssertUtils.notNull(post, "帖子不存在");
        boolean isCommentOwner = Objects.equals(comment.getCreateBy(), String.valueOf(userId));
        boolean isPostOwner = Objects.equals(post.getCreateBy(), String.valueOf(userId));
        AssertUtils.isTrue(isCommentOwner || isPostOwner, "只能删除自己的评论或自己帖子的评论");
        if (Boolean.TRUE.equals(comment.getDeleted())) {
            return Boolean.TRUE;
        }

        BbsComment update = new BbsComment();
        update.setId(commentId);
        update.setDeleted(Boolean.TRUE);
        update.setContent(DELETED_COMMENT_PLACEHOLDER);
        update.setReplyUserId(null);
        update.setUpdateBy(String.valueOf(userId));
        return this.updateById(update);
    }

    private AppCommentVO toCommentVO(BbsComment comment, Long currentUserId, Map<Long, SysUser> userMap) {
        AppCommentVO vo = new AppCommentVO();
        vo.setId(comment.getId());
        vo.setPostId(comment.getPostId());
        vo.setParentId(comment.getParentId());
        vo.setRootId(resolveRootId(comment));
        vo.setReplyCommentId(comment.getReplyCommentId());
        vo.setReplyUserId(comment.getReplyUserId());
        vo.setContent(Boolean.TRUE.equals(comment.getDeleted()) ? DELETED_COMMENT_PLACEHOLDER : comment.getContent());
        vo.setLikeCount(defaultInt(comment.getLikeCount()));
        vo.setLiked(!Boolean.TRUE.equals(comment.getDeleted())
                && currentUserId != null
                && bbsCommentLikeMapper.selectCount(Wrappers.<BbsCommentLike>lambdaQuery()
                .eq(BbsCommentLike::getCommentId, comment.getId())
                .eq(BbsCommentLike::getUserId, currentUserId)) > 0);
        vo.setCreateTime(comment.getCreateTime());
        vo.setReplyCount(0);
        vo.setChildren(List.of());
        vo.setDeleted(Boolean.TRUE.equals(comment.getDeleted()));

        Long authorId = safeParseLong(comment.getCreateBy());
        vo.setAuthorId(authorId);
        if (authorId != null) {
            SysUser author = userMap.get(authorId);
            if (author != null) {
                vo.setAuthorName(StrUtil.blankToDefault(author.getNickName(), author.getUsername()));
                vo.setAuthorAvatar(author.getAvatar());
            }
        }

        if (comment.getReplyUserId() != null) {
            SysUser replyUser = userMap.get(comment.getReplyUserId());
            if (replyUser != null) {
                vo.setReplyUserName(StrUtil.blankToDefault(replyUser.getNickName(), replyUser.getUsername()));
            }
        }

        vo.setDeletable(!Boolean.TRUE.equals(comment.getDeleted()) && authorId != null && Objects.equals(authorId, currentUserId));
        return vo;
    }

    private Long resolveRootId(BbsComment comment) {
        if (comment.getRootId() != null) {
            return comment.getRootId();
        }
        if (comment.getParentId() != null) {
            return comment.getParentId();
        }
        return comment.getId();
    }

    private Map<Long, SysUser> getUserMap(List<BbsComment> commentList) {
        List<Long> authorIds = commentList.stream()
                .map(BbsComment::getCreateBy)
                .map(this::safeParseLong)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        List<Long> replyIds = commentList.stream()
                .map(BbsComment::getReplyUserId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Set<Long> allUserIds = java.util.stream.Stream.concat(authorIds.stream(), replyIds.stream())
                .collect(Collectors.toSet());
        if (allUserIds.isEmpty()) {
            return Map.of();
        }
        return sysUserService.listByIds(allUserIds).stream().collect(Collectors.toMap(SysUser::getId, Function.identity()));
    }

    private BbsComment requireNormalComment(Long commentId, Long postId, String message) {
        BbsComment comment = this.getById(commentId);
        AssertUtils.notNull(comment, message);
        AssertUtils.equals(comment.getPostId(), postId, message);
        AssertUtils.equals(comment.getStatus(), COMMENT_STATUS_NORMAL, message);
        AssertUtils.isFalse(Boolean.TRUE.equals(comment.getDeleted()), message);
        return comment;
    }

    private SysUser requireUser(Long userId) {
        SysUser user = sysUserService.getById(userId);
        AssertUtils.notNull(user, "用户不存在");
        return user;
    }

    private BbsPost requirePublishedPost(Long postId) {
        BbsPost post = bbsPostService.getById(postId);
        AssertUtils.notNull(post, "帖子不存在");
        AssertUtils.equals(post.getStatus(), POST_STATUS_PUBLISHED, "帖子不存在或不可评论");
        return post;
    }

    private void updatePostCommentCount(Long postId, int count) {
        BbsPost update = new BbsPost();
        update.setId(postId);
        update.setCommentCount(count);
        bbsPostService.updateById(update);
    }

    private Long safeParseLong(String value) {
        if (StrUtil.isBlank(value) || !StrUtil.isNumeric(value)) {
            return null;
        }
        return Long.valueOf(value);
    }

    private int defaultInt(Integer value) {
        return ObjUtil.defaultIfNull(value, 0);
    }
}
