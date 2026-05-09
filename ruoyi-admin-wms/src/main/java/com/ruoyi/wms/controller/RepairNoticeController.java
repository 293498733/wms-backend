package com.ruoyi.wms.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import com.ruoyi.common.excel.utils.ExcelUtil;
import com.ruoyi.common.idempotent.annotation.RepeatSubmit;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.mybatis.core.page.PageQuery;
import com.ruoyi.common.mybatis.core.page.TableDataInfo;
import com.ruoyi.common.web.core.BaseController;
import com.ruoyi.wms.domain.bo.RepairNoticeBo;
import com.ruoyi.wms.domain.bo.RepairNoticeConfirmBo;
import com.ruoyi.wms.domain.bo.RepairNoticeMobileSubmitBo;
import com.ruoyi.wms.domain.bo.RepairNoticeRejectBo;
import com.ruoyi.wms.domain.vo.RepairNoticeCheckDetailVo;
import com.ruoyi.wms.domain.vo.RepairNoticeVo;
import com.ruoyi.wms.service.RepairNoticeService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/wms/RepairNotice")
public class RepairNoticeController extends BaseController {

    private final RepairNoticeService repairNoticeService;

    @SaCheckPermission("wms:notice:list")
    @GetMapping("/list")
    public TableDataInfo<RepairNoticeVo> list(RepairNoticeBo bo, PageQuery pageQuery) {
        return repairNoticeService.queryPageList(bo, pageQuery);
    }

    /**
     * 入库单选择返修通知单专用列表：
     * 仅返回当前登录人机构下已提交(status=2)的通知单
     */
    @SaCheckPermission("wms:notice:list")
    @GetMapping("/receiptSelectList")
    public TableDataInfo<RepairNoticeVo> receiptSelectList(@RequestParam(required = false) String noticeNo, PageQuery pageQuery) {
        return repairNoticeService.queryReceiptSelectPage(noticeNo, pageQuery);
    }

    @SaCheckPermission("wms:notice:export")
    @Log(title = "返修通知单", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(RepairNoticeBo bo, HttpServletResponse response) {
        List<RepairNoticeVo> list = repairNoticeService.queryList(bo);
        ExcelUtil.exportExcel(list, "返修通知单", RepairNoticeVo.class, response);
    }

    @SaCheckPermission("wms:notice:query")
    @GetMapping("/{id}")
    public R<RepairNoticeVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(repairNoticeService.queryById(id));
    }

    @SaCheckPermission("wms:notice:add")
    @Log(title = "返修通知单", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody RepairNoticeBo bo) {
        repairNoticeService.insertByBo(bo);
        return R.ok();
    }

    @SaCheckPermission("wms:notice:edit")
    @Log(title = "返修通知单", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody RepairNoticeBo bo) {
        repairNoticeService.updateByBo(bo);
        return R.ok();
    }

    @SaCheckPermission("wms:notice:edit")
    @Log(title = "返修通知单", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping("/draft")
    public R<Void> saveDraft(@RequestBody RepairNoticeBo bo) {
        repairNoticeService.saveDraft(bo);
        return R.ok();
    }

    @SaCheckPermission("wms:notice:edit")
    @Log(title = "返修通知单", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PostMapping("/submit")
    public R<Void> submit(@RequestBody RepairNoticeBo bo) {
        repairNoticeService.submitNotice(bo);
        return R.ok();
    }

    @SaCheckPermission("wms:notice:edit")
    @Log(title = "返修通知单", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping("/mobileSubmit")
    public R<RepairNoticeVo> mobileSubmit(@Validated @RequestBody RepairNoticeMobileSubmitBo bo) {
        return R.ok(repairNoticeService.mobileSubmit(bo));
    }

    @SaCheckPermission("wms:notice:edit")
    @Log(title = "返修通知单", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PostMapping("/startProcess/{id}")
    public R<RepairNoticeCheckDetailVo> startProcess(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(repairNoticeService.startProcess(id));
    }

    @SaCheckPermission("wms:notice:edit")
    @Log(title = "返修通知单-核对通过", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PostMapping("/confirmCheck/{noticeId}")
    public R<Long> confirmCheck(@NotNull(message = "通知单ID不能为空") @PathVariable Long noticeId,
                                @Valid @RequestBody RepairNoticeConfirmBo bo) {
        return R.ok(repairNoticeService.confirmCheck(noticeId, bo));
    }

    @SaCheckPermission("wms:notice:edit")
    @Log(title = "返修通知单-核对退回", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PostMapping("/rejectCheck/{noticeId}")
    public R<Void> rejectCheck(@NotNull(message = "通知单ID不能为空") @PathVariable Long noticeId,
                               @Valid @RequestBody RepairNoticeRejectBo bo) {
        repairNoticeService.rejectCheck(noticeId, bo);
        return R.ok();
    }

    @SaCheckPermission("wms:notice:remove")
    @Log(title = "返修通知单", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] ids) {
        repairNoticeService.deleteByIds(List.of(ids));
        return R.ok();
    }
}
