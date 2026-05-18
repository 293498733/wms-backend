package com.ruoyi.wms.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.math.BigDecimal;

/**
 * 返回通知单明细对象 return_notice_detail
 *
 * @author zcc
 * @date 2026-05-11
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("return_notice_detail")
public class ReturnNoticeDetail {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 关联返回通知单ID
     */
    private Long returnId;

    /**
     * SKU ID
     */
    private Long skuId;

    /**
     * 规格型号/名称（冗余）
     */
    private String skuName;

    /**
     * 本次返回数量
     */
    private BigDecimal quantity;

    /**
     * 备注
     */
    private String remark;

}
