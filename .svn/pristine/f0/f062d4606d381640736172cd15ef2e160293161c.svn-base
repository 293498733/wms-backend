package com.ruoyi.wms.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.wms.domain.entity.ItemSku;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = ItemSku.class)
public class ItemSkuVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty(value = "")
    private Long id;

    /**
     * 商品名称
     */
    @ExcelProperty(value = "商品名称")
    private String skuName;

    private Long itemId;

    /**
     * 条码
     */
    @ExcelProperty(value = "条码")
    private String barcode;

    /**
     * 编号（与条码一致）
     */
    @ExcelProperty(value = "编号")
    private String skuCode;

    @ExcelProperty(value = "长(cm)")
    private BigDecimal length;

    @ExcelProperty(value = "宽(cm)")
    private BigDecimal width;

    @ExcelProperty(value = "高(cm)")
    private BigDecimal height;

    @ExcelProperty(value = "毛重(kg)")
    private BigDecimal grossWeight;

    @ExcelProperty(value = "净重(kg)")
    private BigDecimal netWeight;

    /**
     * 原字段保留不使用
     */
    private BigDecimal costPrice;
    private BigDecimal sellingPrice;

    /**
     * 维修状态
     */
    @ExcelProperty(value = "维修状态")
    private Integer repairStatus;

    /**
     * 故障类型
     */
    @ExcelProperty(value = "故障类型")
    private String faultType;

    /**
     * 故障描述
     */
    @ExcelProperty(value = "故障描述")
    private String faultDesc;

    /**
     * 维修单位
     */
    @ExcelProperty(value = "维修单位")
    private String repairVendor;

    /**
     * 送修时间
     */
    @ExcelProperty(value = "送修时间")
    private Date sendRepairTime;

    /**
     * 维修完成时间
     */
    @ExcelProperty(value = "维修完成时间")
    private Date repairFinishTime;

    /**
     * 回寄时间
     */
    @ExcelProperty(value = "回寄时间")
    private Date returnTime;

    /**
     * 维修备注
     */
    @ExcelProperty(value = "维修备注")
    private String repairRemark;
}
