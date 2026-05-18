package com.ruoyi.wms.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.ruoyi.wms.domain.entity.ReturnNoticeDetail;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 返回通知单明细视图对象 return_notice_detail
 *
 * @author zcc
 * @date 2026-05-11
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = ReturnNoticeDetail.class)
public class ReturnNoticeDetailVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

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
