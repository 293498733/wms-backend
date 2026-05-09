package com.ruoyi.wms.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * ??????????????? repair_notice_detail
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("repair_notice_detail")
public class RepairNoticeDetail {

    @TableId(value = "id")
    private Long id;

    /**
     * ????????ID
     */
    private Long noticeId;

    /**
     * ???SKU ID
     */
    private Long skuId;

}
