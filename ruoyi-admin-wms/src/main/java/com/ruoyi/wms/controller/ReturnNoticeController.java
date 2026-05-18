package com.ruoyi.wms.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import com.ruoyi.common.idempotent.annotation.RepeatSubmit;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.mybatis.core.page.PageQuery;
import com.ruoyi.common.mybatis.core.page.TableDataInfo;
import com.ruoyi.common.web.core.BaseController;
import com.ruoyi.wms.domain.bo.ReturnNoticeBo;
import com.ruoyi.wms.domain.vo.ReturnNoticeVo;
import com.ruoyi.wms.domain.vo.ReturnableSkuVo;
import com.ruoyi.wms.service.RepairNoticeService;
import com.ruoyi.wms.service.ReturnNoticeService;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 返回通知单Controller
 *
 * @author zcc
 * @date 2026-05-11
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/wms/ReturnNotice")
public class ReturnNoticeController extends BaseController {

    private final ReturnNoticeService returnNoticeService;
    private final RepairNoticeService repairNoticeService;

    /**
     * 接口1：查询返回通知单列表
     */
    @SaCheckPermission("wms:returnNotice:list")
    @GetMapping("/list")
    public TableDataInfo<ReturnNoticeVo> list(ReturnNoticeBo bo, PageQuery pageQuery) {
        return returnNoticeService.queryPageList(bo, pageQuery);
    }

    /**
     * 接口2：获取返回通知单详情
     */
    @SaCheckPermission("wms:returnNotice:query")
    @GetMapping("/{id}")
    public R<ReturnNoticeVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(returnNoticeService.queryById(id));
    }

    /**
     * 接口3：新增返回通知单（保存草稿）
     */
    @SaCheckPermission("wms:returnNotice:add")
    @Log(title = "返回通知单", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Long> add(@Validated(AddGroup.class) @RequestBody ReturnNoticeBo bo) {
        Long id = returnNoticeService.insertByBo(bo);
        return R.ok(id);
    }

    /**
     * 接口4：编辑返回通知单
     */
    @SaCheckPermission("wms:returnNotice:edit")
    @Log(title = "返回通知单", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody ReturnNoticeBo bo) {
        returnNoticeService.updateByBo(bo);
        return R.ok();
    }

    /**
     * 接口5：删除返回通知单
     */
    @SaCheckPermission("wms:returnNotice:remove")
    @Log(title = "返回通知单", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] ids) {
        returnNoticeService.deleteByIds(List.of(ids));
        return R.ok();
    }

    /**
     * 接口6：提交返回通知单
     */
    @SaCheckPermission("wms:returnNotice:edit")
    @Log(title = "返回通知单", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PostMapping("/submit")
    public R<Void> submit(@RequestBody ReturnNoticeBo bo) {
        returnNoticeService.submit(bo);
        return R.ok();
    }

    /**
     * 接口7：确认出库
     */
    @SaCheckPermission("wms:returnNotice:edit")
    @Log(title = "返回通知单", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PostMapping("/confirm/{id}")
    public R<Void> confirm(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        returnNoticeService.confirm(id);
        return R.ok();
    }

    /**
     * 接口8：作废返回通知单
     */
    @SaCheckPermission("wms:returnNotice:edit")
    @Log(title = "返回通知单", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PostMapping("/void/{id}")
    public R<Void> voidById(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        returnNoticeService.voidById(id);
        return R.ok();
    }

    /**
     * 接口9：获取返修通知单可返回 SKU 列表
     */
    @SaCheckPermission("wms:returnNotice:add")
    @GetMapping("/returnableSkus/{repairNoticeId}")
    public R<List<ReturnableSkuVo>> returnableSkus(@NotNull(message = "返修通知单ID不能为空") @PathVariable Long repairNoticeId) {
        List<ReturnableSkuVo> list = repairNoticeService.getReturnableSkus(repairNoticeId);
        return R.ok(list);
    }
}
