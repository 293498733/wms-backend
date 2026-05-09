package com.ruoyi.wms.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.idempotent.annotation.RepeatSubmit;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.mybatis.core.page.PageQuery;
import com.ruoyi.common.mybatis.core.page.TableDataInfo;
import com.ruoyi.common.web.core.BaseController;
import com.ruoyi.wms.domain.bo.ItemSkuQrPreBo;
import com.ruoyi.wms.domain.bo.ItemSkuQrPreGenerateBo;
import com.ruoyi.wms.domain.vo.ItemSkuQrPreGenerateVo;
import com.ruoyi.wms.domain.vo.ItemSkuQrPreVo;
import com.ruoyi.wms.service.ItemSkuQrPreService;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/wms/itemSkuQrPre")
public class ItemSkuQrPreController extends BaseController {

    private final ItemSkuQrPreService itemSkuQrPreService;

    @GetMapping("/list")
    @SaCheckPermission("wms:item:list")
    public TableDataInfo<ItemSkuQrPreVo> list(ItemSkuQrPreBo bo, PageQuery pageQuery) {
        return itemSkuQrPreService.queryPageList(bo, pageQuery);
    }

    @GetMapping("/listNoPage")
    @SaCheckPermission("wms:item:list")
    public R<List<ItemSkuQrPreVo>> listNoPage(ItemSkuQrPreBo bo) {
        return R.ok(itemSkuQrPreService.queryList(bo));
    }

    @GetMapping("/code/{preCode}")
    @SaCheckPermission("wms:item:list")
    public R<ItemSkuQrPreVo> getByPreCode(@NotBlank(message = "预生成码不能为空") @PathVariable String preCode) {
        return R.ok(itemSkuQrPreService.queryByPreCode(preCode));
    }

    @Log(title = "SKU二维码预生成", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping("/generate")
    @SaCheckPermission("wms:item:edit")
    public R<ItemSkuQrPreGenerateVo> generate(@Validated @RequestBody ItemSkuQrPreGenerateBo bo) {
        return R.ok(itemSkuQrPreService.generate(bo));
    }

    @Log(title = "SKU二维码批次作废", businessType = BusinessType.UPDATE)
    @PutMapping("/cancel/{batchNo}")
    @SaCheckPermission("wms:item:edit")
    public R<Integer> cancelBatch(@NotBlank(message = "批次号不能为空") @PathVariable String batchNo) {
        return R.ok(itemSkuQrPreService.cancelBatch(batchNo));
    }

    @Log(title = "SKU二维码过期标记", businessType = BusinessType.UPDATE)
    @PutMapping("/expire")
    @SaCheckPermission("wms:item:edit")
    public R<Integer> markExpired() {
        return R.ok(itemSkuQrPreService.markExpired());
    }

    @Log(title = "SKU二维码历史清理", businessType = BusinessType.DELETE)
    @DeleteMapping("/clean")
    @SaCheckPermission("wms:item:edit")
    public R<Integer> cleanHistory(@RequestParam(defaultValue = "180") Integer retentionDays) {
        return R.ok(itemSkuQrPreService.cleanHistory(retentionDays));
    }
}
