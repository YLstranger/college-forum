package cn.lenmotion.donut.system.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import cn.lenmotion.donut.core.entity.PageResult;
import cn.lenmotion.donut.core.entity.ResponseResult;
import cn.lenmotion.donut.system.entity.query.AppCommentQuery;
import cn.lenmotion.donut.system.entity.request.AppCommentRequest;
import cn.lenmotion.donut.system.entity.vo.app.AppCommentVO;
import cn.lenmotion.donut.system.service.BbsCommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "App评论")
@RestController
@RequestMapping("/app/comment")
@RequiredArgsConstructor
public class AppCommentController {

    private final BbsCommentService bbsCommentService;

    @Operation(summary = "评论列表")
    @GetMapping("/list")
    public ResponseResult<PageResult<AppCommentVO>> list(AppCommentQuery query) {
        Long currentUserId = StpUtil.isLogin() ? StpUtil.getLoginIdAsLong() : null;
        return ResponseResult.success(bbsCommentService.getCommentPage(query, currentUserId));
    }

    @Operation(summary = "评论详情")
    @GetMapping("/{id}")
    public ResponseResult<AppCommentVO> detail(@PathVariable Long id) {
        Long currentUserId = StpUtil.isLogin() ? StpUtil.getLoginIdAsLong() : null;
        return ResponseResult.success(bbsCommentService.getCommentDetail(id, currentUserId));
    }

    @SaCheckLogin
    @Operation(summary = "发表评论")
    @PostMapping
    public ResponseResult<Boolean> create(@Valid @RequestBody AppCommentRequest request) {
        return ResponseResult.success(bbsCommentService.createComment(StpUtil.getLoginIdAsLong(), request));
    }

    @SaCheckLogin
    @Operation(summary = "删除评论")
    @DeleteMapping("/{id}")
    public ResponseResult<Boolean> delete(@PathVariable Long id) {
        return ResponseResult.success(bbsCommentService.deleteComment(StpUtil.getLoginIdAsLong(), id));
    }
}
