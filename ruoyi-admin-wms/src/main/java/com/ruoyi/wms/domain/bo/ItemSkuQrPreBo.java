package com.ruoyi.wms.domain.bo;

import com.ruoyi.common.mybatis.core.domain.BaseEntity;
import com.ruoyi.wms.domain.entity.ItemSkuQrPre;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = ItemSkuQrPre.class, reverseConvertGenerate = false)
public class ItemSkuQrPreBo extends BaseEntity {

    private Long id;

    private String batchNo;

    private String preCode;

    private Long itemId;

    private String itemCode;

    private String itemName;

    private Integer status;

    private Date expireTime;

    private String remark;
}
