package cn.lenmotion.donut.system.service;

import cn.lenmotion.donut.core.entity.PageResult;
import cn.lenmotion.donut.core.service.DonutService;
import cn.lenmotion.donut.system.entity.po.BbsUserFollow;
import cn.lenmotion.donut.system.entity.query.AppUserRelationQuery;
import cn.lenmotion.donut.system.entity.vo.app.AppUserRelationVO;

public interface BbsUserFollowService extends DonutService<BbsUserFollow> {

    Boolean follow(Long userId, Long followUserId);

    Boolean unfollow(Long userId, Long followUserId);

    PageResult<AppUserRelationVO> getFollowers(Long targetUserId, Long currentUserId, AppUserRelationQuery query);

    PageResult<AppUserRelationVO> getFollowing(Long targetUserId, Long currentUserId, AppUserRelationQuery query);

    int countFollowers(Long userId);

    int countFollowing(Long userId);
}
