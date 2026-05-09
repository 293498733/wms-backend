package com.ruoyi.wms.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.MapstructUtils;
import com.ruoyi.common.mybatis.core.page.PageQuery;
import com.ruoyi.common.mybatis.core.page.TableDataInfo;
import com.ruoyi.common.satoken.utils.LoginHelper;
import com.ruoyi.wms.domain.bo.ItemSkuBo;
import com.ruoyi.wms.domain.entity.Item;
import com.ruoyi.wms.domain.entity.ItemSku;
import com.ruoyi.wms.domain.vo.*;
import com.ruoyi.wms.mapper.ItemMapper;
import com.ruoyi.wms.mapper.ItemSkuMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@RequiredArgsConstructor(onConstructor_ = {@Lazy})
@Service
@Slf4j
public class ItemSkuService extends ServiceImpl<ItemSkuMapper, ItemSku> {


    private final ItemSkuMapper itemSkuMapper;
    private final ItemMapper itemMapper;
    private final InventoryService inventoryService;
    private final ItemSkuQrPreService itemSkuQrPreService;

    /**
     * 查询sku信息
     */

    public ItemSkuMapVo queryItemSkuMapVo(Long id) {
        return itemSkuMapper.queryItemSkuMapVo(id);
    }

    public ItemSkuVo queryById(Long id) {
        return itemSkuMapper.selectVoById(id);
    }


    /**
     * 查询sku信息列表，用于出入库的选择组件
     */

    public TableDataInfo<ItemSkuMapVo> queryPageList(ItemSkuBo bo, PageQuery pageQuery) {
        if (StrUtil.isNotBlank(bo.getRepairNoticeNo())) {
            bo.setCurrentDeptId(LoginHelper.getDeptId());
        }
        //开始查sku
        IPage<ItemSkuMapVo> result = itemSkuMapper.selectByBo(pageQuery.build(), bo);
        return TableDataInfo.build(result);
    }

    /**
     * 查询sku信息列表
     */

    public List<ItemSkuVo> queryList(ItemSkuBo bo) {
        LambdaQueryWrapper<ItemSku> lqw = buildQueryWrapper(bo);
        return itemSkuMapper.selectVoList(lqw);
    }


    /**
     * 查询商品详情（携带sku列表）
     */
    public List<ItemPageWithSkuVo> queryItemWithSkuList(ItemSkuBo bo) {
        // 1. 先查 sku 列表
        LambdaQueryWrapper<ItemSku> lqw = buildQueryWrapper(bo);
        List<ItemSkuVo> skuList = itemSkuMapper.selectVoList(lqw);

        if (CollUtil.isEmpty(skuList)) {
            return Collections.emptyList();
        }

        // 2. 提取 itemId 去重
        List<Long> itemIds = skuList.stream()
            .map(ItemSkuVo::getItemId)
            .filter(Objects::nonNull)
            .distinct()
            .collect(Collectors.toList());

        if (CollUtil.isEmpty(itemIds)) {
            return Collections.emptyList();
        }

        // 3. 批量查询 item 信息
        List<ItemVo> itemList = itemMapper.selectVoList(
            Wrappers.<Item>lambdaQuery().in(Item::getId, itemIds)
        );

        if (CollUtil.isEmpty(itemList)) {
            return Collections.emptyList();
        }

        // 4. item 转 map，方便回填
        Map<Long, ItemVo> itemMap = itemList.stream()
            .filter(item -> item.getId() != null)
            .collect(Collectors.toMap(ItemVo::getId, Function.identity(), (a, b) -> a));

        // 5. sku 按 itemId 分组
        Map<Long, List<ItemSkuVo>> skuGroupMap = skuList.stream()
            .filter(sku -> sku.getItemId() != null)
            .collect(Collectors.groupingBy(ItemSkuVo::getItemId));

        // 6. 组装结果
        List<ItemPageWithSkuVo> resultList = new ArrayList<>();
        for (Map.Entry<Long, List<ItemSkuVo>> entry : skuGroupMap.entrySet()) {
            Long itemId = entry.getKey();
            ItemVo itemVo = itemMap.get(itemId);

            // 理论上不会为空，但为了稳妥还是判一下
            if (ObjectUtil.isNull(itemVo)) {
                continue;
            }

            ItemPageWithSkuVo vo = new ItemPageWithSkuVo();
            vo.setItem(itemVo);
            vo.setSkuList(entry.getValue());
            resultList.add(vo);
        }

        return resultList;
    }

