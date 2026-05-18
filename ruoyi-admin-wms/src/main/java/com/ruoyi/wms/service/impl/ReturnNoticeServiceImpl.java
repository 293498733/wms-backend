package com.ruoyi.wms.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.MapstructUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.mybatis.core.page.PageQuery;
import com.ruoyi.common.mybatis.core.page.TableDataInfo;
import com.ruoyi.common.redis.utils.ReturnNoticeNoUtils;
import com.ruoyi.common.satoken.utils.LoginHelper;
import com.ruoyi.wms.domain.bo.ReturnNoticeBo;
import com.ruoyi.wms.domain.bo.ReturnNoticeDetailBo;
import com.ruoyi.wms.domain.bo.ShipmentOrderBo;
import com.ruoyi.wms.domain.bo.ShipmentOrderDetailBo;
import com.ruoyi.wms.domain.entity.ItemSku;
import com.ruoyi.wms.domain.entity.RepairNotice;
import com.ruoyi.wms.domain.entity.ReturnNotice;
import com.ruoyi.wms.domain.entity.ReturnNoticeDetail;
import com.ruoyi.wms.domain.vo.ReturnNoticeVo;
import com.ruoyi.wms.domain.vo.ReturnableSkuVo;
import com.ruoyi.wms.mapper.ItemSkuMapper;
import com.ruoyi.wms.mapper.RepairNoticeMapper;
import com.ruoyi.wms.mapper.ReturnNoticeDetailMapper;
import com.ruoyi.wms.mapper.ReturnNoticeMapper;
import com.ruoyi.wms.service.InventoryHistoryService;
import com.ruoyi.wms.service.InventoryService;
import com.ruoyi.wms.service.ItemSkuService;
import com.ruoyi.wms.service.RepairNoticeService;
import com.ruoyi.wms.service.ReturnNoticeService;
import com.ruoyi.wms.service.ShipmentOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class ReturnNoticeServiceImpl implements ReturnNoticeService {

    private final ReturnNoticeMapper returnNoticeMapper;
    private final ReturnNoticeDetailMapper returnNoticeDetailMapper;
    private final RepairNoticeMapper repairNoticeMapper;
    private final ItemSkuMapper itemSkuMapper;
    private final RepairNoticeService repairNoticeService;
    private final ItemSkuService itemSkuService;
    private final ShipmentOrderService shipmentOrderService;

    @Override
    public ReturnNoticeVo queryById(Long id) {
        ReturnNoticeVo vo = returnNoticeMapper.selectVoById(id);
        if (vo == null) {
            return null;
        }
        // 填充明细
        LambdaQueryWrapper<ReturnNoticeDetail> detailLqw = Wrappers.lambdaQuery();
        detailLqw.eq(ReturnNoticeDetail::getReturnId, id);
        List<ReturnNoticeDetail> details = returnNoticeDetailMapper.selectList(detailLqw);
        vo.setDetails(MapstructUtils.convert(details, com.ruoyi.wms.domain.vo.ReturnNoticeDetailVo.class));

        // 填充返修通知单号
        if (vo.getRepairNoticeId() != null) {
            RepairNotice repairNotice = repairNoticeMapper.selectById(vo.getRepairNoticeId());
            if (repairNotice != null) {
                vo.setRepairNoticeNo(repairNotice.getNoticeNo());
            }
        }

        return vo;
    }

    @Override
    public TableDataInfo<ReturnNoticeVo> queryPageList(ReturnNoticeBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<ReturnNotice> lqw = buildQueryWrapper(bo);
        Page<ReturnNoticeVo> result = returnNoticeMapper.selectVoPage(pageQuery.build(), lqw);
        // 填充关联返修通知单号
        if (result.getRecords() != null) {
            for (ReturnNoticeVo vo : result.getRecords()) {
                if (vo.getRepairNoticeId() != null) {
                    RepairNotice repairNotice = repairNoticeMapper.selectById(vo.getRepairNoticeId());
                    if (repairNotice != null) {
                        vo.setRepairNoticeNo(repairNotice.getNoticeNo());
                    }
                }
            }
        }
        return TableDataInfo.build(result);
    }

    private LambdaQueryWrapper<ReturnNotice> buildQueryWrapper(ReturnNoticeBo bo) {
        LambdaQueryWrapper<ReturnNotice> lqw = Wrappers.lambdaQuery();

        lqw.like(StringUtils.isNotBlank(bo.getReturnNoticeNo()), ReturnNotice::getReturnNoticeNo, bo.getReturnNoticeNo());
        lqw.eq(bo.getRepairNoticeId() != null, ReturnNotice::getRepairNoticeId, bo.getRepairNoticeId());
        lqw.eq(StringUtils.isNotBlank(bo.getStatus()), ReturnNotice::getStatus, bo.getStatus());

        // 数据权限：非管理员仅看自己创建（草稿）或自己创建+处理机构成员（已提交及之后）
        Long currentUserId = LoginHelper.getUserId();
        boolean isAdmin = LoginHelper.isAdmin();
        if (!isAdmin) {
            lqw.and(wrapper -> wrapper
                .or(w1 -> w1.eq(ReturnNotice::getStatus, "0").eq(ReturnNotice::getCreateBy, String.valueOf(currentUserId)))
                .or(w2 -> w2.in(ReturnNotice::getStatus, "2", "3", "9").eq(ReturnNotice::getCreateBy, String.valueOf(currentUserId)))
            );
        }

        lqw.eq(ReturnNotice::getDelFlag, "0");
        lqw.orderByDesc(ReturnNotice::getCreateTime);
        return lqw;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long insertByBo(ReturnNoticeBo bo) {
        // 校验返修通知单
        validateRepairNotice(bo.getRepairNoticeId());

        ReturnNotice add = MapstructUtils.convert(bo, ReturnNotice.class);
        add.setReturnNoticeNo(buildNoticeNoWithRetry());
        add.setStatus("0");
        add.setHandlerId(LoginHelper.getUserId());
        add.setHandlerName(LoginHelper.getUsername());

        // 自动计算总数量
        BigDecimal totalQty = calculateTotalQuantity(bo.getDetails());
        add.setTotalQuantity(totalQty);

        try {
            returnNoticeMapper.insert(add);
            // 保存明细
            saveDetails(add.getId(), bo.getDetails());
        } catch (DuplicateKeyException e) {
            throw new ServiceException("返回通知单号重复，请稍后重试");
        }

        return add.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateByBo(ReturnNoticeBo bo) {
        if (bo.getId() == null) {
            throw new ServiceException("修改失败，主键不能为空");
        }

        ReturnNotice old = getByIdRequired(bo.getId());
        checkEditable(old, "编辑");

        // 仅创建人可编辑
        if (!String.valueOf(old.getCreateBy()).equals(String.valueOf(LoginHelper.getUserId()))) {
            throw new ServiceException("只有创建人才能编辑该单据");
        }

        ReturnNotice update = MapstructUtils.convert(bo, ReturnNotice.class);
        update.setTotalQuantity(calculateTotalQuantity(bo.getDetails()));

        returnNoticeMapper.updateById(update);
        // 删除旧明细，重新插入
        deleteDetailsByReturnId(bo.getId());
        saveDetails(bo.getId(), bo.getDetails());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submit(ReturnNoticeBo bo) {
        // 校验必填字段
        if (bo.getWarehouseId() == null) {
            throw new ServiceException("出库仓库不能为空");
        }
        if (CollUtil.isEmpty(bo.getDetails())) {
            throw new ServiceException("明细不能为空");
        }
        for (ReturnNoticeDetailBo detail : bo.getDetails()) {
            if (detail.getQuantity() == null || detail.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
                throw new ServiceException("明细数量必须大于0");
            }
        }

        // 校验返修通知单
        validateRepairNotice(bo.getRepairNoticeId());

        // 校验每个SKU的返回数量 ≤ 可返回数量
        List<ReturnableSkuVo> returnableSkus = repairNoticeService.getReturnableSkus(bo.getRepairNoticeId());
        Map<Long, ReturnableSkuVo> skuMap = returnableSkus.stream()
            .collect(Collectors.toMap(ReturnableSkuVo::getSkuId, s -> s));
        for (ReturnNoticeDetailBo detail : bo.getDetails()) {
            ReturnableSkuVo returnable = skuMap.get(detail.getSkuId());
            if (returnable == null) {
                throw new ServiceException("SKU(ID=" + detail.getSkuId() + ")不在该返修通知单的可返回列表中");
            }
            if (detail.getQuantity().compareTo(returnable.getReturnable()) > 0) {
                throw new ServiceException("SKU(" + returnable.getSkuName() + ")返回数量(" + detail.getQuantity()
                    + ")超过可返回数量(" + returnable.getReturnable() + ")");
            }
        }

        if (bo.getId() == null) {
            // 新建并提交
            ReturnNotice add = MapstructUtils.convert(bo, ReturnNotice.class);
            add.setReturnNoticeNo(buildNoticeNoWithRetry());
            add.setStatus("2");
            add.setHandlerId(LoginHelper.getUserId());
            add.setHandlerName(LoginHelper.getUsername());
            add.setTotalQuantity(calculateTotalQuantity(bo.getDetails()));

            try {
                returnNoticeMapper.insert(add);
                saveDetails(add.getId(), bo.getDetails());
            } catch (DuplicateKeyException e) {
                throw new ServiceException("返回通知单号重复，请稍后重试");
            }
        } else {
            // 更新草稿并提交
            ReturnNotice old = getByIdRequired(bo.getId());
            if (!"0".equals(old.getStatus())) {
                throw new ServiceException("只有草稿状态的单据才能提交");
            }
            if (!String.valueOf(old.getCreateBy()).equals(String.valueOf(LoginHelper.getUserId()))) {
                throw new ServiceException("只有创建人才能提交该单据");
            }

            ReturnNotice update = MapstructUtils.convert(bo, ReturnNotice.class);
            update.setStatus("2");
            update.setTotalQuantity(calculateTotalQuantity(bo.getDetails()));

            returnNoticeMapper.updateById(update);
            deleteDetailsByReturnId(bo.getId());
            saveDetails(bo.getId(), bo.getDetails());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirm(Long id) {
        ReturnNotice returnNotice = getByIdRequired(id);

        // 校验：状态必须是已提交(2)
        if (!"2".equals(returnNotice.getStatus())) {
            throw new ServiceException("只有已提交状态的返回通知单才能确认出库");
        }

        // 校验仓库
        if (returnNotice.getWarehouseId() == null) {
            throw new ServiceException("出库仓库未设置");
        }

        // 加载明细
        LambdaQueryWrapper<ReturnNoticeDetail> detailLqw = Wrappers.lambdaQuery();
        detailLqw.eq(ReturnNoticeDetail::getReturnId, id);
        List<ReturnNoticeDetail> details = returnNoticeDetailMapper.selectList(detailLqw);
        if (CollUtil.isEmpty(details)) {
            throw new ServiceException("返回通知单明细为空，无法出库");
        }

        // 再次校验每个SKU的累计返回数量 ≤ 已入库数量（防并发超量）
        List<ReturnableSkuVo> returnableSkus = repairNoticeService.getReturnableSkus(returnNotice.getRepairNoticeId());
        Map<Long, ReturnableSkuVo> skuMap = returnableSkus.stream()
            .collect(Collectors.toMap(ReturnableSkuVo::getSkuId, s -> s));
        for (ReturnNoticeDetail detail : details) {
            ReturnableSkuVo returnable = skuMap.get(detail.getSkuId());
            if (returnable == null) {
                throw new ServiceException("SKU(ID=" + detail.getSkuId() + ")不在该返修通知单的可返回列表中");
            }
            // getReturnableSkus 的 totalReturned 只包含已出库(status=3)的，不包含当前单据
            // 所以 returnable = totalReceived - totalReturned(已出库的)
            // 当前明细的 quantity 必须 ≤ returnable
            if (detail.getQuantity().compareTo(returnable.getReturnable()) > 0) {
                throw new ServiceException("SKU(" + returnable.getSkuName() + ")返回数量(" + detail.getQuantity()
                    + ")超过可返回数量(" + returnable.getReturnable() + ")");
            }
        }

        // 生成出库单号：CK + yyyyMMddHHmmss + 4位序列
        String shipmentOrderNo = generateShipmentOrderNo();

        // 构建 ShipmentOrderBo
        ShipmentOrderBo shipmentBo = new ShipmentOrderBo();
        shipmentBo.setOrderNo(shipmentOrderNo);
        shipmentBo.setOptType(4L);
        shipmentBo.setBizOrderNo(returnNotice.getReturnNoticeNo());
        shipmentBo.setWarehouseId(returnNotice.getWarehouseId());
        shipmentBo.setOrderStatus(1); // 已完成
        shipmentBo.setTotalQuantity(returnNotice.getTotalQuantity());

        List<ShipmentOrderDetailBo> shipmentDetails = new ArrayList<>();
        for (ReturnNoticeDetail detail : details) {
            ShipmentOrderDetailBo sd = new ShipmentOrderDetailBo();
            sd.setSkuId(detail.getSkuId());
            sd.setQuantity(detail.getQuantity());
            sd.setWarehouseId(returnNotice.getWarehouseId());
            shipmentDetails.add(sd);
        }
        shipmentBo.setDetails(shipmentDetails);

        // 调用 ShipmentOrderService.shipment() 进行出库（含创建出库单、扣库存、记录流水）
        shipmentOrderService.shipment(shipmentBo);

        // 批量更新 SKU 维修状态：2(维修中) → 5(已回寄)
        List<Long> skuIds = details.stream()
            .map(ReturnNoticeDetail::getSkuId)
            .collect(Collectors.toList());
        itemSkuService.batchUpdateRepairStatus(skuIds, 5);

        // 更新 return_notice.status = 3(已出库)
        LambdaUpdateWrapper<ReturnNotice> updateWrapper = Wrappers.lambdaUpdate();
        updateWrapper.eq(ReturnNotice::getId, id);
        updateWrapper.set(ReturnNotice::getStatus, "3");
        returnNoticeMapper.update(null, updateWrapper);

        // 更新 SKU 的 return_time
        Date now = new Date();
        for (Long skuId : skuIds) {
            ItemSku sku = new ItemSku();
            sku.setId(skuId);
            sku.setReturnTime(now);
            itemSkuMapper.updateById(sku);
        }

        // 检查返修通知单是否全部返回完成
        checkAndUpdateRepairNoticeComplete(returnNotice.getRepairNoticeId());
    }

    /**
     * 检查返修通知单是否全部返回完成
     */
    private void checkAndUpdateRepairNoticeComplete(Long repairNoticeId) {
        if (repairNoticeId == null) {
            return;
        }

        // 查询该返修通知单下所有 SKU 的可返回信息
        List<ReturnableSkuVo> returnableSkus = repairNoticeService.getReturnableSkus(repairNoticeId);

        // 检查是否全部返回完成：所有 SKU 的 totalReturned >= totalReceived
        boolean allComplete = returnableSkus.stream()
            .allMatch(s -> s.getTotalReturned().compareTo(s.getTotalReceived()) >= 0);

        if (allComplete) {
            // 更新 repair_notice.status = 4(已回寄)
            LambdaUpdateWrapper<RepairNotice> wrapper = Wrappers.lambdaUpdate();
            wrapper.eq(RepairNotice::getId, repairNoticeId);
            wrapper.set(RepairNotice::getStatus, "4");
            repairNoticeMapper.update(null, wrapper);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void voidById(Long id) {
        ReturnNotice returnNotice = getByIdRequired(id);

        // 仅已提交(2)状态可作废
        if (!"2".equals(returnNotice.getStatus())) {
            throw new ServiceException("仅已提交状态的返回通知单可作废");
        }

        LambdaUpdateWrapper<ReturnNotice> wrapper = Wrappers.lambdaUpdate();
        wrapper.eq(ReturnNotice::getId, id);
        wrapper.set(ReturnNotice::getStatus, "9");
        returnNoticeMapper.update(null, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByIds(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }

        for (Long id : ids) {
            ReturnNotice entity = returnNoticeMapper.selectById(id);
            if (entity == null) {
                continue;
            }
            if (!"0".equals(entity.getStatus())) {
                throw new ServiceException("只有草稿状态的单据才能删除");
            }
            // 仅创建人可删除
            if (!String.valueOf(entity.getCreateBy()).equals(String.valueOf(LoginHelper.getUserId()))) {
                throw new ServiceException("只有创建人才能删除该单据");
            }
            // 逻辑删除
            LambdaUpdateWrapper<ReturnNotice> wrapper = Wrappers.lambdaUpdate();
            wrapper.eq(ReturnNotice::getId, id);
            wrapper.set(ReturnNotice::getDelFlag, "2");
            returnNoticeMapper.update(null, wrapper);
        }
    }

    /**
     * 校验返修通知单是否存在且状态为处理中(3)
     */
    private void validateRepairNotice(Long repairNoticeId) {
        if (repairNoticeId == null) {
            throw new ServiceException("关联返修通知单不能为空");
        }
        RepairNotice notice = repairNoticeMapper.selectById(repairNoticeId);
        if (notice == null) {
            throw new ServiceException("返修通知单不存在");
        }
        if (!"3".equals(notice.getStatus())) {
            throw new ServiceException("返修通知单状态需为处理中(3)，当前状态：" + notice.getStatus());
        }
    }

    private ReturnNotice getByIdRequired(Long id) {
        ReturnNotice entity = returnNoticeMapper.selectById(id);
        if (entity == null) {
            throw new ServiceException("返回通知单不存在");
        }
        return entity;
    }

    private void checkEditable(ReturnNotice entity, String action) {
        if (!"0".equals(entity.getStatus())) {
            throw new ServiceException("当前单据状态不允许" + action);
        }
    }

    private BigDecimal calculateTotalQuantity(List<ReturnNoticeDetailBo> details) {
        if (CollUtil.isEmpty(details)) {
            return BigDecimal.ZERO;
        }
        return details.stream()
            .map(ReturnNoticeDetailBo::getQuantity)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void saveDetails(Long returnId, List<ReturnNoticeDetailBo> detailBos) {
        if (CollUtil.isEmpty(detailBos)) {
            return;
        }
        List<ReturnNoticeDetail> details = new ArrayList<>();
        for (ReturnNoticeDetailBo bo : detailBos) {
            ReturnNoticeDetail detail = new ReturnNoticeDetail();
            detail.setReturnId(returnId);
            detail.setSkuId(bo.getSkuId());
            detail.setSkuName(bo.getSkuName());
            detail.setQuantity(bo.getQuantity());
            detail.setRemark(bo.getRemark());
            details.add(detail);
        }
        returnNoticeDetailMapper.insertBatch(details);
    }

    private void deleteDetailsByReturnId(Long returnId) {
        LambdaQueryWrapper<ReturnNoticeDetail> lqw = Wrappers.lambdaQuery();
        lqw.eq(ReturnNoticeDetail::getReturnId, returnId);
        returnNoticeDetailMapper.delete(lqw);
    }

    /**
     * 生成返回通知单号（含重试）
     */
    private String buildNoticeNoWithRetry() {
        int retry = 0;
        while (retry < 3) {
            String noticeNo = ReturnNoticeNoUtils.generateNoticeNo();
            if (!existsNoticeNo(noticeNo)) {
                return noticeNo;
            }
            retry++;
        }
        throw new ServiceException("生成返回通知单号失败，请稍后重试");
    }

    private boolean existsNoticeNo(String noticeNo) {
        LambdaQueryWrapper<ReturnNotice> lqw = Wrappers.lambdaQuery();
        lqw.eq(ReturnNotice::getReturnNoticeNo, noticeNo);
        return returnNoticeMapper.exists(lqw);
    }

    /**
     * 生成出库单号
     * 规则：CK + yyyyMMddHHmmss + 4位Redis自增流水号
     */
    private static final DateTimeFormatter SHIPMENT_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final DateTimeFormatter SHIPMENT_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    private String generateShipmentOrderNo() {
        LocalDateTime now = LocalDateTime.now();
        String timeStr = now.format(SHIPMENT_TIME_FORMATTER);
        String dayStr = now.format(SHIPMENT_DATE_FORMATTER);

        String redisKey = "shipment_order:no:" + dayStr;
        long seq = com.ruoyi.common.redis.utils.RedisUtils.incrAtomicValue(redisKey);
        if (seq == 1) {
            com.ruoyi.common.redis.utils.RedisUtils.expire(redisKey, Duration.ofDays(2));
        }
        if (seq > 9999) {
            throw new ServiceException("当天出库单号生成次数过多，请稍后重试");
        }
        return "CK" + timeStr + String.format("%04d", seq);
    }
}
