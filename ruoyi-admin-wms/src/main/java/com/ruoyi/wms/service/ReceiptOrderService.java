package com.ruoyi.wms.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.constant.ServiceConstants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.exception.base.BaseException;
import com.ruoyi.common.core.utils.MapstructUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.mybatis.core.domain.BaseEntity;
import com.ruoyi.common.mybatis.core.page.PageQuery;
import com.ruoyi.common.mybatis.core.page.TableDataInfo;
import com.ruoyi.common.satoken.utils.LoginHelper;
import com.ruoyi.wms.domain.bo.ReceiptOrderBo;
import com.ruoyi.wms.domain.bo.ReceiptOrderDetailBo;
import com.ruoyi.wms.domain.entity.ReceiptOrder;
import com.ruoyi.wms.domain.entity.ReceiptOrderDetail;
import com.ruoyi.wms.domain.entity.RepairNotice;
import com.ruoyi.wms.domain.vo.ReceiptOrderDetailVo;
import com.ruoyi.wms.domain.vo.ReceiptOrderVo;
import com.ruoyi.wms.mapper.ReceiptOrderMapper;
import com.ruoyi.wms.mapper.RepairNoticeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 入库单Service业务层处理
 *
 * @author zcc
 * @date 2024-07-19
 */
@RequiredArgsConstructor
@Service
public class ReceiptOrderService {

    private final ReceiptOrderMapper receiptOrderMapper;
    private final ReceiptOrderDetailService receiptOrderDetailService;
    private final InventoryService inventoryService;
    private final InventoryHistoryService inventoryHistoryService;
    private final ItemSkuService itemSkuService;
    private final RepairNoticeMapper repairNoticeMapper;
    private final RepairNoticeDetailService repairNoticeDetailService;
    private static final Long REPAIR_RECEIPT_OPT_TYPE = 1L;

    /**
     * 查询入库单
     */
    public ReceiptOrderVo queryById(Long id){
        ReceiptOrderVo receiptOrderVo = receiptOrderMapper.selectVoById(id);
        Assert.notNull(receiptOrderVo, "入库单不存在");
        receiptOrderVo.setDetails(receiptOrderDetailService.queryByReceiptOrderId(id));
        return receiptOrderVo;
    }

    public Long queryIdByOrderNo(String orderNo){
        ReceiptOrderVo receiptOrderVo = receiptOrderMapper.selectVoOne(new QueryWrapper<ReceiptOrder>().eq("order_no",orderNo));
        return receiptOrderVo != null ? receiptOrderVo.getId() : null;
    }

