package com.ruoyi.wms.domain.bo;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 返修通知单核对退回请求
 */
@Data
public class RepairNoticeRejectBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "退回原因不能为空")
    private String rejectReason;
}
