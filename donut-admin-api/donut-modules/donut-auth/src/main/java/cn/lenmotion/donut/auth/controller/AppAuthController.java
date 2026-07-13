package cn.lenmotion.donut.auth.controller;

import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import cn.lenmotion.donut.auth.entity.AppLoginBody;
import cn.lenmotion.donut.auth.entity.LoginBody;
import cn.lenmotion.donut.auth.service.LoginService;
import cn.lenmotion.donut.core.entity.ResponseResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Tag(name = "App认证")
@RestController
@RequestMapping("/app/auth")
@RequiredArgsConstructor
@Slf4j
public class AppAuthController {

    private final LoginService loginService;

    @Operation(summary = "App登录")
    @PostMapping("/login")
    public ResponseResult<SaTokenInfo> login(@Valid @RequestBody AppLoginBody request, HttpServletRequest httpServletRequest) {
        LoginBody loginBody = new LoginBody();
        loginBody.setUsername(request.getUsername());
        loginBody.setPassword(request.getPassword());
        loginBody.setCode(request.getCode());
        loginBody.setUuid(request.getUuid());
        loginService.login(loginBody, httpServletRequest);
        return ResponseResult.success(StpUtil.getTokenInfo());
    }

    @Operation(summary = "App退出登录")
    @GetMapping("/logout")
    public ResponseResult<Boolean> logout() {
        loginService.logout();
        return ResponseResult.success();
    }
}
