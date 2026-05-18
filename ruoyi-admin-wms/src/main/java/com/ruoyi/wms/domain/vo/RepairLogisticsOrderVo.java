package com.ruoyi.wms.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.common.excel.annotation.ExcelDictFormat;
import com.ruoyi.common.excel.convert.ExcelDictConvert;
import com.ruoyi.wms.domain.entity.RepairLogisticsOrder;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 物流单视图对象 repair_logistics_order
 *
 * @author zcc
 * @date 2026-05-12
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = RepairLogisticsOrder.class)
public class RepairLogisticsOrderVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @ExcelProperty(value = "主键ID")
    private Long id;

    /**
     * 物流单号
     */
    @ExcelProperty(value = "物流单号")
    private String orderNo;

    /**
     * 关联返修通知单ID
     */
    @ExcelProperty(value = "关联返修通知单ID")
    private Long repairNoticeId;

    /**
     * 关联返修通知单号（冗余展示）
     */
    @ExcelProperty(value = "关联返修通知单号")
    private String repairNoticeNo;

    /**
     * 状态
     */
    @ExcelProperty(value = "状态", converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "repair_logistics_order_status")
    private String status;

    /**
     * 总数量
     */
    @ExcelProperty(value = "总数量")
    private BigDecimal totalQuantity;

    /**
     * 物流公司
     */
    @ExcelProperty(value = "物流公司")
    private String logisticsCompany;

    /**
     * 物流单号
     */
    @ExcelProperty(value = "物流单号")
    private String logisticsNo;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

    /**
     * 创建人
     */
    @ExcelProperty(value = "创建人")
    private String createBy;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private LocalDateTime createTime;

    /**
     * 更新人
     */
    @ExcelProperty(value = "更新人")
    private String updateBy;

    /**
     * 更新时间
     */
    @ExcelProperty(value = "更新时间")
    private LocalDateTime updateTime;

    /**
     * 明细列表
     */
    private List<RepairLogisticsOrderDetailVo> details;

}
/*
## Key Decisions
- 实现 Serializable 并定义 serialVersionUID，与 ReturnNoticeVo 模式一致
- @AutoMapper(target = RepairLogisticsOrder.class) 支持 Entity→VO 自动映射
- repairNoticeNo 为冗余展示字段（关联返修通知单号），与 ReturnNoticeVo.repairNoticeNo 同理
- 字典类型 repair_logistics_order_status 需在字典表中预先配置
- 继承 BaseEntity 的审计字段（createBy, createTime, updateBy, updateTime）也在 VO 中导出
- details 列表使用 @ExcelIgnoreUnannotated（默认），不会被 EasyExcel 导出为列
 */
