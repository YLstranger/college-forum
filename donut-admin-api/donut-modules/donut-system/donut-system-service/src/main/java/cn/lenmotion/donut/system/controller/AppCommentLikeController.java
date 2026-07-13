package cn.lenmotion.donut.system.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import cn.lenmotion.donut.core.entity.ResponseResult;
import cn.lenmotion.donut.system.service.BbsCommentLikeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "App评论点赞")
@RestController
@RequestMapping("/app/comment")
@RequiredArgsConstructor
public class AppCommentLikeController {

    private final BbsCommentLikeService bbsCommentLikeService;

    @SaCheckLogin
    @Operation(summary = "点赞评论")
    @PostMapping("/{id}/like")
    public ResponseResult<Boolean> like(@PathVariable Long id) {
        return ResponseResult.success(bbsCommentLikeService.likeComment(StpUtil.getLoginIdAsLong(), id));
    }

    @SaCheckLogin
    @Operation(summary = "取消点赞评论")
    @DeleteMapping("/{id}/like")
    public ResponseResult<Boolean> unlike(@PathVariable Long id) {
        return ResponseResult.success(bbsCommentLikeService.unlikeComment(StpUtil.getLoginIdAsLong(), id));
    }
}
