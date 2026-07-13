package cn.lenmotion.donut.system.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.lenmotion.donut.core.annotation.OperationLog;
import cn.lenmotion.donut.core.entity.BaseUpdateStatus;
import cn.lenmotion.donut.core.entity.PageResult;
import cn.lenmotion.donut.core.entity.ResponseResult;
import cn.lenmotion.donut.core.utils.PageUtils;
import cn.lenmotion.donut.system.entity.po.BbsForum;
import cn.lenmotion.donut.system.entity.query.BbsForumQuery;
import cn.lenmotion.donut.system.entity.request.BbsForumRequest;
import cn.lenmotion.donut.system.service.BbsForumService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author scour
 */
@Tag(name = "论坛板块管理")
@RestController
@RequestMapping("/system/bbsForum")
@RequiredArgsConstructor
public class BbsForumController {

    private final BbsForumService bbsForumService;

    @SaCheckPermission("system:bbsForum:list")
    @Operation(summary = "论坛板块管理列表")
    @GetMapping("/list")
    public ResponseResult<PageResult<BbsForum>> list(BbsForumQuery query) {
        IPage<BbsForum> list = bbsForumService.selectPageList(query);
        return ResponseResult.success(PageUtils.getPageResult(list));
    }

    @SaCheckPermission("system:bbsForum:save")
    @Operation(summary = "新增或修改论坛板块管理")
    @OperationLog("新增或修改论坛板块管理")
    @PostMapping
    public ResponseResult<Boolean> saveOrUpdate(@Validated @RequestBody BbsForumRequest bbsForum) {
        return ResponseResult.success(bbsForumService.saveOrUpdate(bbsForum));
    }

    @SaCheckPermission("system:bbsForum:remove")
    @Operation(summary = "删除论坛板块管理")
    @OperationLog("删除论坛板块管理")
    @DeleteMapping("/{ids}")
    public ResponseResult<Boolean> remove(@PathVariable List<Long> ids) {
        return ResponseResult.success(bbsForumService.removeByIds(ids));
    }

    @SaCheckPermission("system:bbsForum:status")
    @Operation(summary = "更新论坛板块管理状态")
    @OperationLog("更新论坛板块管理状态")
    @PutMapping("status")
    public ResponseResult<Boolean> updateStatus(@Validated @RequestBody BaseUpdateStatus request) {
        return ResponseResult.success(bbsForumService.updateStatus(request));
    }

}
