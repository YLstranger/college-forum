package cn.lenmotion.donut.system.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.lenmotion.donut.core.service.impl.DonutServiceImpl;
import cn.lenmotion.donut.core.utils.AssertUtils;
import cn.lenmotion.donut.system.entity.po.BbsComment;
import cn.lenmotion.donut.system.entity.po.BbsCommentLike;
import cn.lenmotion.donut.system.entity.po.SysUser;
import cn.lenmotion.donut.system.mapper.BbsCommentLikeMapper;
import cn.lenmotion.donut.system.mapper.BbsCommentMapper;
import cn.lenmotion.donut.system.service.BbsCommentLikeService;
import cn.lenmotion.donut.system.service.BbsNoticeService;
import cn.lenmotion.donut.system.service.SysUserService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BbsCommentLikeServiceImpl extends DonutServiceImpl<BbsCommentLikeMapper, BbsCommentLike> implements BbsCommentLikeService {

    private final BbsCommentMapper bbsCommentMapper;
    private final SysUserService sysUserService;
    private final BbsNoticeService bbsNoticeService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean likeComment(Long userId, Long commentId) {
        BbsComment comment = bbsCommentMapper.selectById(commentId);
        AssertUtils.notNull(comment, "评论不存在");
        AssertUtils.isFalse(Boolean.TRUE.equals(comment.getDeleted()), "该评论已删除，无法点赞");
        if (hasLiked(userId, commentId)) {
            return Boolean.TRUE;
        }
        SysUser user = sysUserService.getById(userId);
        BbsCommentLike like = new BbsCommentLike();
        like.setCommentId(commentId);
        like.setUserId(userId);
        this.save(like);

        BbsComment update = new BbsComment();
        update.setId(commentId);
        update.setLikeCount((comment.getLikeCount() == null ? 0 : comment.getLikeCount()) + 1);
        bbsCommentMapper.updateById(update);

        Long receiverId = StrUtil.isBlank(comment.getCreateBy()) ? null : Long.valueOf(comment.getCreateBy());
        bbsNoticeService.createNotice(
                receiverId,
                userId,
                1,
                "你的评论收到了赞",
                user.getNickName() + " 赞了你的评论",
                2,
                commentId
        );
        return Boolean.TRUE;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean unlikeComment(Long userId, Long commentId) {
        BbsComment comment = bbsCommentMapper.selectById(commentId);
        AssertUtils.notNull(comment, "评论不存在");
        AssertUtils.isFalse(Boolean.TRUE.equals(comment.getDeleted()), "该评论已删除");
        int removed = this.getBaseMapper().delete(Wrappers.<BbsCommentLike>lambdaQuery()
                .eq(BbsCommentLike::getCommentId, commentId)
                .eq(BbsCommentLike::getUserId, userId));
        if (removed > 0) {
            BbsComment update = new BbsComment();
            update.setId(commentId);
            update.setLikeCount(Math.max((comment.getLikeCount() == null ? 0 : comment.getLikeCount()) - 1, 0));
            bbsCommentMapper.updateById(update);
        }
        return Boolean.TRUE;
    }

    @Override
    public boolean hasLiked(Long userId, Long commentId) {
        if (userId == null) {
            return false;
        }
        return this.count(Wrappers.<BbsCommentLike>lambdaQuery()
                .eq(BbsCommentLike::getCommentId, commentId)
                .eq(BbsCommentLike::getUserId, userId)) > 0;
    }
}
