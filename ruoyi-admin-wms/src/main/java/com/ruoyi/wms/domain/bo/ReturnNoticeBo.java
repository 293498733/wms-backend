package com.ruoyi.wms.domain.bo;

import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import com.ruoyi.common.mybatis.core.domain.BaseEntity;
import com.ruoyi.wms.domain.entity.ReturnNotice;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.List;

/**
 * 返回通知单业务对象 return_notice
 *
 * @author zcc
 * @date 2026-05-11
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = ReturnNotice.class, reverseConvertGenerate = false)
public class ReturnNoticeBo extends BaseEntity {

    /**
     * 主键ID
     */
    @NotNull(message = "主键ID不能为空", groups = {EditGroup.class})
    private Long id;

    /**
     * 返回通知单号
     */
    private String returnNoticeNo;

    /**
     * 关联返修通知单ID
     */
    @NotNull(message = "关联返修通知单不能为空", groups = {AddGroup.class, EditGroup.class})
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
     * 返回明细列表
     */
    @NotEmpty(message = "明细不能为空", groups = {AddGroup.class, EditGroup.class})
    private List<ReturnNoticeDetailBo> details;

}