    private LambdaQueryWrapper<ItemSku> buildQueryWrapper(ItemSkuBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<ItemSku> lqw = Wrappers.lambdaQuery();
        lqw.like(StrUtil.isNotBlank(bo.getSkuName()), ItemSku::getSkuName, bo.getSkuName());
        lqw.eq(bo.getItemId() != null, ItemSku::getItemId, bo.getItemId());
        lqw.eq(StrUtil.isNotBlank(bo.getBarcode()), ItemSku::getBarcode, bo.getBarcode());
        lqw.eq(StrUtil.isNotBlank(bo.getSkuCode()), ItemSku::getSkuCode, bo.getSkuCode());
        lqw.orderByDesc(ItemSku::getItemId);
        return lqw;
    }

    /**
     * 新增sku信息
     */
    @Transactional(rollbackFor = Exception.class)
    public Boolean insertByBo(ItemSkuBo bo) {
        normalizeBeforeSave(bo);
        validateSkuCodeUnique(bo);
        ItemSku add = MapstructUtils.convert(bo, ItemSku.class);
        boolean inserted = itemSkuMapper.insert(add) > 0;
        if (inserted) {
            itemSkuQrPreService.consumeIfAvailable(add.getSkuCode(), add.getItemId(), add.getId());
        }
        return inserted;
    }

    /**
     * 修改sku信息
     */
    public Boolean updateByBo(ItemSkuBo bo) {
        normalizeBeforeSave(bo);
        validateSkuCodeUnique(bo);
        ItemSku update = MapstructUtils.convert(bo, ItemSku.class);
        return itemSkuMapper.updateById(update) > 0;
    }

    private void normalizeBeforeSave(ItemSkuBo bo) {
        if (bo == null) {
            return;
        }
        String barcode = StrUtil.trimToNull(bo.getBarcode());
        if (barcode != null) {
            bo.setBarcode(barcode);
        }
        if (StrUtil.isBlank(bo.getSkuCode()) && StrUtil.isNotBlank(bo.getBarcode())) {
            bo.setSkuCode(bo.getBarcode());
        }
        if (bo.getRepairStatus() == null) {
            bo.setRepairStatus(0);
        }
    }

    /**
     * 校验编码唯一
     */
    private void validateSkuCodeUnique(ItemSkuBo bo) {
        if (StrUtil.isBlank(bo.getSkuCode())) {
            throw new ServiceException("保存失败", HttpStatus.CONFLICT, "编码不能为空！");
        }

        LambdaQueryWrapper<ItemSku> lqw = Wrappers.lambdaQuery();
        lqw.eq(ItemSku::getSkuCode, bo.getSkuCode());
        lqw.ne(bo.getId() != null, ItemSku::getId, bo.getId());

        if (itemSkuMapper.selectCount(lqw) > 0) {
            throw new ServiceException("保存失败", HttpStatus.CONFLICT, "编码已存在，不能重复！");
        }
    }

    public void deleteById(Long id) {
        validateIdBeforeDelete(id);
        itemSkuMapper.deleteById(id);
    }

    private void validateIdBeforeDelete(Long id) {
        // 只有一个不能删除
        ItemSku itemSku = itemSkuMapper.selectById(id);

        if (queryByItemId(itemSku.getItemId()).size() <= 1) {
            throw new ServiceException("删除失败", HttpStatus.CONFLICT, "至少包含一个商品规格！");
        }
        // 校验库存是否已关联
        if (inventoryService.existsBySkuIds(List.of(id))) {
            throw new ServiceException("删除失败", HttpStatus.CONFLICT, "该规格已有业务关联，无法删除！");
        }
    }

    private void validateSkuIdsBeforeDelete(Collection<Long> skuIds) {
        if (CollUtil.isEmpty(skuIds)) {
            return;
        }
        if (inventoryService.existsBySkuIds(skuIds)) {
            throw new ServiceException("删除失败", HttpStatus.CONFLICT, "该商品已有业务关联，无法删除！");
        }
    }

    /**
     * 批量删除sku信息
     */

    public void deleteByIds(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        // 校验库存是否已关联
        validateSkuIdsBeforeDelete(ids);
        // 删除
        itemSkuMapper.deleteBatchIds(ids);
    }

