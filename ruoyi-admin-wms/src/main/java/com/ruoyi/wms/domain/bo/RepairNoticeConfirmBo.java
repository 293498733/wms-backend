package com.ruoyi.wms.domain.bo;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 返修通知单核对通过请求
 */
@Data
public class RepairNoticeConfirmBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotNull(message = "仓库不能为空")
    private Long warehouseId;

    @NotEmpty(message = "核对明细不能为空")
    private List<ConfirmDetail> details;

    @Data
    public static class ConfirmDetail {
        @NotNull(message = "SKU不能为空")
        private Long skuId;

        @NotNull(message = "数量不能为空")
        private BigDecimal quantity;
    }
}
