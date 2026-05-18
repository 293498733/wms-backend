package com.ruoyi.wms.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.mybatis.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.math.BigDecimal;

/**
 * 返回通知单对象 return_notice
 *
 * @author zcc
 * @date 2026-05-11
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("return_notice")
public class ReturnNotice extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 返回通知单号
     */
    private String returnNoticeNo;

    /**
     * 关联返修通知单ID
     */
    private Long repairNoticeId;

    /**
     * 状态：0草稿 2已提交 3已出库 9作废
     */
    private String status;

    /**
     * 出库仓库ID
     */
    private Long warehouseId;

    /**
     * 总返回数量
     */
    private BigDecimal totalQuantity;

    /**
     * 物流公司
     */
    private String logisticsCompany;

    /**
     * 物流单号
     */
    private String logisticsNo;

    /**
     * 处理人ID
     */
    private Long handlerId;

    /**
     * 处理人名称
     */
    private String handlerName;

    /**
     * 备注
     */
    private String remark;

    /**
     * 删除标志(0正常 2已删除)
     */
    private String delFlag;

}
