package com.ruoyi.wms.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.wms.domain.entity.Item;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = Item.class)
public class ItemVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty(value = "")
    private Long id;

    @ExcelProperty(value = "编号")
    private String itemCode;

    @ExcelProperty(value = "名称")
    private String itemName;

    @ExcelProperty(value = "分类")
    private String itemCategory;

    @ExcelProperty(value = "单位类别")
    private String unit;

    @ExcelProperty(value = "品牌")
    private Long itemBrand;

    @ExcelProperty(value = "备注")
    private String remark;

    /**
     * 分类信息
     */
    private ItemCategoryVo itemCategoryInfo;

    /**
     * 商品数量
     */
    private Long goodsCount;
}
