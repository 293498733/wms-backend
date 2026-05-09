package com.ruoyi.wms.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 返修通知单核对明细视图
 */
@Data
public class RepairNoticeCheckDetailVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String noticeNo;
    private String noticeStatus;
    private List<CheckDetailItem> details;

    @Data
    public static class CheckDetailItem {
        private Long skuId;
        private String skuName;
        private String itemName;
        private String barcode;
        private Long expectedQuantity;
        private Long actualQuantity;
        private Boolean matched;
    }
}
