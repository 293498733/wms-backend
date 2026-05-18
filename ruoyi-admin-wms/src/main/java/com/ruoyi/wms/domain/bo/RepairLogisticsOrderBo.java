package com.ruoyi.wms.domain.bo;

import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import com.ruoyi.common.mybatis.core.domain.BaseEntity;
import com.ruoyi.wms.domain.entity.RepairLogisticsOrder;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.List;

/**
 * 物流单业务对象 repair_logistics_order
 *
 * @author zcc
 * @date 2026-05-12
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = RepairLogisticsOrder.class, reverseConvertGenerate = false)
public class RepairLogisticsOrderBo extends BaseEntity {

    /**
     * 主键ID
     */
    @NotNull(message = "主键ID不能为空", groups = {EditGroup.class})
    private Long id;

    /**
     * 物流单号
     */
    private String orderNo;

    /**
     * 关联返修通知单ID
     */
    @NotNull(message = "关联返修通知单不能为空", groups = {AddGroup.class, EditGroup.class})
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
     * 物流明细列表
     */
    @NotEmpty(message = "明细不能为空", groups = {AddGroup.class, EditGroup.class})
    private List<RepairLogisticsOrderDetailBo> details;

}
/*
## Key Decisions
- 继承 BaseEntity 以复用审计字段，与 ReturnNoticeBo 模式一致
- @AutoMapper(target = RepairLogisticsOrder.class, reverseConvertGenerate = false) 支持 BO→Entity 转换，禁止反向生成
- id 字段仅在 EditGroup 非空校验，repairNoticeId 在 AddGroup/EditGroup 均校验
- details 字段使用 @NotEmpty 校验确保明细列表不为空
- 集成约定：status 默认值 "0" 由业务层或 Service 层在新增时设置
 */
