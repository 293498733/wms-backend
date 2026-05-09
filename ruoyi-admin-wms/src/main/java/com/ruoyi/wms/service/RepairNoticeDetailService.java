package com.ruoyi.wms.service;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.wms.domain.bo.RepairNoticeDetailBo;
import com.ruoyi.wms.domain.entity.RepairNoticeDetail;
import com.ruoyi.wms.domain.vo.ItemSkuMapVo;
import com.ruoyi.wms.domain.vo.RepairNoticeDetailVo;
import com.ruoyi.wms.mapper.RepairNoticeDetailMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class RepairNoticeDetailService extends ServiceImpl<RepairNoticeDetailMapper, RepairNoticeDetail> {

    private final RepairNoticeDetailMapper repairNoticeDetailMapper;
    private final ItemSkuService itemSkuService;

    public List<RepairNoticeDetailVo> queryByNoticeId(Long noticeId) {
        LambdaQueryWrapper<RepairNoticeDetail> lqw = Wrappers.lambdaQuery();
        lqw.eq(RepairNoticeDetail::getNoticeId, noticeId);
        List<RepairNoticeDetailVo> list = repairNoticeDetailMapper.selectVoList(lqw);
        if (CollUtil.isEmpty(list)) {
            return Collections.emptyList();
        }
        fillSkuAndItemInfo(list);
        return list;
    }

    @Transactional
    public void replaceByNoticeId(Long noticeId, List<RepairNoticeDetailBo> detailBos) {
        deleteByNoticeId(noticeId);
        if (CollUtil.isEmpty(detailBos)) {
            return;
        }
        validateDetailBos(detailBos);
        List<RepairNoticeDetail> details = detailBos.stream().map(bo -> {
            RepairNoticeDetail detail = new RepairNoticeDetail();
            detail.setId(bo.getId());
            detail.setSkuId(bo.getSkuId());
            detail.setNoticeId(noticeId);
            return detail;
        }).collect(Collectors.toList());
        saveBatch(details);
    }

    public void deleteByNoticeId(Long noticeId) {
        LambdaQueryWrapper<RepairNoticeDetail> lqw = Wrappers.lambdaQuery();
        lqw.eq(RepairNoticeDetail::getNoticeId, noticeId);
        remove(lqw);
    }

    public long countByNoticeId(Long noticeId) {
        LambdaQueryWrapper<RepairNoticeDetail> lqw = Wrappers.lambdaQuery();
        lqw.eq(RepairNoticeDetail::getNoticeId, noticeId);
        return count(lqw);
    }

    public Set<Long> querySkuIdSetByNoticeId(Long noticeId) {
        LambdaQueryWrapper<RepairNoticeDetail> lqw = Wrappers.lambdaQuery();
        lqw.select(RepairNoticeDetail::getSkuId);
        lqw.eq(RepairNoticeDetail::getNoticeId, noticeId);
        List<RepairNoticeDetail> details = repairNoticeDetailMapper.selectList(lqw);
        if (CollUtil.isEmpty(details)) {
            return Collections.emptySet();
        }
        return details.stream()
            .map(RepairNoticeDetail::getSkuId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
    }

    private void validateDetailBos(List<RepairNoticeDetailBo> detailBos) {
        Set<Long> seenSkuIds = new HashSet<>();
        for (RepairNoticeDetailBo detail : detailBos) {
            if (detail == null || detail.getSkuId() == null) {
                throw new ServiceException("故障件设备明细必须包含skuId");
            }
            if (!seenSkuIds.add(detail.getSkuId())) {
                throw new ServiceException("故障件设备明细不允许重复选择同一物品");
            }
        }
    }

    private void fillSkuAndItemInfo(List<RepairNoticeDetailVo> details) {
        Set<Long> skuIds = details.stream().map(RepairNoticeDetailVo::getSkuId).collect(Collectors.toSet());
        Map<Long, ItemSkuMapVo> itemSkuMap = itemSkuService.queryItemSkuMapVosByIds(skuIds);
        details.forEach(detail -> {
            ItemSkuMapVo vo = itemSkuMap.get(detail.getSkuId());
            if (vo == null) {
                return;
            }
            detail.setItemSku(vo.getItemSku());
            detail.setItem(vo.getItem());
        });
    }
}
