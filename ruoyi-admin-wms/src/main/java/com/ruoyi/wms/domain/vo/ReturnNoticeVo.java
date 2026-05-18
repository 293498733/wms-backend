package com.ruoyi.wms.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.common.excel.annotation.ExcelDictFormat;
import com.ruoyi.common.excel.convert.ExcelDictConvert;
import com.ruoyi.wms.domain.entity.ReturnNotice;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 返回通知单视图对象 return_notice
 *
 * @author zcc
 * @date 2026-05-11
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = ReturnNotice.class)
public class ReturnNoticeVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @ExcelProperty(value = "主键ID")
    private Long id;

    /**
     * 返回通知单号
     */
    @ExcelProperty(value = "返回通知单号")
    private String returnNoticeNo;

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
    @ExcelDictFormat(dictType = "return_notice_status")
    private String status;

    /**
     * 出库仓库ID
     */
    @ExcelProperty(value = "出库仓库ID")
    private Long warehouseId;

    /**
     * 出库仓库名称
     */
    @ExcelProperty(value = "出库仓库名称")
    private String warehouseName;

    /**
     * 总返回数量
     */
    @ExcelProperty(value = "总返回数量")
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
     * 处理人ID
     */
    @ExcelProperty(value = "处理人ID")
    private Long handlerId;

    /**
     * 处理人名称
     */
    @ExcelProperty(value = "处理人名称")
    private String handlerName;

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
    private Date createTime;

    /**
     * 更新人
     */
    @ExcelProperty(value = "更新人")
    private String updateBy;

    /**
     * 更新时间
     */
    @ExcelProperty(value = "更新时间")
    private Date updateTime;

    /**
     * 明细列表
     */
    private List<ReturnNoticeDetailVo> details;

}
