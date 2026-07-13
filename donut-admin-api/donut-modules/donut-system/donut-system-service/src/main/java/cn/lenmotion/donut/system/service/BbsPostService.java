package cn.lenmotion.donut.system.service;

import cn.lenmotion.donut.core.service.DonutService;
import cn.lenmotion.donut.system.entity.po.BbsPost;
import cn.lenmotion.donut.system.entity.query.AppPostQuery;
import cn.lenmotion.donut.system.entity.query.BbsPostQuery;
import cn.lenmotion.donut.system.entity.request.AppPostRequest;
import cn.lenmotion.donut.system.entity.request.AppPostShareRequest;
import cn.lenmotion.donut.system.entity.request.BbsPostRequest;
import cn.lenmotion.donut.system.entity.vo.app.*;
import com.baomidou.mybatisplus.core.metadata.IPage;

public interface BbsPostService extends DonutService<BbsPost> {

    IPage<BbsPost> selectPageList(BbsPostQuery query);

    Boolean saveOrUpdate(BbsPostRequest request);

    IPage<AppPostListVO> selectAppPage(AppPostQuery query, Long currentUserId);

    IPage<AppPostListVO> selectMyPostPage(Long userId, AppPostQuery query);

    IPage<AppPostListVO> selectMyCollectPage(Long userId, AppPostQuery query);

    IPage<AppPostListVO> selectMyLikePage(Long userId, AppPostQuery query);

    IPage<AppPostListVO> selectMyReceivedLikePage(Long userId, AppPostQuery query);

    AppPostDetailVO getAppDetail(Long id, Long currentUserId);

    Boolean createAppPost(Long userId, AppPostRequest request);

    Boolean likePost(Long userId, Long postId);

    Boolean unlikePost(Long userId, Long postId);

    Boolean collectPost(Long userId, Long postId);

    Boolean uncollectPost(Long userId, Long postId);

    Boolean sharePost(Long userId, Long postId);

    AppPostShareVO sharePostToFriend(Long userId, Long postId, AppPostShareRequest request);

    AppCurrentUserVO buildCurrentUser(Long userId);

    AppUserProfileVO buildUserProfile(Long targetUserId, Long currentUserId);
}
