package com.ruoyi.wms.domain.bo;

import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 返回通知单明细业务对象 return_notice_detail
 *
 * @author zcc
 * @date 2026-05-11
 */
@Data
public class ReturnNoticeDetailBo {

    /**
     * 主键
     */
    private Long id;

    /**
     * 关联返回通知单ID
     */
    private Long returnId;

    /**
     * SKU ID
     */
    @NotNull(message = "SKU不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long skuId;

    /**
     * 规格型号/名称（冗余）
     */
    private String skuName;

    /**
     * 本次返回数量
     */
    @NotNull(message = "返回数量不能为空", groups = {AddGroup.class, EditGroup.class})
    @DecimalMin(value = "0.01", message = "返回数量必须大于0", groups = {AddGroup.class, EditGroup.class})
    private BigDecimal quantity;

    /**
     * 备注
     */
    private String remark;

}
