package com.ruoyi.wms.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.math.BigDecimal;

/**
 * 物流单明细对象 repair_logistics_order_detail
 *
 * @author zcc
 * @date 2026-05-12
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("repair_logistics_order_detail")
public class RepairLogisticsOrderDetail {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 关联物流单ID
     */
    private Long orderId;

    /**
     * SKU ID
     */
    private Long skuId;

    /**
     * 规格型号/名称（冗余）
     */
    private String skuName;

    /**
     * 数量
     */
    private BigDecimal quantity;

    /**
     * 备注
     */
    private String remark;

}
/*
## Key Decisions
- 不继承 BaseEntity，与 ReturnNoticeDetail 模式一致
- @EqualsAndHashCode(callSuper = false) 因不继承基类，显式声明为 false
- orderId 字段对应主表主键，用于关联 RepairLogisticsOrder.id
- 集成约定：与 ReturnNoticeDetail 实体模式一致，plain POJO 仅含业务字段
 */
