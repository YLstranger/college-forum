package cn.lenmotion.donut.system.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import cn.lenmotion.donut.core.entity.PageResult;
import cn.lenmotion.donut.core.entity.ResponseResult;
import cn.lenmotion.donut.system.entity.query.AppChatMessageQuery;
import cn.lenmotion.donut.system.entity.query.AppChatSessionQuery;
import cn.lenmotion.donut.system.entity.request.AppChatMessageRequest;
import cn.lenmotion.donut.system.entity.vo.app.AppChatMessageVO;
import cn.lenmotion.donut.system.entity.vo.app.AppChatSessionVO;
import cn.lenmotion.donut.system.service.BbsChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "App聊天")
@RestController
@RequestMapping("/app/chat")
@RequiredArgsConstructor
@SaCheckLogin
public class AppChatController {

    private final BbsChatService bbsChatService;

    @Operation(summary = "会话列表")
    @GetMapping("/session/list")
    public ResponseResult<PageResult<AppChatSessionVO>> sessionList(AppChatSessionQuery query) {
        return ResponseResult.success(bbsChatService.getSessionPage(StpUtil.getLoginIdAsLong(), query));
    }

    @Operation(summary = "会话消息列表")
    @GetMapping("/session/{id}/messages")
    public ResponseResult<PageResult<AppChatMessageVO>> messageList(@PathVariable Long id, AppChatMessageQuery query) {
        return ResponseResult.success(bbsChatService.getMessagePage(StpUtil.getLoginIdAsLong(), id, query));
    }

    @Operation(summary = "标记会话已读")
    @PostMapping("/session/{id}/read")
    public ResponseResult<Boolean> readSession(@PathVariable Long id) {
        return ResponseResult.success(bbsChatService.readSession(StpUtil.getLoginIdAsLong(), id));
    }

    @Operation(summary = "删除会话")
    @DeleteMapping("/session/{id}")
    public ResponseResult<Boolean> deleteSession(@PathVariable Long id) {
        return ResponseResult.success(bbsChatService.deleteSession(StpUtil.getLoginIdAsLong(), id));
    }

    @Operation(summary = "发送消息")
    @PostMapping("/message")
    public ResponseResult<AppChatMessageVO> sendMessage(@Valid @RequestBody AppChatMessageRequest request) {
        return ResponseResult.success(bbsChatService.sendMessage(StpUtil.getLoginIdAsLong(), request));
    }

    @Operation(summary = "撤回消息")
    @PostMapping("/message/{id}/revoke")
    public ResponseResult<Boolean> revokeMessage(@PathVariable Long id) {
        return ResponseResult.success(bbsChatService.revokeMessage(StpUtil.getLoginIdAsLong(), id));
    }
}
