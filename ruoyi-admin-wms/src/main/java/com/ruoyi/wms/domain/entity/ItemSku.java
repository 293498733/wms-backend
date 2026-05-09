package com.ruoyi.wms.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.mybatis.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.math.BigDecimal;
import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wms_item_sku")
public class ItemSku extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    /**
     * 商品名称（原 sku_name）
     */
    private String skuName;

    private Long itemId;

    /**
     * 条码
     */
    private String barcode;

    /**
     * 编码（后端自动等于 barcode）
     */
    private String skuCode;

    private BigDecimal length;
    private BigDecimal width;
    private BigDecimal height;

    private BigDecimal grossWeight;
    private BigDecimal netWeight;

    /**
     * 原字段保留不使用
     */
    private BigDecimal costPrice;
    private BigDecimal sellingPrice;

    /**
     * 维修状态：0待送修 1送修中 2维修中 3已修复 4待回寄 5已回寄 6报废
     */
    private Integer repairStatus;

    /**
     * 故障类型
     */
    private String faultType;

    /**
     * 故障描述
     */
    private String faultDesc;

    /**
     * 维修单位
     */
    private String repairVendor;

    /**
     * 送修时间
     */
    private Date sendRepairTime;

    /**
     * 维修完成时间
     */
    private Date repairFinishTime;

    /**
     * 回寄时间
     */
    private Date returnTime;

    /**
     * 维修备注
     */
    private String repairRemark;
}