    /**
     * 查询入库单列表
     */
    public TableDataInfo<ReceiptOrderVo> queryPageList(ReceiptOrderBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<ReceiptOrder> lqw = buildQueryWrapper(bo);
        Page<ReceiptOrderVo> result = receiptOrderMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询入库单列表
     */
    public List<ReceiptOrderVo> queryList(ReceiptOrderBo bo) {
        LambdaQueryWrapper<ReceiptOrder> lqw = buildQueryWrapper(bo);
        return receiptOrderMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<ReceiptOrder> buildQueryWrapper(ReceiptOrderBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<ReceiptOrder> lqw = Wrappers.lambdaQuery();
        lqw.eq(StringUtils.isNotBlank(bo.getOrderNo()), ReceiptOrder::getOrderNo, bo.getOrderNo());
        lqw.eq(bo.getOptType() != null, ReceiptOrder::getOptType, bo.getOptType());
        lqw.eq(bo.getMerchantId() != null, ReceiptOrder::getMerchantId, bo.getMerchantId());
        lqw.eq(StringUtils.isNotBlank(bo.getOrderNo()), ReceiptOrder::getOrderNo, bo.getOrderNo());
        lqw.eq(bo.getTotalAmount() != null, ReceiptOrder::getTotalAmount, bo.getTotalAmount());
        lqw.eq(bo.getOrderStatus() != null, ReceiptOrder::getOrderStatus, bo.getOrderStatus());
        lqw.orderByDesc(BaseEntity::getCreateTime);
        return lqw;
    }

    /**
     * 暂存入库单
     */
    @Transactional
    public Long insertByBo(ReceiptOrderBo bo) {
        validateDuplicateSkuInDetails(bo.getDetails());
        // 校验入库单号唯一性
        validateReceiptOrderNo(bo.getOrderNo());
        // 创建入库单
        ReceiptOrder add = MapstructUtils.convert(bo, ReceiptOrder.class);
        receiptOrderMapper.insert(add);
        bo.setId(add.getId());
        List<ReceiptOrderDetailBo> detailBoList = bo.getDetails();
        List<ReceiptOrderDetail> addDetailList = MapstructUtils.convert(detailBoList, ReceiptOrderDetail.class);
        addDetailList.forEach(it -> {
            it.setOrderId(add.getId());
        });
        // 创建入库单明细
        receiptOrderDetailService.saveDetails(addDetailList);
        return add.getId();
    }

    /**
     * 入库：
     * 1.校验
     * 2.保存入库单和入库单明细
     * 3.保存库存明细
     * 4.增加库存
     * 5.保存库存记录
     */
    @Transactional
    public void receive(ReceiptOrderBo bo) {
        // 1. 校验
        validateBeforeReceive(bo);

        // 2. 保存入库单和入库单明细
        if (Objects.isNull(bo.getId())) {
            insertByBo(bo);
        } else {
            updateByBo(bo);
        }

        // 3.增加库存
        inventoryService.add(bo.getDetails(), isRepairReceipt(bo));

        // 4.保存库存记录
        inventoryHistoryService.saveInventoryHistory(bo,ServiceConstants.InventoryHistoryOrderType.RECEIPT,true);

        // 5. 返修入库时，同步更新 SKU 维修状态为"维修中"
        if (isRepairReceipt(bo)) {
            List<Long> skuIds = bo.getDetails().stream()
                .map(ReceiptOrderDetailBo::getSkuId)
                .collect(Collectors.toList());
            itemSkuService.batchUpdateRepairStatus(skuIds, 2);

            // 6. 自动完成通知单：判断入库明细是否覆盖通知单全部SKU
            autoFinishRepairNoticeIfComplete(bo);
        }
    }

    private void validateBeforeReceive(ReceiptOrderBo bo) {
        if (CollUtil.isEmpty(bo.getDetails())) {
            throw new BaseException("商品明细不能为空");
        }
        validateDuplicateSkuInDetails(bo.getDetails());
        if (isRepairReceipt(bo)) {
            validateRepairReceiptDetails(bo);
        }
    }

    /**
     * 修改入库单
     */
    @Transactional
    public void updateByBo(ReceiptOrderBo bo) {
        validateDuplicateSkuInDetails(bo.getDetails());
        // 更新入库单
        ReceiptOrder update = MapstructUtils.convert(bo, ReceiptOrder.class);
        receiptOrderMapper.updateById(update);
        // 保存入库单明细
        List<ReceiptOrderDetail> detailList = MapstructUtils.convert(bo.getDetails(), ReceiptOrderDetail.class);
        //需要考虑detail删除
        List<ReceiptOrderDetailVo> dbList = receiptOrderDetailService.queryByReceiptOrderId(bo.getId());
        Set<Long> ids = detailList.stream().filter(it -> it.getId() != null).map(it -> it.getId()).collect(Collectors.toSet());
        List<ReceiptOrderDetailVo> delList = dbList.stream().filter(it -> !ids.contains(it.getId())).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(delList)) {
            receiptOrderDetailService.deleteByIds(delList.stream().map(it->it.getId()).collect(Collectors.toList()));
        }
        detailList.forEach(it -> it.setOrderId(bo.getId()));
        receiptOrderDetailService.saveDetails(detailList);
    }

    /**
     * 入库单作废
     * @param id
     */
    public void editToInvalid(Long id) {
        LambdaUpdateWrapper<ReceiptOrder> wrapper = Wrappers.lambdaUpdate();
        wrapper.eq(ReceiptOrder::getId, id);
        wrapper.set(ReceiptOrder::getOrderStatus, ServiceConstants.ReceiptOrderStatus.INVALID);
        receiptOrderMapper.update(null, wrapper);
    }

    /**
     * 删除入库单
     */
    public void deleteById(Long id) {
        validateIdBeforeDelete(id);
        receiptOrderMapper.deleteById(id);
    }

    private void validateIdBeforeDelete(Long id) {
        ReceiptOrderVo receiptOrderVo = queryById(id);
        Assert.notNull(receiptOrderVo, "入库单不存在");
        if (ServiceConstants.ReceiptOrderStatus.FINISH.equals(receiptOrderVo.getOrderStatus())) {
            throw new ServiceException("删除失败", HttpStatus.CONFLICT,"入库单【" + receiptOrderVo.getOrderNo() + "】已入库，无法删除！");
        }
    }

    /**
     * 批量删除入库单
     */
    public void deleteByIds(Collection<Long> ids) {
        receiptOrderMapper.deleteBatchIds(ids);
    }

    public void validateReceiptOrderNo(String receiptOrderNo) {
        LambdaQueryWrapper<ReceiptOrder> receiptOrderLqw = Wrappers.lambdaQuery();
        receiptOrderLqw.eq(ReceiptOrder::getOrderNo, receiptOrderNo);
        ReceiptOrder receiptOrder = receiptOrderMapper.selectOne(receiptOrderLqw);
        Assert.isNull(receiptOrder, "入库单号重复，请手动修改");
    }

    private boolean isRepairReceipt(ReceiptOrderBo bo) {
        return Objects.equals(REPAIR_RECEIPT_OPT_TYPE, bo.getOptType());
    }

    private void validateDuplicateSkuInDetails(List<ReceiptOrderDetailBo> details) {
        if (CollUtil.isEmpty(details)) {
            return;
        }
        Set<Long> skuIdSet = new HashSet<>();
        for (ReceiptOrderDetailBo detail : details) {
            if (detail == null || detail.getSkuId() == null) {
                throw new ServiceException("商品明细必须包含skuId");
            }
            if (!skuIdSet.add(detail.getSkuId())) {
                throw new ServiceException("同一单据不允许重复选择同一物品");
            }
        }
    }

    private void validateRepairReceiptDetails(ReceiptOrderBo bo) {
        if (StringUtils.isBlank(bo.getBizOrderNo())) {
            throw new ServiceException("返修入库必须选择返修通知单");
        }
        // 查询返修通知单并校验状态
        LambdaQueryWrapper<RepairNotice> lqw = Wrappers.lambdaQuery();
        lqw.eq(RepairNotice::getNoticeNo, bo.getBizOrderNo());
        RepairNotice notice = repairNoticeMapper.selectOne(lqw);
        if (notice == null) {
            throw new ServiceException("返修通知单不存在");
        }
        // 核对通过后状态变为3（处理中），此时入库也应放行
        if (!"2".equals(notice.getStatus()) && !"3".equals(notice.getStatus())) {
            throw new ServiceException("仅已提交或处理中状态的返修通知单可用于返修入库");
        }
        if (!LoginHelper.isAdmin() && !Objects.equals(notice.getHandlerDeptId(), LoginHelper.getDeptId())) {
            throw new ServiceException("该返修通知单不属于当前机构，无法用于返修入库");
        }
        Set<Long> noticeSkuIdSet = repairNoticeDetailService.querySkuIdSetByNoticeId(notice.getId());
        if (noticeSkuIdSet.isEmpty()) {
            throw new ServiceException("返修通知单未关联可入库物品");
        }
        for (ReceiptOrderDetailBo detail : bo.getDetails()) {
            if (!noticeSkuIdSet.contains(detail.getSkuId())) {
                throw new ServiceException("入库物品不属于所选返修通知单");
            }
            if (detail.getQuantity() == null || detail.getQuantity().compareTo(java.math.BigDecimal.ONE) != 0) {
                throw new ServiceException("返修入库单个物品数量必须为1");
            }
        }
    }

    /**
     * 返修入库单确认后，判断入库明细是否覆盖通知单全部SKU，若是则自动完成通知单
     */
    private void autoFinishRepairNoticeIfComplete(ReceiptOrderBo bo) {
        if (bo.getId() == null) {
            return;
        }
        // 从数据库查入库单，前端回传的 bo 可能不含 bizOrderNo
        ReceiptOrder receiptOrder = receiptOrderMapper.selectById(bo.getId());
        if (receiptOrder == null || StringUtils.isBlank(receiptOrder.getBizOrderNo())) {
            return;
        }
        String bizOrderNo = receiptOrder.getBizOrderNo();
        LambdaQueryWrapper<RepairNotice> noticeLqw = Wrappers.lambdaQuery();
        noticeLqw.eq(RepairNotice::getNoticeNo, bizOrderNo);
        RepairNotice notice = repairNoticeMapper.selectOne(noticeLqw);
        if (notice == null || !"3".equals(notice.getStatus())) {
            return;
        }
        Set<Long> noticeSkuIds = repairNoticeDetailService.querySkuIdSetByNoticeId(notice.getId());
        if (noticeSkuIds.isEmpty()) {
            return;
        }
        Set<Long> receiptSkuIds = bo.getDetails().stream()
            .map(ReceiptOrderDetailBo::getSkuId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        if (!receiptSkuIds.containsAll(noticeSkuIds)) {
            return;
        }
        LambdaUpdateWrapper<RepairNotice> wrapper = Wrappers.lambdaUpdate();
        wrapper.eq(RepairNotice::getId, notice.getId());
        wrapper.set(RepairNotice::getStatus, "5");
        wrapper.set(RepairNotice::getHandoverStatus, "3");
        // 入库单号从数据库记录获取，不从 bo 取
        String orderNo = receiptOrder.getOrderNo() != null
            ? receiptOrder.getOrderNo() : bo.getOrderNo();
        wrapper.set(RepairNotice::getRemark, notice.getRemark() == null
            ? "自动完成-入库单号" + orderNo
            : notice.getRemark() + "；自动完成-入库单号" + orderNo);
        repairNoticeMapper.update(null, wrapper);
    }
}
