package com.ruoyi.wms.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.mybatis.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wms_item_sku_qr_pre")
public class ItemSkuQrPre extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    /**
     * Generate batch number.
     */
    private String batchNo;

    /**
     * Pre-generated unique code. It becomes wms_item_sku.sku_code after scan-in.
     */
    private String preCode;

    private Long itemId;

    private String itemCode;

    private String itemName;

    /**
     * 0 unused, 1 used, 2 cancelled, 3 expired.
     */
    private Integer status;

    private Date expireTime;

    private Long usedSkuId;

    private Date usedTime;

    private String remark;
}
