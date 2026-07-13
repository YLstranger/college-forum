package cn.lenmotion.donut.system.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import cn.lenmotion.donut.core.constants.BaseConstants;
import cn.lenmotion.donut.core.entity.LoginInfo;
import cn.lenmotion.donut.core.entity.ResponseResult;
import cn.lenmotion.donut.system.entity.vo.app.AppHomeMetricsVO;
import cn.lenmotion.donut.system.service.AppHomeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "App首页")
@RestController
@RequestMapping("/app/home")
@RequiredArgsConstructor
public class AppHomeController {

    private final AppHomeService appHomeService;

    @SaCheckLogin
    @Operation(summary = "首页统计")
    @GetMapping("/metrics")
    public ResponseResult<AppHomeMetricsVO> metrics() {
        LoginInfo loginInfo = (LoginInfo) StpUtil.getSession().get(BaseConstants.SESSION_LOGIN_INFO);
        Long tenantId = loginInfo == null ? null : loginInfo.getTenantId();
        return ResponseResult.success(appHomeService.getMetrics(tenantId));
    }
}
