package cn.lenmotion.donut.system.service;

import cn.lenmotion.donut.core.entity.PageResult;
import cn.lenmotion.donut.core.service.DonutService;
import cn.lenmotion.donut.system.entity.po.BbsComment;
import cn.lenmotion.donut.system.entity.query.AppCommentQuery;
import cn.lenmotion.donut.system.entity.request.AppCommentRequest;
import cn.lenmotion.donut.system.entity.vo.app.AppCommentVO;

public interface BbsCommentService extends DonutService<BbsComment> {

    PageResult<AppCommentVO> getCommentPage(AppCommentQuery query, Long currentUserId);

    AppCommentVO getCommentDetail(Long commentId, Long currentUserId);

    Boolean createComment(Long userId, AppCommentRequest request);

    Boolean deleteComment(Long userId, Long commentId);
}
