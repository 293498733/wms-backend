package com.ruoyi.wms.domain.bo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import com.ruoyi.common.mybatis.core.domain.BaseEntity;
import com.ruoyi.wms.domain.entity.RepairNotice;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 返修通知单业务对象 repair_notice
 *
 * @author zcc
 * @date 2026-04-02
 */

@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = RepairNotice.class, reverseConvertGenerate = false)
public class RepairNoticeBo extends BaseEntity {

    /**
     * 主键ID
     */
    @NotNull(message = "主键ID不能为空", groups = {EditGroup.class})
    private Long id;

    /**
     * 返修通知单号
     */
    private String noticeNo;

    /**
     * 送修人ID(sys_user.user_id)
     */
    @NotNull(message = "送修人ID(sys_user.user_id)不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long applicantId;

    /**
     * 送修人姓名
     */
    @NotBlank(message = "送修人姓名不能为空", groups = {AddGroup.class, EditGroup.class})
    private String applicantName;

    /**
     * 发起机构ID
     */
    @NotNull(message = "发起机构ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long applicantDeptId;

    /**
     * 发起机构名称
     */
    @NotBlank(message = "发起机构名称不能为空", groups = {AddGroup.class, EditGroup.class})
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
    @NotNull(message = "处理机构ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long handlerDeptId;

    /**
     * 处理机构名称
     */
    @NotBlank(message = "处理机构名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String handlerDeptName;

    /**
     * 省编码
     */
    @NotBlank(message = "省编码不能为空", groups = {AddGroup.class, EditGroup.class})
    private String provinceCode;

    /**
     * 省名称
     */
    @NotBlank(message = "省名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String provinceName;

    /**
     * 市编码
     */
    @NotBlank(message = "市编码不能为空", groups = {AddGroup.class, EditGroup.class})
    private String cityCode;

    /**
     * 市名称
     */
    @NotBlank(message = "市名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String cityName;

    /**
     * 区县编码
     */
    @NotBlank(message = "区县编码不能为空", groups = {AddGroup.class, EditGroup.class})
    private String districtCode;

    /**
     * 区县名称
     */
    @NotBlank(message = "区县名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String districtName;

    /**
     * 设备来源
     */
    @NotBlank(message = "设备来源不能为空", groups = {AddGroup.class, EditGroup.class})
    private String deviceSource;

    /**
     * 项目包编码
     */
    @NotBlank(message = "项目包编码不能为空", groups = {AddGroup.class, EditGroup.class})
    private String projectPackageCode;

    /**
     * 物流单位
     */
    @NotBlank(message = "物流单位不能为空", groups = {AddGroup.class, EditGroup.class})
    private String logisticsCompany;

    /**
     * 物流单号
     */
    @NotBlank(message = "物流单号不能为空", groups = {AddGroup.class, EditGroup.class})
    private String logisticsNo;

    /**
     * 运费
     */
    private BigDecimal freight;

    /**
     * 回寄地址
     */
    @NotBlank(message = "回寄地址不能为空", groups = {AddGroup.class, EditGroup.class})
    private String returnAddress;

    /**
     * 回寄联系人ID
     */
    private Long returnContactId;

    /**
     * 回寄联系人姓名
     */
    @NotBlank(message = "回寄联系人不能为空", groups = {AddGroup.class, EditGroup.class})
    private String returnContactName;

    /**
     * 回寄联系人电话
     */
    @NotBlank(message = "回寄联系人电话不能为空", groups = {AddGroup.class, EditGroup.class})
    @Size(max = 30, message = "回寄联系人电话长度不能超过{max}个字符", groups = {AddGroup.class, EditGroup.class})
    private String returnContactPhone;

    /**
     * 寄修地址
     */
    @NotBlank(message = "寄修地址不能为空", groups = {AddGroup.class, EditGroup.class})
    private String repairAddress;

    /**
     * 寄修联系人ID
     */
    private Long repairContactId;

    /**
     * 寄修联系人姓名
     */
    @NotBlank(message = "寄修联系人不能为空", groups = {AddGroup.class, EditGroup.class})
    private String repairContactName;

    /**
     * 寄修联系人电话
     */
    @NotBlank(message = "寄修联系人电话不能为空", groups = {AddGroup.class, EditGroup.class})
    @Size(max = 30, message = "寄修联系人电话长度不能超过{max}个字符", groups = {AddGroup.class, EditGroup.class})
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
    @NotNull(message = "送修日期不能为空", groups = {AddGroup.class, EditGroup.class})
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date sendRepairDate;

    /**
     * 故障件设备明细列表
     */
    private List<RepairNoticeDetailBo> faultyDeviceDetailList;

    /**
     * 寄出日期
     */
    @NotNull(message = "寄出日期不能为空", groups = {AddGroup.class, EditGroup.class})
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date shippedDate;

    /**
     * 交接状态（0待交接 1已交接 2处理中 3已完成 9已关闭）
     */
    @NotBlank(message = "交接状态（0待交接 1已交接 2处理中 3已完成 9已关闭）不能为空", groups = {AddGroup.class, EditGroup.class})
    private String handoverStatus;

    /**
     * 单据状态（0草稿 1待提交 2已提交 3处理中 4已回寄 5已完成 9已作废）
     */
    @NotBlank(message = "单据状态（0草稿 1待提交 2已提交 3处理中 4已回寄 5已完成 9已作废）不能为空", groups = {AddGroup.class, EditGroup.class})
    private String status;

    /**
     * 交接备注
     */
    private String handoverRemark;

    /**
     * 备注
     */
    private String remark;


}
