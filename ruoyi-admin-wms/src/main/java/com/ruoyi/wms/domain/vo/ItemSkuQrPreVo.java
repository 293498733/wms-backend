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

    /**
     * 品牌名称（非持久化字段，由 Service 层手动填充）
     */
    private String brandName;

    /**
     * 物品分类名称（非持久化字段，由 Service 层手动填充）
     */
    private String categoryName;

    private Integer status;

    private Date expireTime;

    private Long usedSkuId;

    private Date usedTime;

    private String remark;

    private LocalDateTime createTime;

    /*
     * ## Key Decisions
     * - 新增 brandName 字段（非持久化），存放品牌名称，由 Service 层手动填充
     * - 使用 Lombok @Data，brandName 自动生成 getter/setter，无需手写
     * - @AutoMapper(target = ItemSkuQrPre.class) 会自动忽略 VO 中有而实体中没有的字段，
     *   因此 brandName 不会触发编译错误，MapStruct 映射时 brandName 保持 null
     * - 不修改数据库表 wms_item_sku_qr_pre，不做冗余存储
     * - serialVersionUID 保持不变，未新增序列化变更
     * - 保留所有已有字段不变
     */
}
