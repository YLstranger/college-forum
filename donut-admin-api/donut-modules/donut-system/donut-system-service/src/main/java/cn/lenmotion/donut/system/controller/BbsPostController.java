package cn.lenmotion.donut.system.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.lenmotion.donut.core.annotation.OperationLog;
import cn.lenmotion.donut.core.entity.BaseUpdateStatus;
import cn.lenmotion.donut.core.entity.PageResult;
import cn.lenmotion.donut.core.entity.ResponseResult;
import cn.lenmotion.donut.core.utils.PageUtils;
import cn.lenmotion.donut.system.entity.po.BbsPost;
import cn.lenmotion.donut.system.entity.query.BbsPostQuery;
import cn.lenmotion.donut.system.entity.request.BbsPostRequest;
import cn.lenmotion.donut.system.service.BbsPostService;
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
@Tag(name = "发帖管理")
@RestController
@RequestMapping("/system/bbsPost")
@RequiredArgsConstructor
public class BbsPostController {

    private final BbsPostService bbsPostService;

    @SaCheckPermission("system:bbsPost:list")
    @Operation(summary = "发帖管理列表")
    @GetMapping("/list")
    public ResponseResult<PageResult<BbsPost>> list(BbsPostQuery query) {
        IPage<BbsPost> list = bbsPostService.selectPageList(query);
        return ResponseResult.success(PageUtils.getPageResult(list));
    }

    @SaCheckPermission("system:bbsPost:save")
    @Operation(summary = "新增或修改发帖管理")
    @OperationLog("新增或修改发帖管理")
    @PostMapping
    public ResponseResult<Boolean> saveOrUpdate(@Validated @RequestBody BbsPostRequest bbsPost) {
        return ResponseResult.success(bbsPostService.saveOrUpdate(bbsPost));
    }

    @SaCheckPermission("system:bbsPost:remove")
    @Operation(summary = "删除发帖管理")
    @OperationLog("删除发帖管理")
    @DeleteMapping("/{ids}")
    public ResponseResult<Boolean> remove(@PathVariable List<Long> ids) {
        return ResponseResult.success(bbsPostService.removeByIds(ids));
    }

    @SaCheckPermission("system:bbsPost:status")
    @Operation(summary = "更新发帖管理状态")
    @OperationLog("更新发帖管理状态")
    @PutMapping("status")
    public ResponseResult<Boolean> updateStatus(@Validated @RequestBody BaseUpdateStatus request) {
        return ResponseResult.success(bbsPostService.updateStatus(request));
    }

}
