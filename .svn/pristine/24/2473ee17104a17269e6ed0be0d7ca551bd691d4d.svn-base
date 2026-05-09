package com.ruoyi.wms.domain.bo;

import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import com.ruoyi.common.mybatis.core.domain.BaseEntity;
import com.ruoyi.wms.domain.entity.ItemSku;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = ItemSku.class, reverseConvertGenerate = false)
public class ItemSkuBo extends BaseEntity {

    @NotNull(message = "不能为空", groups = {EditGroup.class})
    private Long id;

    /**
     * 商品名称
     */
    @NotBlank(message = "商品名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String skuName;

    @NotNull(message = "不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long itemId;

    /**
     * 条码
     */
    @NotBlank(message = "条码不能为空", groups = {AddGroup.class, EditGroup.class})
    private String barcode;

    /**
     * 编码：后端自动等于 barcode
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
     * 维修状态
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

    private String itemName;
    private String itemCode;
    private String itemCategory;
    private Long itemBrand;

    /**
     * 返修通知单号（用于按返修单关联SKU过滤）
     */
    private String repairNoticeNo;

    /**
     * 当前登录机构ID（服务端注入，用于返修单关联SKU权限过滤）
     */
    private Long currentDeptId;

    /**
     * 查询时按仓库过滤（用于入库场景排除已在库物品）
     */
    private Long warehouseId;

    /**
     * 是否排除当前仓已在库物品
     */
    private Boolean excludeInStock;

    /**
     * SKU ID 白名单（用于精确过滤）
     */
    private List<Long> skuIds;

    /**
     * 当前返修通知单ID（用于编辑时排除“其他通知单”占用SKU）
     */
    private Long currentNoticeId;
}
