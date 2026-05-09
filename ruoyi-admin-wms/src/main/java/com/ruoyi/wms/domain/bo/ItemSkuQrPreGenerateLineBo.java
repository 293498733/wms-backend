package com.ruoyi.wms.domain.bo;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ItemSkuQrPreGenerateLineBo {

    @NotNull(message = "规格型号ID不能为空")
    private Long itemId;

    @NotNull(message = "生成数量不能为空")
    @Min(value = 1, message = "生成数量不能小于1")
    @Max(value = 1000, message = "单个规格型号生成数量不能超过1000")
    private Integer quantity;
}
