package com.ruoyi.wms.domain.bo;

import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 物流单明细业务对象 repair_logistics_order_detail
 *
 * @author zcc
 * @date 2026-05-12
 */
@Data
public class RepairLogisticsOrderDetailBo {

    /**
     * 主键
     */
    private Long id;

    /**
     * 关联物流单ID
     */
    private Long orderId;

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
     * 数量
     */
    @NotNull(message = "数量不能为空", groups = {AddGroup.class, EditGroup.class})
    @DecimalMin(value = "0.01", message = "数量必须大于0", groups = {AddGroup.class, EditGroup.class})
    private BigDecimal quantity;

    /**
     * 备注
     */
    private String remark;

}
/*
## Key Decisions
- plain POJO，不继承 BaseEntity，与 ReturnNoticeDetailBo 模式一致
- skuId 和 quantity 使用 @NotNull + @DecimalMin 校验，与现有明细 BO 校验规则一致
- orderId 在明细 BO 中不校验（由 Service 层在组装时设置）
- 集成约定：skuName 为冗余字段，由前端传入或 Service 层根据 skuId 回填
 */
