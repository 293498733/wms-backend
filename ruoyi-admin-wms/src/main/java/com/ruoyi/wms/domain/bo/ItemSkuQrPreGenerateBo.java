package com.ruoyi.wms.domain.bo;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class ItemSkuQrPreGenerateBo {

    @Valid
    @NotEmpty(message = "请选择需要生成二维码的规格型号")
    private List<ItemSkuQrPreGenerateLineBo> items;

    @Min(value = 1, message = "有效期不能小于1天")
    @Max(value = 365, message = "有效期不能超过365天")
    private Integer validDays = 90;

    private String remark;
}
