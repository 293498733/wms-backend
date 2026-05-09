package com.ruoyi.wms.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.mybatis.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 返修通知单对象 repair_notice
 *
 * @author zcc
 * @date 2026-04-02
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("repair_notice")
public class RepairNotice extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id")
    private Long id;
    /**
     * 返修通知单号
     */
    private String noticeNo;
    /**
     * 送修人ID(sys_user.user_id)
     */
    private Long applicantId;
    /**
     * 送修人姓名
     */
    private String applicantName;
    /**
     * 发起机构ID
     */
    private Long applicantDeptId;
    /**
     * 发起机构名称
     */
    private String applicantDeptName;
    /**
     * 处理人/对接人ID(sys_user.user_id)
     */
    private Long handlerId;
    /**
     * 处理人/对接人姓名
     */
    private String handlerName;
    /**
     * 处理机构ID
     */
    private Long handlerDeptId;
    /**
     * 处理机构名称
     */
    private String handlerDeptName;
    /**
     * 省编码
     */
    private String provinceCode;
    /**
     * 省名称
     */
    private String provinceName;
    /**
     * 市编码
     */
    private String cityCode;
    /**
     * 市名称
     */
    private String cityName;
    /**
     * 区县编码
     */
    private String districtCode;
    /**
     * 区县名称
     */
    private String districtName;
    /**
     * 设备来源
     */
    private String deviceSource;
    /**
     * 项目包编码
     */
    private String projectPackageCode;
    /**
     * 物流单位
     */
    private String logisticsCompany;
    /**
     * 物流单号
     */
    private String logisticsNo;
    /**
     * 运费
     */
    private BigDecimal freight;
    /**
     * 回寄地址
     */
    private String returnAddress;
    /**
     * 回寄联系人ID
     */
    private Long returnContactId;
    /**
     * 回寄联系人姓名
     */
    private String returnContactName;
    /**
     * 回寄联系人电话
     */
    private String returnContactPhone;
    /**
     * 寄修地址
     */
    private String repairAddress;
    /**
     * 寄修联系人ID
     */
    private Long repairContactId;
    /**
     * 寄修联系人姓名
     */
    private String repairContactName;
    /**
     * 寄修联系人电话
     */
    private String repairContactPhone;
    /**
     * 故障件类型
     */
    private String faultyDeviceType;
    /**
     * 故障件名称
     */
    private String faultyDeviceName;
    /**
     * 故障件品牌
     */
    private String faultyDeviceBrand;
    /**
     * 故障件型号
     */
    private String faultyDeviceModel;
    /**
     * 送修数量
     */
    private Long repairQuantity;
    /**
     * 送修日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date sendRepairDate;
    /**
     * 寄出日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date shippedDate;
    /**
     * 交接状态（0待交接 1已交接 2处理中 3已完成 9已关闭）
     */
    private String handoverStatus;
    /**
     * 单据状态（0草稿 1待提交 2已提交 3处理中 4已回寄 5已完成 9已作废）
     */
    private String status;
    /**
     * 交接备注
     */
    private String handoverRemark;
    /**
     * 备注
     */
    private String remark;
    /**
     * 退回原因
     */
    private String rejectReason;

}
