package com.ruoyi.wms.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.MapstructUtils;
import com.ruoyi.common.mybatis.core.page.PageQuery;
import com.ruoyi.common.mybatis.core.page.TableDataInfo;
import com.ruoyi.wms.domain.bo.ItemSkuQrPreBo;
import com.ruoyi.wms.domain.bo.ItemSkuQrPreGenerateBo;
import com.ruoyi.wms.domain.bo.ItemSkuQrPreGenerateLineBo;
import com.ruoyi.wms.domain.entity.Item;
import com.ruoyi.wms.domain.entity.ItemBrand;
import com.ruoyi.wms.domain.entity.ItemCategory;
import com.ruoyi.wms.domain.entity.ItemSkuQrPre;
import com.ruoyi.wms.domain.vo.ItemSkuQrPreGenerateVo;
import com.ruoyi.wms.domain.vo.ItemSkuQrPreVo;
import com.ruoyi.wms.mapper.ItemBrandMapper;
import com.ruoyi.wms.mapper.ItemCategoryMapper;
import com.ruoyi.wms.mapper.ItemMapper;
import com.ruoyi.wms.mapper.ItemSkuQrPreMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class ItemSkuQrPreService extends ServiceImpl<ItemSkuQrPreMapper, ItemSkuQrPre> {

    public static final int STATUS_UNUSED = 0;
    public static final int STATUS_USED = 1;
    public static final int STATUS_CANCELLED = 2;
    public static final int STATUS_EXPIRED = 3;
    private static final int MAX_BATCH_TOTAL = 1000;
    private static final int DEFAULT_VALID_DAYS = 90;
    private static final String PRE_CODE_PREFIX = "PRE-";
    private static final String LEGACY_PRE_CODE_PREFIX = "WMS-PRE-";

    private final ItemSkuQrPreMapper itemSkuQrPreMapper;
    private final ItemMapper itemMapper;
    private final ItemBrandMapper itemBrandMapper;
    private final ItemCategoryMapper itemCategoryMapper;

    public TableDataInfo<ItemSkuQrPreVo> queryPageList(ItemSkuQrPreBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<ItemSkuQrPre> lqw = buildQueryWrapper(bo);
        Page<ItemSkuQrPreVo> result = itemSkuQrPreMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    public List<ItemSkuQrPreVo> queryList(ItemSkuQrPreBo bo) {
        return itemSkuQrPreMapper.selectVoList(buildQueryWrapper(bo));
    }

    public ItemSkuQrPreVo queryByPreCode(String preCode) {
        ItemSkuQrPre qrPre = findByPreCode(preCode);
        if (qrPre == null) {
            return null;
        }
        refreshExpiredStatus(qrPre);
        return itemSkuQrPreMapper.selectVoById(qrPre.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public ItemSkuQrPreGenerateVo generate(ItemSkuQrPreGenerateBo bo) {
        if (bo == null || CollUtil.isEmpty(bo.getItems())) {
            throw new ServiceException("请选择需要生成二维码的规格型号");
        }

        int validDays = bo.getValidDays() == null ? DEFAULT_VALID_DAYS : bo.getValidDays();
        int total = bo.getItems().stream()
            .map(ItemSkuQrPreGenerateLineBo::getQuantity)
            .filter(Objects::nonNull)
            .mapToInt(Integer::intValue)
            .sum();

        if (total <= 0) {
            throw new ServiceException("生成数量必须大于0");
        }
        if (total > MAX_BATCH_TOTAL) {
            throw new ServiceException("单次最多生成" + MAX_BATCH_TOTAL + "个二维码");
        }

        List<Long> itemIds = bo.getItems().stream()
            .map(ItemSkuQrPreGenerateLineBo::getItemId)
            .filter(Objects::nonNull)
            .distinct()
            .collect(Collectors.toList());

        List<Item> items = itemMapper.selectBatchIds(itemIds);
        Map<Long, Item> itemMap = items.stream()
            .collect(Collectors.toMap(Item::getId, Function.identity(), (a, b) -> a));

        if (itemMap.size() != itemIds.size()) {
            throw new ServiceException("存在无效的规格型号，请刷新后重试");
        }

        // 查询品牌名称和物品分类名称，用于二维码标签展示
        List<Long> brandIds = items.stream()
            .map(Item::getItemBrand)
            .filter(Objects::nonNull)
            .distinct()
            .collect(Collectors.toList());
        Map<Long, String> brandNameMap = brandIds.isEmpty()
            ? java.util.Collections.emptyMap()
            : itemBrandMapper.selectBatchIds(brandIds).stream()
                .collect(Collectors.toMap(ItemBrand::getId, ItemBrand::getBrandName, (a, b) -> a));

        List<Long> categoryIds = items.stream()
            .map(this::parseCategoryId)
            .filter(Objects::nonNull)
            .distinct()
            .collect(Collectors.toList());
        Map<Long, String> categoryNameMap = categoryIds.isEmpty()
            ? java.util.Collections.emptyMap()
            : itemCategoryMapper.selectBatchIds(categoryIds).stream()
                .collect(Collectors.toMap(ItemCategory::getId, ItemCategory::getCategoryName, (a, b) -> a));

        String batchNo = "QR" + DateUtil.format(new Date(), "yyyyMMddHHmmss") + IdUtil.getSnowflakeNextIdStr().substring(8);
        Date expireTime = DateUtil.offsetDay(new Date(), validDays);
        List<ItemSkuQrPre> records = new ArrayList<>(total);

        for (ItemSkuQrPreGenerateLineBo line : bo.getItems()) {
            Item item = itemMap.get(line.getItemId());
            for (int i = 0; i < line.getQuantity(); i++) {
                ItemSkuQrPre record = new ItemSkuQrPre();
                record.setBatchNo(batchNo);
                record.setPreCode(PRE_CODE_PREFIX + IdUtil.getSnowflakeNextIdStr());
                record.setItemId(item.getId());
                record.setItemCode(item.getItemCode());
                record.setItemName(item.getItemName());
                record.setStatus(STATUS_UNUSED);
                record.setExpireTime(expireTime);
                record.setRemark(StrUtil.trimToNull(bo.getRemark()));
                records.add(record);
            }
        }

        saveBatch(records);

        // 填充品牌名称和分类名称到 VO
        ItemSkuQrPreGenerateVo result = new ItemSkuQrPreGenerateVo();
        result.setBatchNo(batchNo);
        result.setTotal(total);
        result.setValidDays(validDays);
        List<ItemSkuQrPreVo> voList = MapstructUtils.convert(records, ItemSkuQrPreVo.class);
        for (int i = 0; i < records.size(); i++) {
            Item item = itemMap.get(records.get(i).getItemId());
            if (item != null) {
                voList.get(i).setBrandName(brandNameMap.get(item.getItemBrand()));
                voList.get(i).setCategoryName(categoryNameMap.get(parseCategoryId(item)));
            }
        }
        result.setRecords(voList);
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public int cancelBatch(String batchNo) {
        if (StrUtil.isBlank(batchNo)) {
            throw new ServiceException("批次号不能为空");
        }
        LambdaUpdateWrapper<ItemSkuQrPre> luw = Wrappers.lambdaUpdate();
        luw.eq(ItemSkuQrPre::getBatchNo, batchNo);
        luw.eq(ItemSkuQrPre::getStatus, STATUS_UNUSED);
        luw.set(ItemSkuQrPre::getStatus, STATUS_CANCELLED);
        return itemSkuQrPreMapper.update(null, luw);
    }

    @Transactional(rollbackFor = Exception.class)
    public int markExpired() {
        LambdaUpdateWrapper<ItemSkuQrPre> luw = Wrappers.lambdaUpdate();
        luw.eq(ItemSkuQrPre::getStatus, STATUS_UNUSED);
        luw.lt(ItemSkuQrPre::getExpireTime, new Date());
        luw.set(ItemSkuQrPre::getStatus, STATUS_EXPIRED);
        return itemSkuQrPreMapper.update(null, luw);
    }

    @Transactional(rollbackFor = Exception.class)
    public int cleanHistory(Integer retentionDays) {
        int days = retentionDays == null ? 180 : retentionDays;
        if (days < 30) {
            throw new ServiceException("历史保留天数不能小于30天");
        }
        LambdaQueryWrapper<ItemSkuQrPre> lqw = Wrappers.lambdaQuery();
        lqw.in(ItemSkuQrPre::getStatus, STATUS_USED, STATUS_CANCELLED, STATUS_EXPIRED);
        lqw.lt(ItemSkuQrPre::getCreateTime, LocalDateTime.now().minusDays(days));
        return itemSkuQrPreMapper.delete(lqw);
    }

    @Transactional(rollbackFor = Exception.class)
    public void consumeIfAvailable(String preCode, Long itemId, Long skuId) {
        if (StrUtil.isBlank(preCode)) {
            return;
        }

        ItemSkuQrPre record = findByPreCode(preCode);
        if (record == null) {
            if (isPreGeneratedCode(preCode)) {
                throw new ServiceException("二维码预生成码不存在", HttpStatus.CONFLICT);
            }
            return;
        }

        refreshExpiredStatus(record);
        if (!Objects.equals(record.getStatus(), STATUS_UNUSED)) {
            throw new ServiceException("二维码已使用、已作废或已过期", HttpStatus.CONFLICT);
        }
        if (record.getExpireTime() != null && record.getExpireTime().before(new Date())) {
            throw new ServiceException("二维码已过期", HttpStatus.CONFLICT);
        }
        if (itemId != null && record.getItemId() != null && !Objects.equals(record.getItemId(), itemId)) {
            throw new ServiceException("扫码规格型号与二维码预生成规格型号不一致", HttpStatus.CONFLICT);
        }

        LambdaUpdateWrapper<ItemSkuQrPre> luw = Wrappers.lambdaUpdate();
        luw.eq(ItemSkuQrPre::getId, record.getId());
        luw.eq(ItemSkuQrPre::getStatus, STATUS_UNUSED);
        luw.set(ItemSkuQrPre::getStatus, STATUS_USED);
        luw.set(ItemSkuQrPre::getUsedSkuId, skuId);
        luw.set(ItemSkuQrPre::getUsedTime, new Date());

        if (itemSkuQrPreMapper.update(null, luw) <= 0) {
            throw new ServiceException("二维码状态已变化，请刷新后重试", HttpStatus.CONFLICT);
        }
    }

    private LambdaQueryWrapper<ItemSkuQrPre> buildQueryWrapper(ItemSkuQrPreBo bo) {
        LambdaQueryWrapper<ItemSkuQrPre> lqw = Wrappers.lambdaQuery();
        if (bo == null) {
            return lqw.orderByDesc(ItemSkuQrPre::getId);
        }
        lqw.eq(StrUtil.isNotBlank(bo.getBatchNo()), ItemSkuQrPre::getBatchNo, bo.getBatchNo());
        lqw.eq(StrUtil.isNotBlank(bo.getPreCode()), ItemSkuQrPre::getPreCode, bo.getPreCode());
        lqw.eq(bo.getItemId() != null, ItemSkuQrPre::getItemId, bo.getItemId());
        lqw.like(StrUtil.isNotBlank(bo.getItemCode()), ItemSkuQrPre::getItemCode, bo.getItemCode());
        lqw.like(StrUtil.isNotBlank(bo.getItemName()), ItemSkuQrPre::getItemName, bo.getItemName());
        lqw.eq(bo.getStatus() != null, ItemSkuQrPre::getStatus, bo.getStatus());
        lqw.orderByDesc(ItemSkuQrPre::getId);
        return lqw;
    }

    private ItemSkuQrPre findByPreCode(String preCode) {
        String code = StrUtil.trimToNull(preCode);
        if (code == null) {
            return null;
        }
        LambdaQueryWrapper<ItemSkuQrPre> lqw = Wrappers.lambdaQuery();
        lqw.eq(ItemSkuQrPre::getPreCode, code);
        lqw.last("limit 1");
        return itemSkuQrPreMapper.selectOne(lqw);
    }

    private boolean isPreGeneratedCode(String preCode) {
        return StrUtil.startWithIgnoreCase(preCode, PRE_CODE_PREFIX)
            || StrUtil.startWithIgnoreCase(preCode, LEGACY_PRE_CODE_PREFIX);
    }

    private Long parseCategoryId(Item item) {
        if (item == null || StrUtil.isBlank(item.getItemCategory())) {
            return null;
        }
        try {
            return Long.valueOf(item.getItemCategory());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void refreshExpiredStatus(ItemSkuQrPre record) {
        if (record == null || !Objects.equals(record.getStatus(), STATUS_UNUSED)) {
            return;
        }
        if (record.getExpireTime() != null && record.getExpireTime().before(new Date())) {
            LambdaUpdateWrapper<ItemSkuQrPre> luw = Wrappers.lambdaUpdate();
            luw.eq(ItemSkuQrPre::getId, record.getId());
            luw.eq(ItemSkuQrPre::getStatus, STATUS_UNUSED);
            luw.set(ItemSkuQrPre::getStatus, STATUS_EXPIRED);
            itemSkuQrPreMapper.update(null, luw);
            record.setStatus(STATUS_EXPIRED);
        }
    }
}
