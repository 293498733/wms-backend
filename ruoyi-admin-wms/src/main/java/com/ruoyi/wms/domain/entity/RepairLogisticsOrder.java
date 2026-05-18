package com.ruoyi.wms.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.mybatis.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.math.BigDecimal;

/**
 * 物流单对象 repair_logistics_order
 *
 * @author zcc
 * @date 2026-05-12
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("repair_logistics_order")
public class RepairLogisticsOrder extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 物流单号
     */
    private String orderNo;

    /**
     * 关联返修通知单ID
     */
    private Long repairNoticeId;

    /**
     * 状态：0草稿 2已提交 3已发货 9作废
     */
    private String status;

    /**
     * 总数量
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
     * 备注
     */
    private String remark;

    /**
     * 删除标志(0正常 2已删除)
     */
    private String delFlag;

}
/*
## Key Decisions
- 继承 BaseEntity 以复用审计字段（del_flag, create_by, create_time, update_by, update_time）
- @TableName("repair_logistics_order") 与数据库表名保持一致
- status 字段默认值 "0"（草稿）由业务层处理，实体中不设默认值以保持与 MyBatis-Plus 行为一致
- 集成约定：与 ReturnNotice 实体模式一致，使用 @TableId 标注主键，字段命名遵循驼峰映射下划线
- 注意：status 字段需要配合字典数据使用，字典类型建议为 repair_logistics_order_status
 */
