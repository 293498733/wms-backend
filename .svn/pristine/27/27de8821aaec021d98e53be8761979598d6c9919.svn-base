package com.ruoyi.system.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 行政区划对象 sys_region
 */
@Data
@TableName("sys_region")
public class SysRegion implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 行政区划代码
     */
    private String code;

    /**
     * 行政区划名称
     */
    private String name;

    /**
     * 完整名称
     */
    private String fullName;

    /**
     * 层级(1-省/直辖市 2-市/直辖市辖区 3-区县)
     */
    private Integer level;

    /**
     * 父级行政区划代码
     */
    private String parentCode;

    /**
     * 区域类型(1-省 2-直辖市 3-地级市 4-区县)
     */
    private Integer regionType;

    /**
     * 状态(1-有效 0-无效)
     */
    private Integer status;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}