    /**
     * 批量保存商品sku
     *
     * @param sku 商品sku
     */
    @Transactional
    public void saveOrUpdateBatchByBo(List<ItemSkuBo> sku) {
        List<ItemSku> itemSkuList = MapstructUtils.convert(sku, ItemSku.class);
        saveOrUpdateBatch(itemSkuList);
    }

    public void setItemId(List<ItemSkuBo> itemSkuList, Long itemId) {
        for (ItemSkuBo itemSkuBo : itemSkuList) {
            if (StrUtil.isBlank(itemSkuBo.getBarcode())) {
                itemSkuBo.setItemId(itemId);
            }
        }
    }

    /**
     * 查询sku列表
     *
     * @param id 商品id
     */

    public List<ItemSkuVo> queryByItemId(Long id) {
        LambdaQueryWrapper<ItemSku> lqw = Wrappers.lambdaQuery();
        lqw.eq(ItemSku::getItemId, id);
        return itemSkuMapper.selectVoList(lqw);
    }

    public Map<Long, ItemSkuMapVo> queryItemSkuMapVosByIds(Set<Long> skuIds) {
        return itemSkuMapper.queryItemSkuMapVos(skuIds).stream()
            .collect(Collectors.toMap(ItemSkuMapVo::getSkuId, Function.identity()));
    }

    public void setItemSkuMap(List<? extends BaseOrderDetailVo> details) {
        if (CollUtil.isNotEmpty(details)) {
            Set<Long> skuIds = details
                .stream()
                .map(BaseOrderDetailVo::getSkuId)
                .collect(Collectors.toSet());

            Map<Long, ItemSkuMapVo> itemSkuMap = this.queryItemSkuMapVosByIds(skuIds);

            details.forEach(detail -> {
                ItemSkuMapVo vo = itemSkuMap.get(detail.getSkuId());
                detail.setItemSku(vo.getItemSku());
                detail.setItem(vo.getItem());
            });
        }
    }

    /**
     * 按规格型号统计商品数量
     */
    public Map<Long, Long> countByItemIds(List<Long> itemIds) {
        if (CollUtil.isEmpty(itemIds)) {
            return Collections.emptyMap();
        }

        LambdaQueryWrapper<ItemSku> lqw = Wrappers.lambdaQuery();
        lqw.in(ItemSku::getItemId, itemIds);

        List<ItemSku> list = itemSkuMapper.selectList(lqw);
        return list.stream().collect(Collectors.groupingBy(ItemSku::getItemId, Collectors.counting()));
    }


    /**
     * 根据规格型号分页查询商品列表
     */
    public TableDataInfo<ItemSkuVo> queryPageByItemId(ItemSkuBo bo, PageQuery pageQuery) {
        if (bo.getItemId() == null) {
            throw new ServiceException("itemId不能为空");
        }

        LambdaQueryWrapper<ItemSku> lqw = Wrappers.lambdaQuery();
        lqw.eq(ItemSku::getItemId, bo.getItemId());
        lqw.like(StrUtil.isNotBlank(bo.getSkuName()), ItemSku::getSkuName, bo.getSkuName());
        lqw.like(StrUtil.isNotBlank(bo.getBarcode()), ItemSku::getBarcode, bo.getBarcode());
        lqw.eq(bo.getRepairStatus() != null, ItemSku::getRepairStatus, bo.getRepairStatus());
        lqw.orderByDesc(ItemSku::getId);

        Page<ItemSkuVo> result = itemSkuMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 返修通知单选择故障件时查询可选SKU（排除其他通知单已占用）
     */
    public TableDataInfo<ItemSkuVo> queryPageByItemIdForRepairNotice(ItemSkuBo bo, PageQuery pageQuery) {
        if (bo.getItemId() == null) {
            throw new ServiceException("itemId不能为空");
        }
        IPage<ItemSkuVo> result = itemSkuMapper.selectPageByItemIdForRepairNotice(pageQuery.build(), bo);
        return TableDataInfo.build(result);
    }

    /**
     * 批量更新SKU维修状态
     */
    public void batchUpdateRepairStatus(Collection<Long> skuIds, Integer repairStatus) {
        if (CollUtil.isEmpty(skuIds) || repairStatus == null) {
            return;
        }
        itemSkuMapper.batchUpdateRepairStatus(skuIds, repairStatus);
    }

}
