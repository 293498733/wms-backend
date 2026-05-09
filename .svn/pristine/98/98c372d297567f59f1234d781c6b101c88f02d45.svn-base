package com.ruoyi.wms.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.ruoyi.wms.domain.entity.ItemSkuQrPre;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = ItemSkuQrPre.class)
public class ItemSkuQrPreVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private String batchNo;

    private String preCode;

    private Long itemId;

    private String itemCode;

    private String itemName;

    private Integer status;

    private Date expireTime;

    private Long usedSkuId;

    private Date usedTime;

    private String remark;

    private LocalDateTime createTime;
}
