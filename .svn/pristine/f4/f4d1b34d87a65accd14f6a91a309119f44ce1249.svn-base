package com.ruoyi.wms.domain.bo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 移动端返修通知单轻量提交对象
 */
@Data
public class RepairNoticeMobileSubmitBo {

    /**
     * 处理机构ID
     */
    @NotNull(message = "处理机构ID不能为空")
    private Long handlerDeptId;

    /**
     * 处理机构名称
     */
    @NotBlank(message = "处理机构名称不能为空")
    private String handlerDeptName;

    /**
     * 设备来源（可选，默认：手机扫码录入）
     */
    private String deviceSource;

    /**
     * 项目包编码（可选）
     */
    private String projectPackageCode;

    /**
     * 备注（可选）
     */
    private String remark;

    /**
     * 故障件设备明细（仅需skuId）
     */
    @NotEmpty(message = "请至少选择一条故障件设备明细")
    private List<RepairNoticeDetailBo> faultyDeviceDetailList;
}
