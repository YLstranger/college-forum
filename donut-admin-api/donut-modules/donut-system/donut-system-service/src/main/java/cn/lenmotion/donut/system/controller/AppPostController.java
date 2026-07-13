package cn.lenmotion.donut.system.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import cn.lenmotion.donut.core.entity.PageResult;
import cn.lenmotion.donut.core.entity.ResponseResult;
import cn.lenmotion.donut.core.utils.PageUtils;
import cn.lenmotion.donut.system.entity.query.AppPostHistoryQuery;
import cn.lenmotion.donut.system.entity.query.AppPostQuery;
import cn.lenmotion.donut.system.entity.request.AppPostRequest;
import cn.lenmotion.donut.system.entity.request.AppPostShareRequest;
import cn.lenmotion.donut.system.entity.vo.app.AppPostDetailVO;
import cn.lenmotion.donut.system.entity.vo.app.AppPostHistoryVO;
import cn.lenmotion.donut.system.entity.vo.app.AppPostListVO;
import cn.lenmotion.donut.system.entity.vo.app.AppPostShareVO;
import cn.lenmotion.donut.system.service.BbsPostHistoryService;
import cn.lenmotion.donut.system.service.BbsPostService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "App帖子")
@RestController
@RequestMapping("/app/post")
@RequiredArgsConstructor
public class AppPostController {

    private final BbsPostService bbsPostService;
    private final BbsPostHistoryService bbsPostHistoryService;

    @Operation(summary = "帖子列表")
    @GetMapping("/list")
    public ResponseResult<PageResult<AppPostListVO>> list(AppPostQuery query) {
        Long currentUserId = StpUtil.isLogin() ? StpUtil.getLoginIdAsLong() : null;
        IPage<AppPostListVO> page = bbsPostService.selectAppPage(query, currentUserId);
        return ResponseResult.success(PageUtils.getPageResult(page));
    }

    @SaCheckLogin
    @Operation(summary = "我的帖子")
    @GetMapping("/my")
    public ResponseResult<PageResult<AppPostListVO>> myPosts(AppPostQuery query) {
        IPage<AppPostListVO> page = bbsPostService.selectMyPostPage(StpUtil.getLoginIdAsLong(), query);
        return ResponseResult.success(PageUtils.getPageResult(page));
    }

    @SaCheckLogin
    @Operation(summary = "我的收藏帖子")
    @GetMapping("/my/collect")
    public ResponseResult<PageResult<AppPostListVO>> myCollectedPosts(AppPostQuery query) {
        IPage<AppPostListVO> page = bbsPostService.selectMyCollectPage(StpUtil.getLoginIdAsLong(), query);
        return ResponseResult.success(PageUtils.getPageResult(page));
    }

    @SaCheckLogin
    @Operation(summary = "我点赞过的帖子")
    @GetMapping("/my/like")
    public ResponseResult<PageResult<AppPostListVO>> myLikedPosts(AppPostQuery query) {
        IPage<AppPostListVO> page = bbsPostService.selectMyLikePage(StpUtil.getLoginIdAsLong(), query);
        return ResponseResult.success(PageUtils.getPageResult(page));
    }

    @SaCheckLogin
    @Operation(summary = "我收到的帖子点赞")
    @GetMapping("/my/received-like")
    public ResponseResult<PageResult<AppPostListVO>> myReceivedLikedPosts(AppPostQuery query) {
        IPage<AppPostListVO> page = bbsPostService.selectMyReceivedLikePage(StpUtil.getLoginIdAsLong(), query);
        return ResponseResult.success(PageUtils.getPageResult(page));
    }

    @SaCheckLogin
    @Operation(summary = "帖子浏览历史")
    @GetMapping("/history")
    public ResponseResult<PageResult<AppPostHistoryVO>> history(AppPostHistoryQuery query) {
        return ResponseResult.success(bbsPostHistoryService.getHistoryPage(StpUtil.getLoginIdAsLong(), query));
    }

    @SaCheckLogin
    @Operation(summary = "记录帖子浏览历史")
    @PostMapping("/{id}/history")
    public ResponseResult<Boolean> recordHistory(@PathVariable Long id) {
        return ResponseResult.success(bbsPostHistoryService.recordHistory(StpUtil.getLoginIdAsLong(), id));
    }

    @SaCheckLogin
    @Operation(summary = "清空帖子浏览历史")
    @DeleteMapping("/history")
    public ResponseResult<Boolean> clearHistory() {
        return ResponseResult.success(bbsPostHistoryService.clearHistory(StpUtil.getLoginIdAsLong()));
    }

    @Operation(summary = "帖子详情")
    @GetMapping("/{id}")
    public ResponseResult<AppPostDetailVO> detail(@PathVariable Long id) {
        Long currentUserId = StpUtil.isLogin() ? StpUtil.getLoginIdAsLong() : null;
        AppPostDetailVO detail = bbsPostService.getAppDetail(id, currentUserId);
        if (detail == null) {
            return ResponseResult.failed("帖子不存在或不可见");
        }
        return ResponseResult.success(detail);
    }

    @SaCheckLogin
    @Operation(summary = "发帖")
    @PostMapping
    public ResponseResult<Boolean> create(@Valid @RequestBody AppPostRequest request) {
        return ResponseResult.success(bbsPostService.createAppPost(StpUtil.getLoginIdAsLong(), request));
    }

    @SaCheckLogin
    @Operation(summary = "点赞帖子")
    @PostMapping("/{id}/like")
    public ResponseResult<Boolean> like(@PathVariable Long id) {
        return ResponseResult.success(bbsPostService.likePost(StpUtil.getLoginIdAsLong(), id));
    }

    @SaCheckLogin
    @Operation(summary = "取消点赞帖子")
    @DeleteMapping("/{id}/like")
    public ResponseResult<Boolean> unlike(@PathVariable Long id) {
        return ResponseResult.success(bbsPostService.unlikePost(StpUtil.getLoginIdAsLong(), id));
    }

    @SaCheckLogin
    @Operation(summary = "收藏帖子")
    @PostMapping("/{id}/collect")
    public ResponseResult<Boolean> collect(@PathVariable Long id) {
        return ResponseResult.success(bbsPostService.collectPost(StpUtil.getLoginIdAsLong(), id));
    }

    @SaCheckLogin
    @Operation(summary = "取消收藏帖子")
    @DeleteMapping("/{id}/collect")
    public ResponseResult<Boolean> uncollect(@PathVariable Long id) {
        return ResponseResult.success(bbsPostService.uncollectPost(StpUtil.getLoginIdAsLong(), id));
    }

    @SaCheckLogin
    @Operation(summary = "转发帖子")
    @PostMapping("/{id}/share")
    public ResponseResult<Boolean> share(@PathVariable Long id) {
        return ResponseResult.success(bbsPostService.sharePost(StpUtil.getLoginIdAsLong(), id));
    }

    @SaCheckLogin
    @Operation(summary = "分享帖子给已关注好友")
    @PostMapping("/{id}/share/friend")
    public ResponseResult<AppPostShareVO> shareToFriend(@PathVariable Long id, @Valid @RequestBody AppPostShareRequest request) {
        return ResponseResult.success(bbsPostService.sharePostToFriend(StpUtil.getLoginIdAsLong(), id, request));
    }
}
