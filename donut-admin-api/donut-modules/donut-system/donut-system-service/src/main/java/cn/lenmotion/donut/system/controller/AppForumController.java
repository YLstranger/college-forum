package cn.lenmotion.donut.system.controller;

import cn.lenmotion.donut.core.entity.ResponseResult;
import cn.lenmotion.donut.system.entity.vo.app.AppForumVO;
import cn.lenmotion.donut.system.service.BbsForumService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "App板块")
@RestController
@RequestMapping("/app/forum")
@RequiredArgsConstructor
public class AppForumController {

    private final BbsForumService bbsForumService;

    @Operation(summary = "板块列表")
    @GetMapping("/list")
    public ResponseResult<List<AppForumVO>> list() {
        return ResponseResult.success(bbsForumService.listEnabledForums());
    }
}
