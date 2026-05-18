package com.ruoyi.wms.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.ruoyi.wms.domain.entity.RepairLogisticsOrderDetail;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 物流单明细视图对象 repair_logistics_order_detail
 *
 * @author zcc
 * @date 2026-05-12
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = RepairLogisticsOrderDetail.class)
public class RepairLogisticsOrderDetailVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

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
- 实现 Serializable 并定义 serialVersionUID，与 ReturnNoticeDetailVo 模式一致
- @AutoMapper(target = RepairLogisticsOrderDetail.class) 支持 Entity→VO 自动映射
- 所有字段均导出，不添加 ExcelProperty 注解（与 ReturnNoticeDetailVo 一致，由调用方控制导出范围）
- 集成约定：作为 RepairLogisticsOrderVo.details 列表中的元素使用
 */
