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
    private List<GroupedDetailItem> groupedDetails;
    private Integer totalItems;
    private Integer pageSize = 20;
    private Integer pageNum = 1;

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

    @Data
    public static class GroupedDetailItem implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        private Long skuId;
        private String skuName;
        private String itemName;
        private String barcode;
        private Long groupExpectedQuantity;
        private Long groupActualQuantity;
        private Boolean matched;
        private Integer totalBarcodes;
        private List<BarcodeItem> barcodeItems;
    }

    @Data
    public static class BarcodeItem implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        private String barcode;
        private String skuName;
        private Long expectedQuantity;
        private Long actualQuantity;
        private Boolean matched;
    }

    // ================================================================================
    // ## Key Decisions
    //
    // - GroupedDetailItem 和 BarcodeItem 作为 RepairNoticeCheckDetailVo 的内部类，
    //   与 CheckDetailItem 同级，保持 VO 类的内聚性。
    // - 两个新内部类均实现了 Serializable 并使用了 @Serial 注解，
    //   与外部类保持一致（虽然 CheckDetailItem 未实现 Serializable，保持其不变）。
    // - groupedDetails/totalItems/pageSize/pageNum 为新增字段，
    //   不修改原 details 字段，保证向后兼容。
    // - pageSize 默认 20，pageNum 默认 1，使用字段初始化方式赋予默认值。
    // - 新增字段未使用 @JsonProperty 或 @JsonInclude 注解，
    //   Lombok @Data 生成的 getter 由 Jackson 自动序列化。
    // - BarcodeItem 中的 skuName 字段含义与 CheckDetailItem.skuName 相同，
    //   但属于条码级别的冗余信息，用于前端直接展示。
    // ================================================================================
}
