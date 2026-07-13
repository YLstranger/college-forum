package cn.lenmotion.donut.system.service;

import cn.lenmotion.donut.core.service.DonutService;
import cn.lenmotion.donut.system.entity.po.BbsCommentLike;

public interface BbsCommentLikeService extends DonutService<BbsCommentLike> {

    Boolean likeComment(Long userId, Long commentId);

    Boolean unlikeComment(Long userId, Long commentId);

    boolean hasLiked(Long userId, Long commentId);
}
