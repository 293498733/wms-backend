package com.ruoyi.wms.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 可返回SKU视图对象
 * 用于接口9：获取返修通知单可返回 SKU 列表
 *
 * @author zcc
 * @date 2026-05-11
 */
@Data
public class ReturnableSkuVo {

    /**
     * SKU ID
     */
    private Long skuId;

    /**
     * 规格名称
     */
    private String skuName;

    /**
     * 条码
     */
    private String barcode;

    /**
     * 物品ID
     */
    private Long itemId;

    /**
     * 物品名称
     */
    private String itemName;

    /**
     * 已入库数量（通过返修入库单入库的该SKU数量合计）
     */
    private BigDecimal totalReceived;

    /**
     * 已返回数量（该返修通知单下所有已出库的返回通知单中该SKU数量合计）
     */
    private BigDecimal totalReturned;

    /**
     * 可返回数 = totalReceived - totalReturned
     */
    private BigDecimal returnable;
}
