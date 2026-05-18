package com.ruoyi.wms.service;

import com.ruoyi.wms.domain.vo.RepairNoticeCheckDetailVo.BarcodeItem;
import com.ruoyi.wms.domain.vo.RepairNoticeCheckDetailVo.CheckDetailItem;
import com.ruoyi.wms.domain.vo.RepairNoticeCheckDetailVo.GroupedDetailItem;
import com.ruoyi.wms.domain.vo.RepairNoticeDetailVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.MapstructUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.mybatis.core.page.PageQuery;
import com.ruoyi.common.mybatis.core.page.TableDataInfo;
import com.ruoyi.common.redis.utils.RedisUtils;
import com.ruoyi.common.redis.utils.RepairNoticeNoUtils;
import com.ruoyi.common.satoken.utils.LoginHelper;
import com.ruoyi.wms.domain.bo.RepairNoticeBo;
import com.ruoyi.wms.domain.bo.RepairNoticeConfirmBo;
import com.ruoyi.wms.domain.bo.RepairNoticeDetailBo;
import com.ruoyi.wms.domain.bo.RepairNoticeMobileSubmitBo;
import com.ruoyi.wms.domain.bo.RepairNoticeRejectBo;
import com.ruoyi.wms.domain.bo.ReceiptOrderBo;
import com.ruoyi.wms.domain.bo.ReceiptOrderDetailBo;
import com.ruoyi.wms.domain.entity.RepairNotice;
import com.ruoyi.wms.domain.vo.ItemSkuMapVo;
import com.ruoyi.wms.domain.vo.RepairNoticeCheckDetailVo;
import com.ruoyi.wms.domain.vo.RepairNoticeDetailVo;
import com.ruoyi.wms.domain.vo.RepairNoticeVo;
import com.ruoyi.wms.mapper.RepairNoticeMapper;
import com.ruoyi.wms.mapper.ReceiptOrderMapper;
import com.ruoyi.wms.mapper.ReceiptOrderDetailMapper;
import com.ruoyi.wms.mapper.ReturnNoticeMapper;
import com.ruoyi.wms.mapper.ReturnNoticeDetailMapper;
import com.ruoyi.wms.domain.vo.ReturnableSkuVo;
import com.ruoyi.wms.domain.entity.ReceiptOrder;
import com.ruoyi.wms.domain.entity.ReceiptOrderDetail;
import com.ruoyi.wms.domain.entity.ReturnNotice;
import com.ruoyi.wms.domain.entity.ReturnNoticeDetail;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import cn.hutool.core.collection.CollUtil;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class RepairNoticeService {

    private final RepairNoticeMapper repairNoticeMapper;
    private final RepairNoticeDetailService repairNoticeDetailService;
    private final ItemSkuService itemSkuService;
    private final ReceiptOrderService receiptOrderService;
    private final ReceiptOrderMapper receiptOrderMapper;
    private final ReceiptOrderDetailMapper receiptOrderDetailMapper;
    private final ReturnNoticeMapper returnNoticeMapper;
    private final ReturnNoticeDetailMapper returnNoticeDetailMapper;

    public RepairNoticeVo queryById(Long id) {
        RepairNoticeVo vo = repairNoticeMapper.selectVoById(id);
        if (vo == null) {
            return null;
        }
        vo.setFaultyDeviceDetailList(repairNoticeDetailService.queryByNoticeId(id));
        return vo;
    }

    public TableDataInfo<RepairNoticeVo> queryPageList(RepairNoticeBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<RepairNotice> lqw = buildQueryWrapper(bo);
        Page<RepairNoticeVo> result = repairNoticeMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 入库单选择返修通知单专用分页查询：
     * 仅返回【已提交】且【处理机构为当前登录人机构】的数据
     */
    public TableDataInfo<RepairNoticeVo> queryReceiptSelectPage(String noticeNo, PageQuery pageQuery) {
        Long currentDeptId = LoginHelper.getDeptId();
        LambdaQueryWrapper<RepairNotice> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(noticeNo), RepairNotice::getNoticeNo, noticeNo);
        lqw.eq(RepairNotice::getStatus, "2");
        lqw.eq(RepairNotice::getHandlerDeptId, currentDeptId);
        lqw.orderByDesc(RepairNotice::getId);
        Page<RepairNoticeVo> result = repairNoticeMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    public List<RepairNoticeVo> queryList(RepairNoticeBo bo) {
        LambdaQueryWrapper<RepairNotice> lqw = buildQueryWrapper(bo);
        return repairNoticeMapper.selectVoList(lqw);
    }

    /**
     * 按返修通知单号查询已提交单据下的SKU集合（用于返修入库校验）
     */
    public Set<Long> querySubmittedSkuIdSetByNoticeNo(String noticeNo) {
        if (StringUtils.isBlank(noticeNo)) {
            throw new ServiceException("返修入库业务单号不能为空");
        }
        LambdaQueryWrapper<RepairNotice> lqw = Wrappers.lambdaQuery();
        lqw.eq(RepairNotice::getNoticeNo, noticeNo);
        RepairNotice notice = repairNoticeMapper.selectOne(lqw);
        if (notice == null) {
            throw new ServiceException("返修通知单不存在");
        }
        if (!"2".equals(notice.getStatus())) {
            throw new ServiceException("仅已提交状态的返修通知单可用于返修入库");
        }
        if (!LoginHelper.isAdmin() && !Objects.equals(notice.getHandlerDeptId(), LoginHelper.getDeptId())) {
            throw new ServiceException("该返修通知单不属于当前机构，无法用于返修入库");
        }
        Set<Long> skuIds = repairNoticeDetailService.querySkuIdSetByNoticeId(notice.getId());
        if (skuIds.isEmpty()) {
            return Collections.emptySet();
        }
        return skuIds;
    }

    private LambdaQueryWrapper<RepairNotice> buildQueryWrapper(RepairNoticeBo bo) {
        LambdaQueryWrapper<RepairNotice> lqw = Wrappers.lambdaQuery();

        lqw.eq(StringUtils.isNotBlank(bo.getNoticeNo()), RepairNotice::getNoticeNo, bo.getNoticeNo());
        lqw.eq(bo.getApplicantId() != null, RepairNotice::getApplicantId, bo.getApplicantId());
        lqw.like(StringUtils.isNotBlank(bo.getApplicantName()), RepairNotice::getApplicantName, bo.getApplicantName());
        lqw.eq(bo.getApplicantDeptId() != null, RepairNotice::getApplicantDeptId, bo.getApplicantDeptId());
        lqw.like(StringUtils.isNotBlank(bo.getApplicantDeptName()), RepairNotice::getApplicantDeptName, bo.getApplicantDeptName());
        lqw.eq(bo.getHandlerId() != null, RepairNotice::getHandlerId, bo.getHandlerId());
        lqw.like(StringUtils.isNotBlank(bo.getHandlerName()), RepairNotice::getHandlerName, bo.getHandlerName());
        lqw.eq(bo.getHandlerDeptId() != null, RepairNotice::getHandlerDeptId, bo.getHandlerDeptId());
        lqw.like(StringUtils.isNotBlank(bo.getHandlerDeptName()), RepairNotice::getHandlerDeptName, bo.getHandlerDeptName());
        lqw.eq(StringUtils.isNotBlank(bo.getProvinceCode()), RepairNotice::getProvinceCode, bo.getProvinceCode());
        lqw.like(StringUtils.isNotBlank(bo.getProvinceName()), RepairNotice::getProvinceName, bo.getProvinceName());
        lqw.eq(StringUtils.isNotBlank(bo.getCityCode()), RepairNotice::getCityCode, bo.getCityCode());
        lqw.like(StringUtils.isNotBlank(bo.getCityName()), RepairNotice::getCityName, bo.getCityName());
        lqw.eq(StringUtils.isNotBlank(bo.getDistrictCode()), RepairNotice::getDistrictCode, bo.getDistrictCode());
        lqw.like(StringUtils.isNotBlank(bo.getDistrictName()), RepairNotice::getDistrictName, bo.getDistrictName());
        lqw.eq(StringUtils.isNotBlank(bo.getDeviceSource()), RepairNotice::getDeviceSource, bo.getDeviceSource());
        lqw.eq(StringUtils.isNotBlank(bo.getProjectPackageCode()), RepairNotice::getProjectPackageCode, bo.getProjectPackageCode());
        lqw.eq(StringUtils.isNotBlank(bo.getLogisticsCompany()), RepairNotice::getLogisticsCompany, bo.getLogisticsCompany());
        lqw.eq(StringUtils.isNotBlank(bo.getLogisticsNo()), RepairNotice::getLogisticsNo, bo.getLogisticsNo());
        lqw.eq(bo.getFreight() != null, RepairNotice::getFreight, bo.getFreight());
        lqw.eq(StringUtils.isNotBlank(bo.getReturnAddress()), RepairNotice::getReturnAddress, bo.getReturnAddress());
        lqw.eq(bo.getReturnContactId() != null, RepairNotice::getReturnContactId, bo.getReturnContactId());
        lqw.like(StringUtils.isNotBlank(bo.getReturnContactName()), RepairNotice::getReturnContactName, bo.getReturnContactName());
        lqw.eq(StringUtils.isNotBlank(bo.getRepairAddress()), RepairNotice::getRepairAddress, bo.getRepairAddress());
        lqw.eq(bo.getRepairContactId() != null, RepairNotice::getRepairContactId, bo.getRepairContactId());
        lqw.like(StringUtils.isNotBlank(bo.getRepairContactName()), RepairNotice::getRepairContactName, bo.getRepairContactName());
        lqw.eq(StringUtils.isNotBlank(bo.getFaultyDeviceType()), RepairNotice::getFaultyDeviceType, bo.getFaultyDeviceType());
        lqw.eq(StringUtils.isNotBlank(bo.getFaultyDeviceBrand()), RepairNotice::getFaultyDeviceBrand, bo.getFaultyDeviceBrand());
        lqw.eq(StringUtils.isNotBlank(bo.getFaultyDeviceModel()), RepairNotice::getFaultyDeviceModel, bo.getFaultyDeviceModel());
        lqw.eq(bo.getRepairQuantity() != null, RepairNotice::getRepairQuantity, bo.getRepairQuantity());
        lqw.eq(bo.getSendRepairDate() != null, RepairNotice::getSendRepairDate, bo.getSendRepairDate());
        lqw.eq(bo.getShippedDate() != null, RepairNotice::getShippedDate, bo.getShippedDate());
        lqw.eq(StringUtils.isNotBlank(bo.getHandoverStatus()), RepairNotice::getHandoverStatus, bo.getHandoverStatus());
        lqw.eq(StringUtils.isNotBlank(bo.getStatus()), RepairNotice::getStatus, bo.getStatus());
        lqw.eq(StringUtils.isNotBlank(bo.getHandoverRemark()), RepairNotice::getHandoverRemark, bo.getHandoverRemark());

        // 数据权限：
        // 1. 草稿/待提交：仅发起人自己可见
        // 2. 已提交及后续：
        //    - 发起人自己可见
        //    - 处理机构所属部门可见
        Long currentUserId = LoginHelper.getUserId();
        Long currentDeptId = LoginHelper.getDeptId();

        // 如有管理员放开权限，可自行放开
        boolean isAdmin = LoginHelper.isAdmin();
        if (!isAdmin) {
            lqw.and(wrapper -> wrapper
                .or(w1 -> w1
                    .in(RepairNotice::getStatus, "0", "1")
                    .eq(RepairNotice::getApplicantId, currentUserId)
                )
                .or(w2 -> w2
                    .in(RepairNotice::getStatus, "2", "3", "4", "5", "9")
                    .eq(RepairNotice::getApplicantId, currentUserId)
                )
                .or(w3 -> w3
                    .in(RepairNotice::getStatus, "2", "3", "4", "5", "9")
                    .eq(RepairNotice::getHandlerDeptId, currentDeptId)
                )
            );
        }

        lqw.orderByDesc(RepairNotice::getId);
        return lqw;
    }

    private void fillApplicantInfo(RepairNotice entity) {
//        entity.setApplicantId(LoginHelper.getUserId());
//        entity.setApplicantName(LoginHelper.getUsername());
//        entity.setApplicantDeptId(LoginHelper.getDeptId());
//        entity.setApplicantDeptName(LoginHelper.getDeptName());
    }

    @Transactional(rollbackFor = Exception.class)
    public void insertByBo(RepairNoticeBo bo) {
        RepairNotice add = MapstructUtils.convert(bo, RepairNotice.class);

        // 新增时后端自动回填发起人信息，前端传值不可信
        fillApplicantInfo(add);

        add.setNoticeNo(buildNoticeNoWithRetry());
        normalizeDraftStatus(add);
        add.setRepairQuantity(countDistinctSku(bo.getFaultyDeviceDetailList()));

        try {
            repairNoticeMapper.insert(add);
            repairNoticeDetailService.replaceByNoticeId(add.getId(), bo.getFaultyDeviceDetailList());
        } catch (DuplicateKeyException e) {
            throw new ServiceException("返修通知单号重复，请稍后重试");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveDraft(RepairNoticeBo bo) {
        if (bo.getId() == null) {
            RepairNotice add = MapstructUtils.convert(bo, RepairNotice.class);

            // 草稿新增时自动回填发起人
            fillApplicantInfo(add);

            add.setNoticeNo(buildNoticeNoWithRetry());
            normalizeDraftStatus(add);
            add.setRepairQuantity(countDistinctSku(bo.getFaultyDeviceDetailList()));
            repairNoticeMapper.insert(add);
            repairNoticeDetailService.replaceByNoticeId(add.getId(), bo.getFaultyDeviceDetailList());
            return;
        }

        RepairNotice old = getByIdRequired(bo.getId());
        checkEditable(old);

        // 草稿只能由发起人自己修改
        if (!old.getApplicantId().equals(LoginHelper.getUserId())) {
            throw new ServiceException("无权修改他人发起的草稿");
        }

        RepairNotice update = MapstructUtils.convert(bo, RepairNotice.class);

        // 更新草稿时也强制保持发起人信息为原发起人
        update.setApplicantId(old.getApplicantId());
        update.setApplicantName(old.getApplicantName());
        update.setApplicantDeptId(old.getApplicantDeptId());
        update.setApplicantDeptName(old.getApplicantDeptName());

        update.setStatus("0");
        update.setHandoverStatus("0");
        update.setRepairQuantity(countDistinctSku(bo.getFaultyDeviceDetailList()));
        repairNoticeMapper.updateById(update);
        repairNoticeDetailService.replaceByNoticeId(bo.getId(), bo.getFaultyDeviceDetailList());
    }

    @Transactional(rollbackFor = Exception.class)
    public void submitNotice(RepairNoticeBo bo) {
        validateSubmitRequired(bo);

        if (bo.getId() == null) {
            RepairNotice add = MapstructUtils.convert(bo, RepairNotice.class);

            // 新增并提交时自动回填发起人
            fillApplicantInfo(add);

            add.setNoticeNo(buildNoticeNoWithRetry());
            add.setStatus("2");
            add.setHandoverStatus("1");
            add.setRepairQuantity(countDistinctSku(bo.getFaultyDeviceDetailList()));
            repairNoticeMapper.insert(add);
            repairNoticeDetailService.replaceByNoticeId(add.getId(), bo.getFaultyDeviceDetailList());
            return;
        }

        RepairNotice old = getByIdRequired(bo.getId());
        checkCanSubmit(old);

        // 只有发起人自己才能提交
        if (!old.getApplicantId().equals(LoginHelper.getUserId())) {
            throw new ServiceException("只有发起人本人才能提交该单据");
        }

        RepairNotice update = MapstructUtils.convert(bo, RepairNotice.class);

        // 提交时发起人信息保持不变，不允许前端篡改
        update.setApplicantId(old.getApplicantId());
        update.setApplicantName(old.getApplicantName());
        update.setApplicantDeptId(old.getApplicantDeptId());
        update.setApplicantDeptName(old.getApplicantDeptName());

        update.setStatus("2");
        update.setHandoverStatus("1");
        update.setRepairQuantity(countDistinctSku(bo.getFaultyDeviceDetailList()));
        repairNoticeMapper.updateById(update);
        repairNoticeDetailService.replaceByNoticeId(bo.getId(), bo.getFaultyDeviceDetailList());
    }

    /**
     * 移动端轻量提交：
     * 仅要求处理机构与明细，后端补齐状态与发起信息。
     */
    @Transactional(rollbackFor = Exception.class)
    public RepairNoticeVo mobileSubmit(RepairNoticeMobileSubmitBo bo) {
        if (bo.getFaultyDeviceDetailList() == null || bo.getFaultyDeviceDetailList().isEmpty()) {
            throw new ServiceException("请至少选择一条故障件设备明细");
        }
        for (RepairNoticeDetailBo detail : bo.getFaultyDeviceDetailList()) {
            if (detail == null || detail.getSkuId() == null) {
                throw new ServiceException("故障件明细需包含有效SKU");
            }
        }

        RepairNotice add = new RepairNotice();
        fillApplicantInfo(add);
        add.setNoticeNo(buildNoticeNoWithRetry());
        add.setHandlerDeptId(bo.getHandlerDeptId());
        add.setHandlerDeptName(bo.getHandlerDeptName());
        add.setDeviceSource(StringUtils.isNotBlank(bo.getDeviceSource()) ? bo.getDeviceSource() : "手机扫码录入");
        add.setProjectPackageCode(StringUtils.isNotBlank(bo.getProjectPackageCode()) ? bo.getProjectPackageCode() : add.getNoticeNo());
        add.setRemark(bo.getRemark());
        add.setStatus("2");
        add.setHandoverStatus("1");
        add.setSendRepairDate(new Date());
        add.setShippedDate(new Date());
        add.setRepairQuantity(countDistinctSku(bo.getFaultyDeviceDetailList()));

        try {
            repairNoticeMapper.insert(add);
            repairNoticeDetailService.replaceByNoticeId(add.getId(), bo.getFaultyDeviceDetailList());
        } catch (DuplicateKeyException e) {
            throw new ServiceException("返修通知单号重复，请稍后重试");
        }
        return this.queryById(add.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public RepairNoticeCheckDetailVo startProcess(Long id) {
        RepairNotice old = getByIdRequired(id);
        if (!"2".equals(old.getStatus())) {
            throw new ServiceException("只有已提交状态的单据才能开始处理");
        }

        if (!Objects.equals(old.getHandlerDeptId(), LoginHelper.getDeptId())) {
            throw new ServiceException("只有处理机构所属部门才能开始处理该单据");
        }

        // 返回核对明细（状态在核对通过后变更）
        return buildCheckDetail(id, old.getNoticeNo(), old.getStatus());
    }

    /**
     * 构建核对明细
     */
    private RepairNoticeCheckDetailVo buildCheckDetail(Long noticeId, String noticeNo, String status) {
        List<RepairNoticeDetailVo> details = repairNoticeDetailService.queryByNoticeId(noticeId);
        RepairNoticeCheckDetailVo vo = new RepairNoticeCheckDetailVo();
        vo.setNoticeNo(noticeNo);
        vo.setNoticeStatus(status);

        if (details.isEmpty()) {
            vo.setDetails(Collections.emptyList());
            return vo;
        }

        // 收集所有 SKU ID 批量查询
        Set<Long> skuIds = details.stream()
            .map(RepairNoticeDetailVo::getSkuId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        Map<Long, ItemSkuMapVo> skuMap = itemSkuService.queryItemSkuMapVosByIds(skuIds);

        List<CheckDetailItem> items = new ArrayList<>();
        for (RepairNoticeDetailVo detail : details) {
            CheckDetailItem item = new CheckDetailItem();
            item.setSkuId(detail.getSkuId());
            item.setExpectedQuantity(1L);
            item.setActualQuantity(1L);
            item.setMatched(true);

            ItemSkuMapVo skuMapVo = skuMap.get(detail.getSkuId());
            if (skuMapVo != null) {
                if (skuMapVo.getItemSku() != null) {
                    item.setSkuName(skuMapVo.getItemSku().getSkuName());
                    item.setBarcode(skuMapVo.getItemSku().getBarcode());
                }
                if (skuMapVo.getItem() != null) {
                    item.setItemName(skuMapVo.getItem().getItemName());
                }
            }
            items.add(item);
        }
        vo.setDetails(items);
        return vo;
    }

    /**
     * 核对通过：直接完成入库（不经过草稿）
     */
    @Transactional(rollbackFor = Exception.class)
    public Long confirmCheck(Long noticeId, RepairNoticeConfirmBo bo) {
        RepairNotice notice = getByIdRequired(noticeId);
        if (!"2".equals(notice.getStatus())) {
            throw new ServiceException("只有已提交状态的单据才能核对通过");
        }
        if (!Objects.equals(notice.getHandlerDeptId(), LoginHelper.getDeptId())) {
            throw new ServiceException("只有处理机构所属部门才能核对该单据");
        }

        // 变更状态为处理中
        LambdaUpdateWrapper<RepairNotice> statusWrapper = Wrappers.lambdaUpdate();
        statusWrapper.eq(RepairNotice::getId, noticeId);
        statusWrapper.set(RepairNotice::getStatus, "3");
        statusWrapper.set(RepairNotice::getHandoverStatus, "2");
        repairNoticeMapper.update(null, statusWrapper);

        // 校验明细 SKU 必须属于通知单
        Set<Long> noticeSkuIds = repairNoticeDetailService.querySkuIdSetByNoticeId(noticeId);
        for (RepairNoticeConfirmBo.ConfirmDetail detail : bo.getDetails()) {
            if (!noticeSkuIds.contains(detail.getSkuId())) {
                throw new ServiceException("入库物品不属于所选返修通知单");
            }
        }

        // 构建入库单（直接设为已完成状态）
        ReceiptOrderBo receiptOrderBo = new ReceiptOrderBo();
        receiptOrderBo.setOrderNo(generateReceiptOrderNo());
        receiptOrderBo.setOptType(1L);
        receiptOrderBo.setBizOrderNo(notice.getNoticeNo());
        receiptOrderBo.setWarehouseId(bo.getWarehouseId());
        receiptOrderBo.setOrderStatus(1);
        receiptOrderBo.setTotalQuantity(BigDecimal.valueOf(bo.getDetails().size()));

        // 构建入库单明细
        List<ReceiptOrderDetailBo> detailBos = new ArrayList<>();
        for (RepairNoticeConfirmBo.ConfirmDetail detail : bo.getDetails()) {
            ReceiptOrderDetailBo detailBo = new ReceiptOrderDetailBo();
            detailBo.setSkuId(detail.getSkuId());
            detailBo.setQuantity(BigDecimal.ONE);
            detailBo.setWarehouseId(bo.getWarehouseId());
            detailBos.add(detailBo);
        }
        receiptOrderBo.setDetails(detailBos);

        // 直接调用 receive() 完成入库（含增加库存、更新SKU状态、记录历史）
        receiptOrderService.receive(receiptOrderBo);

        return receiptOrderBo.getId();
    }

    /**
     * 核对退回：通知单回退到已提交状态
     */
    @Transactional(rollbackFor = Exception.class)
    public void rejectCheck(Long noticeId, RepairNoticeRejectBo bo) {
        RepairNotice notice = getByIdRequired(noticeId);
        if (!"2".equals(notice.getStatus())) {
            throw new ServiceException("只有已提交状态的单据才能退回");
        }
        if (!Objects.equals(notice.getHandlerDeptId(), LoginHelper.getDeptId())) {
            throw new ServiceException("只有处理机构所属部门才能退回该单据");
        }

        LambdaUpdateWrapper<RepairNotice> wrapper = Wrappers.lambdaUpdate();
        wrapper.eq(RepairNotice::getId, noticeId);
        wrapper.set(RepairNotice::getStatus, "1");
        wrapper.set(RepairNotice::getHandoverStatus, "0");
        wrapper.set(RepairNotice::getRejectReason, bo.getRejectReason());
        repairNoticeMapper.update(null, wrapper);
    }

    /**
     * 生成入库单号
     * 规则：RK + yyyyMMddHHmmss + 4位Redis自增流水号
     */
    private static final DateTimeFormatter RECEIPT_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final DateTimeFormatter RECEIPT_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    private String generateReceiptOrderNo() {
        LocalDateTime now = LocalDateTime.now();
        String timeStr = now.format(RECEIPT_TIME_FORMATTER);
        String dayStr = now.format(RECEIPT_DATE_FORMATTER);

        String redisKey = "receipt_order:no:" + dayStr;
        long seq = RedisUtils.incrAtomicValue(redisKey);
        if (seq == 1) {
            RedisUtils.expire(redisKey, Duration.ofDays(2));
        }
        if (seq > 9999) {
            throw new ServiceException("当天入库单号生成次数过多，请稍后重试");
        }
        return "RK" + timeStr + String.format("%04d", seq);
    }

    public void updateByBo(RepairNoticeBo bo) {
        if (bo.getId() == null) {
            throw new ServiceException("修改失败，主键不能为空");
        }

        RepairNotice old = getByIdRequired(bo.getId());
        checkEditable(old);

        // 只有发起人自己才能编辑草稿/待提交单
        if (!old.getApplicantId().equals(LoginHelper.getUserId())) {
            throw new ServiceException("只有发起人本人才能编辑该单据");
        }

        RepairNotice update = MapstructUtils.convert(bo, RepairNotice.class);

        // 锁定发起人归属信息
        update.setApplicantId(old.getApplicantId());
        update.setApplicantName(old.getApplicantName());
        update.setApplicantDeptId(old.getApplicantDeptId());
        update.setApplicantDeptName(old.getApplicantDeptName());
        update.setRepairQuantity(countDistinctSku(bo.getFaultyDeviceDetailList()));

        repairNoticeMapper.updateById(update);
        repairNoticeDetailService.replaceByNoticeId(bo.getId(), bo.getFaultyDeviceDetailList());
    }

    public void deleteByIds(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }

        List<RepairNotice> list = repairNoticeMapper.selectBatchIds(ids);
        for (RepairNotice item : list) {
            if (!"0".equals(item.getStatus()) && !"1".equals(item.getStatus())) {
                throw new ServiceException("只有草稿/待提交状态的单据才允许删除");
            }
        }
        ids.forEach(repairNoticeDetailService::deleteByNoticeId);
        repairNoticeMapper.deleteBatchIds(ids);
    }

    private RepairNotice getByIdRequired(Long id) {
        RepairNotice entity = repairNoticeMapper.selectById(id);
        if (entity == null) {
            throw new ServiceException("返修通知单不存在");
        }
        return entity;
    }

    private void normalizeDraftStatus(RepairNotice entity) {
        entity.setStatus("0");
        entity.setHandoverStatus("0");
    }

    private void checkEditable(RepairNotice old) {
        String status = old.getStatus();
        if (!"0".equals(status) && !"1".equals(status)) {
            throw new ServiceException("当前单据状态不允许编辑");
        }
    }

    private void checkCanSubmit(RepairNotice old) {
        String status = old.getStatus();
        if (!"0".equals(status) && !"1".equals(status)) {
            throw new ServiceException("只有草稿/待提交状态的单据才能提交");
        }
    }

    private void validateSubmitRequired(RepairNoticeBo bo) {
        if (StringUtils.isBlank(bo.getDeviceSource())) {
            throw new ServiceException("设备来源不能为空");
        }
        if (bo.getApplicantId() == null) {
            throw new ServiceException("送修人ID不能为空");
        }
        if (StringUtils.isBlank(bo.getApplicantName())) {
            throw new ServiceException("送修人姓名不能为空");
        }
        if (bo.getApplicantDeptId() == null || StringUtils.isBlank(bo.getApplicantDeptName())) {
            throw new ServiceException("发起机构不能为空");
        }
        if (bo.getHandlerDeptId() == null || StringUtils.isBlank(bo.getHandlerDeptName())) {
            throw new ServiceException("处理机构不能为空");
        }
        if (StringUtils.isBlank(bo.getProjectPackageCode())) {
            throw new ServiceException("项目包编码不能为空");
        }
        if (StringUtils.isBlank(bo.getLogisticsCompany())) {
            throw new ServiceException("物流单位不能为空");
        }
        if (StringUtils.isBlank(bo.getLogisticsNo())) {
            throw new ServiceException("物流单号不能为空");
        }
        if (StringUtils.isBlank(bo.getRepairContactName())) {
            throw new ServiceException("寄修联系人不能为空");
        }
        if (StringUtils.isBlank(bo.getRepairAddress())) {
            throw new ServiceException("寄修地址不能为空");
        }
        if (StringUtils.isBlank(bo.getReturnContactName())) {
            throw new ServiceException("回寄联系人不能为空");
        }
        if (StringUtils.isBlank(bo.getReturnAddress())) {
            throw new ServiceException("回寄地址不能为空");
        }
        if (StringUtils.isBlank(bo.getProvinceCode()) || StringUtils.isBlank(bo.getCityCode()) || StringUtils.isBlank(bo.getDistrictCode())) {
            throw new ServiceException("省市区县不能为空");
        }
        if (bo.getFaultyDeviceDetailList() == null || bo.getFaultyDeviceDetailList().isEmpty()) {
            throw new ServiceException("请至少选择一条故障件设备明细");
        }
        for (RepairNoticeDetailBo detail : bo.getFaultyDeviceDetailList()) {
            if (detail == null) {
                throw new ServiceException("故障件设备明细不能为空");
            }
            if (detail.getSkuId() == null) {
                throw new ServiceException("故障件明细必须包含skuId");
            }
        }
        if (bo.getShippedDate() == null) {
            throw new ServiceException("寄出日期不能为空");
        }
        if (bo.getSendRepairDate() == null) {
            throw new ServiceException("送修日期不能为空");
        }
    }

    private long countDistinctSku(List<RepairNoticeDetailBo> details) {
        if (details == null || details.isEmpty()) {
            return 0L;
        }
        return details.stream()
            .filter(Objects::nonNull)
            .map(RepairNoticeDetailBo::getSkuId)
            .filter(Objects::nonNull)
            .distinct()
            .count();
    }

    private String buildNoticeNoWithRetry() {
        int retry = 0;
        while (retry < 3) {
            String noticeNo = RepairNoticeNoUtils.generateNoticeNo();
            if (!existsNoticeNo(noticeNo)) {
                return noticeNo;
            }
            retry++;
        }
        throw new ServiceException("生成返修通知单号失败，请稍后重试");
    }

    private boolean existsNoticeNo(String noticeNo) {
        return repairNoticeMapper.exists(
            new LambdaQueryWrapper<RepairNotice>()
                .eq(RepairNotice::getNoticeNo, noticeNo)
        );
    }

    /**
     * 获取返修通知单可返回 SKU 列表
     * 计算逻辑：totalReceived（已入库数量）- totalReturned（已返回数量）= returnable（可返回数）
     *
     * @param repairNoticeId 返修通知单ID
     * @return 可返回SKU列表
     */
    public List<ReturnableSkuVo> getReturnableSkus(Long repairNoticeId) {
        // 1. 查询返修通知单
        RepairNotice notice = getByIdRequired(repairNoticeId);
        String noticeNo = notice.getNoticeNo();
        // 2. 查询该返修通知单的入库单（bizOrderNo = noticeNo, optType = 1 表示返修入库）
        LambdaQueryWrapper<ReceiptOrder> receiptOrderLqw = Wrappers.lambdaQuery();
        receiptOrderLqw.eq(ReceiptOrder::getBizOrderNo, noticeNo);
        receiptOrderLqw.eq(ReceiptOrder::getOptType, 1L);
        List<ReceiptOrder> receiptOrders = receiptOrderMapper.selectList(receiptOrderLqw);
        // 3. 汇总已入库的 SKU 及数量（totalReceived）
        Map<Long, BigDecimal> receivedMap = new HashMap<>();
        if (CollUtil.isNotEmpty(receiptOrders)) {
            List<Long> receiptOrderIds = receiptOrders.stream().map(ReceiptOrder::getId).collect(Collectors.toList());
            LambdaQueryWrapper<ReceiptOrderDetail> detailLqw = Wrappers.lambdaQuery();
            detailLqw.in(ReceiptOrderDetail::getOrderId, receiptOrderIds);
            List<ReceiptOrderDetail> receiptDetails = receiptOrderDetailMapper.selectList(detailLqw);
            for (ReceiptOrderDetail rd : receiptDetails) {
                if (rd.getSkuId() != null && rd.getQuantity() != null) {
                    receivedMap.merge(rd.getSkuId(), rd.getQuantity(), BigDecimal::add);
                }
            }
        }
        // 4. 查询该返修通知单下所有已出库(status=3)的返回通知单，汇总已返回数量
        Map<Long, BigDecimal> returnedMap = new HashMap<>();
        LambdaQueryWrapper<ReturnNotice> returnNoticeLqw = Wrappers.lambdaQuery();
        returnNoticeLqw.eq(ReturnNotice::getRepairNoticeId, repairNoticeId);
        returnNoticeLqw.eq(ReturnNotice::getStatus, 3);
        List<ReturnNotice> returnedNotices = returnNoticeMapper.selectList(returnNoticeLqw);
        if (CollUtil.isNotEmpty(returnedNotices)) {
            List<Long> returnIds = returnedNotices.stream().map(ReturnNotice::getId).collect(Collectors.toList());
            LambdaQueryWrapper<ReturnNoticeDetail> detailLqw = Wrappers.lambdaQuery();
            detailLqw.in(ReturnNoticeDetail::getReturnId, returnIds);
            List<ReturnNoticeDetail> returnDetails = returnNoticeDetailMapper.selectList(detailLqw);
            for (ReturnNoticeDetail rd : returnDetails) {
                if (rd.getSkuId() != null && rd.getQuantity() != null) {
                    returnedMap.merge(rd.getSkuId(), rd.getQuantity(), BigDecimal::add);
                }
            }
        }
        // 5. 获取该通知单下所有 SKU 的详细信息（从通知单明细中获取）
        Set<Long> allSkuIds = repairNoticeDetailService.querySkuIdSetByNoticeId(repairNoticeId);
        Map<Long, ItemSkuMapVo> skuMap = itemSkuService.queryItemSkuMapVosByIds(allSkuIds);
        // 6. 组装返回结果
        Set<Long> resultSkuIds = new HashSet<>();
        resultSkuIds.addAll(allSkuIds);
        resultSkuIds.addAll(receivedMap.keySet());
        List<ReturnableSkuVo> result = new ArrayList<>();
        for (Long skuId : resultSkuIds) {
            ReturnableSkuVo vo = new ReturnableSkuVo();
            vo.setSkuId(skuId);
            BigDecimal totalReceived = receivedMap.getOrDefault(skuId, BigDecimal.ZERO);
            BigDecimal totalReturned = returnedMap.getOrDefault(skuId, BigDecimal.ZERO);
            BigDecimal returnable = totalReceived.subtract(totalReturned);
            if (returnable.compareTo(BigDecimal.ZERO) < 0) {
                returnable = BigDecimal.ZERO;
            }
            vo.setTotalReceived(totalReceived);
            vo.setTotalReturned(totalReturned);
            vo.setReturnable(returnable);
            // 填充 SKU 和物品信息
            ItemSkuMapVo skuMapVo = skuMap.get(skuId);
            if (skuMapVo != null) {
                if (skuMapVo.getItemSku() != null) {
                    vo.setSkuName(skuMapVo.getItemSku().getSkuName());
                    vo.setBarcode(skuMapVo.getItemSku().getBarcode());
                }
                if (skuMapVo.getItem() != null) {
                    vo.setItemId(skuMapVo.getItem().getId());
                    vo.setItemName(skuMapVo.getItem().getItemName());
                }
            }
            result.add(vo);
        }
        return result;
    }
}
