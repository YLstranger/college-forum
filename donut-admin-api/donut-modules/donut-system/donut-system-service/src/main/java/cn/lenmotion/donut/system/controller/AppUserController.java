package cn.lenmotion.donut.system.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import cn.lenmotion.donut.core.entity.PageResult;
import cn.lenmotion.donut.core.entity.ResponseResult;
import cn.lenmotion.donut.system.entity.query.AppUserRelationQuery;
import cn.lenmotion.donut.system.entity.request.AppUserBioUpdateRequest;
import cn.lenmotion.donut.system.entity.request.AppUserProfileUpdateRequest;
import cn.lenmotion.donut.system.entity.vo.app.AppCurrentUserVO;
import cn.lenmotion.donut.system.entity.vo.app.AppUserProfileVO;
import cn.lenmotion.donut.system.entity.vo.app.AppUserRelationVO;
import cn.lenmotion.donut.system.service.BbsPostService;
import cn.lenmotion.donut.system.service.BbsUserFollowService;
import cn.lenmotion.donut.system.service.BbsUserProfileService;
import cn.lenmotion.donut.system.service.SysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "App用户")
@RestController
@RequestMapping("/app/user")
@RequiredArgsConstructor
public class AppUserController {

    private final BbsPostService bbsPostService;
    private final BbsUserFollowService bbsUserFollowService;
    private final BbsUserProfileService bbsUserProfileService;
    private final SysUserService sysUserService;

    @SaCheckLogin
    @Operation(summary = "当前用户")
    @GetMapping("/me")
    public ResponseResult<AppCurrentUserVO> currentUser() {
        return ResponseResult.success(bbsPostService.buildCurrentUser(StpUtil.getLoginIdAsLong()));
    }

    @Operation(summary = "他人主页资料")
    @GetMapping("/{id}/profile")
    public ResponseResult<AppUserProfileVO> userProfile(@PathVariable Long id) {
        Long currentUserId = StpUtil.isLogin() ? StpUtil.getLoginIdAsLong() : null;
        return ResponseResult.success(bbsPostService.buildUserProfile(id, currentUserId));
    }

    @SaCheckLogin
    @Operation(summary = "更新个人简介")
    @PutMapping("/me/bio")
    public ResponseResult<Boolean> updateBio(@Valid @RequestBody AppUserBioUpdateRequest request) {
        return ResponseResult.success(bbsUserProfileService.updateBio(StpUtil.getLoginIdAsLong(), request.getBio()));
    }

    @SaCheckLogin
    @Operation(summary = "更新个人信息")
    @PutMapping("/me/profile")
    public ResponseResult<Boolean> updateProfile(@Valid @RequestBody AppUserProfileUpdateRequest request) {
        return ResponseResult.success(sysUserService.updateAppProfile(
                StpUtil.getLoginIdAsLong(),
                request.getNickName(),
                request.getSex()
        ));
    }

    @SaCheckLogin
    @Operation(summary = "关注用户")
    @PostMapping("/{id}/follow")
    public ResponseResult<Boolean> follow(@PathVariable Long id) {
        return ResponseResult.success(bbsUserFollowService.follow(StpUtil.getLoginIdAsLong(), id));
    }

    @SaCheckLogin
    @Operation(summary = "取消关注用户")
    @DeleteMapping("/{id}/follow")
    public ResponseResult<Boolean> unfollow(@PathVariable Long id) {
        return ResponseResult.success(bbsUserFollowService.unfollow(StpUtil.getLoginIdAsLong(), id));
    }

    @SaCheckLogin
    @Operation(summary = "粉丝列表")
    @GetMapping("/{id}/followers")
    public ResponseResult<PageResult<AppUserRelationVO>> followers(@PathVariable Long id, AppUserRelationQuery query) {
        return ResponseResult.success(bbsUserFollowService.getFollowers(id, StpUtil.getLoginIdAsLong(), query));
    }

    @SaCheckLogin
    @Operation(summary = "关注列表")
    @GetMapping("/{id}/following")
    public ResponseResult<PageResult<AppUserRelationVO>> following(@PathVariable Long id, AppUserRelationQuery query) {
        return ResponseResult.success(bbsUserFollowService.getFollowing(id, StpUtil.getLoginIdAsLong(), query));
    }
}
