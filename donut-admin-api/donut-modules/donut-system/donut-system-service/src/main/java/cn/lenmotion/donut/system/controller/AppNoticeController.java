package cn.lenmotion.donut.system.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import cn.lenmotion.donut.core.entity.PageResult;
import cn.lenmotion.donut.core.entity.ResponseResult;
import cn.lenmotion.donut.system.entity.query.AppNoticeQuery;
import cn.lenmotion.donut.system.entity.vo.app.AppNoticeUnreadVO;
import cn.lenmotion.donut.system.entity.vo.app.AppNoticeVO;
import cn.lenmotion.donut.system.service.BbsNoticeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "App通知")
@RestController
@RequestMapping("/app/notice")
@RequiredArgsConstructor
public class AppNoticeController {

    private final BbsNoticeService bbsNoticeService;

    @SaCheckLogin
    @Operation(summary = "通知列表")
    @GetMapping("/list")
    public ResponseResult<PageResult<AppNoticeVO>> list(AppNoticeQuery query) {
        return ResponseResult.success(bbsNoticeService.getNoticePage(StpUtil.getLoginIdAsLong(), query));
    }

    @SaCheckLogin
    @Operation(summary = "未读统计")
    @GetMapping("/unread-count")
    public ResponseResult<AppNoticeUnreadVO> unreadCount() {
        return ResponseResult.success(bbsNoticeService.getUnreadCount(StpUtil.getLoginIdAsLong()));
    }

    @SaCheckLogin
    @Operation(summary = "标记单条已读")
    @PostMapping("/{id}/read")
    public ResponseResult<Boolean> read(@PathVariable Long id) {
        return ResponseResult.success(bbsNoticeService.readNotice(StpUtil.getLoginIdAsLong(), id));
    }

    @SaCheckLogin
    @Operation(summary = "全部标记已读")
    @PostMapping("/read-all")
    public ResponseResult<Boolean> readAll(@RequestParam(required = false) String type) {
        return ResponseResult.success(bbsNoticeService.readAllNotice(StpUtil.getLoginIdAsLong(), type));
    }
}
