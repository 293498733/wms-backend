package com.ruoyi.wms.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.MapstructUtils;
import com.ruoyi.common.mybatis.core.page.PageQuery;
import com.ruoyi.common.mybatis.core.page.TableDataInfo;
import com.ruoyi.wms.domain.bo.ItemBo;
import com.ruoyi.wms.domain.bo.ItemSkuBo;
import com.ruoyi.wms.domain.entity.Item;
import com.ruoyi.wms.domain.entity.ItemCategory;
import com.ruoyi.wms.domain.vo.ItemCategoryVo;
import com.ruoyi.wms.domain.vo.ItemSkuVo;
import com.ruoyi.wms.domain.vo.ItemVo;
import com.ruoyi.wms.mapper.ItemCategoryMapper;
import com.ruoyi.wms.mapper.ItemMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.Charset;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
@Log4j2
public class ItemService {

    private final ItemMapper itemMapper;
    private final ItemSkuService itemSkuService;
    private final ItemCategoryMapper itemCategoryMapper;

    private static final Charset GBK_CHARSET = Charset.forName("GBK");
    private static final int[] PINYIN_AREA_CODES = {
        1601, 1637, 1833, 2078, 2274, 2302, 2433, 2594, 2787, 3106, 3212, 3472,
        3635, 3722, 3730, 3858, 4027, 4086, 4390, 4558, 4684, 4925, 5249, 5590
    };
    private static final char[] PINYIN_INITIALS = {
        'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'J', 'K', 'L', 'M',
        'N', 'O', 'P', 'Q', 'R', 'S', 'T', 'W', 'X', 'Y', 'Z'
    };

    /**
     * 查询物料
     */
    public ItemVo queryById(Long id) {
        return itemMapper.selectVoById(id);
    }

    /**
     * 查询物料
     *
     * @param itemIds ids
     */
    public List<ItemVo> queryById(List<Long> itemIds) {
        if (CollUtil.isEmpty(itemIds)) {
            return CollUtil.newArrayList();
        }
        LambdaQueryWrapper<Item> lambdaQueryWrapper = Wrappers.lambdaQuery();
        lambdaQueryWrapper.in(Item::getId, itemIds);
        List<ItemVo> list = itemMapper.selectVoList(lambdaQueryWrapper);
        fillItemCategoryInfo(list);
        fillGoodsCount(list);
        return list;
    }

    /**
     * 查询物料列表
     */
    public TableDataInfo<ItemVo> queryPageList(ItemBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<Item> lqw = buildQueryWrapper(bo);
        Page<ItemVo> result = itemMapper.selectVoPage(pageQuery.build(), lqw);
        List<ItemVo> itemVoList = result.getRecords();

        fillItemCategoryInfo(itemVoList);
        fillGoodsCount(itemVoList);

        return TableDataInfo.build(result);
    }

    /**
     * 查询物料列表
     */
    public List<ItemVo> queryList(ItemBo bo) {
        LambdaQueryWrapper<Item> lqw = buildQueryWrapper(bo);
        List<ItemVo> list = itemMapper.selectVoList(lqw);
        fillItemCategoryInfo(list);
        fillGoodsCount(list);
        return list;
    }

    private LambdaQueryWrapper<Item> buildQueryWrapper(ItemBo bo) {
        LambdaQueryWrapper<Item> lqw = Wrappers.lambdaQuery();
        lqw.eq(StrUtil.isNotBlank(bo.getItemCode()), Item::getItemCode, bo.getItemCode());
        // 主键集合
        lqw.in(!CollUtil.isEmpty(bo.getIds()), Item::getId, bo.getIds());
        lqw.like(StrUtil.isNotBlank(bo.getItemName()), Item::getItemName, bo.getItemName());

        if (!StrUtil.isBlank(bo.getItemCategory())) {
            Long parentId = Long.valueOf(bo.getItemCategory());
            List<Long> subIdList = this.buildSubItemCategoryIdList(parentId);
            subIdList.add(Long.valueOf(bo.getItemCategory()));
            lqw.in(Item::getItemCategory, subIdList);
        }

        lqw.eq(StrUtil.isNotBlank(bo.getUnit()), Item::getUnit, bo.getUnit());

        // 新增：品牌查询，保持入参不变，只是补能力
        lqw.eq(bo.getItemBrand() != null, Item::getItemBrand, bo.getItemBrand());

        // 新增：按最新倒序，更符合后台使用习惯
        lqw.orderByDesc(Item::getId);

        return lqw;
    }

    private List<Long> buildSubItemCategoryIdList(Long parentId) {
        LambdaQueryWrapper<ItemCategory> itemTypeWrapper = new LambdaQueryWrapper<>();
        itemTypeWrapper.eq(ItemCategory::getParentId, parentId);
        return itemCategoryMapper.selectList(itemTypeWrapper)
            .stream()
            .map(ItemCategory::getId)
            .collect(Collectors.toList());
    }

    /**
     * 抽取出来，避免 queryPageList / queryList / queryById(List) 重复写
     */
    private void fillItemCategoryInfo(List<ItemVo> itemVoList) {
        if (CollUtil.isEmpty(itemVoList)) {
            return;
        }

        LambdaQueryWrapper<ItemCategory> itemTypeWrapper = new LambdaQueryWrapper<>();
        itemTypeWrapper.in(
            ItemCategory::getId,
            itemVoList.stream()
                .map(ItemVo::getItemCategory)
                .filter(StrUtil::isNotBlank)
                .map(Long::valueOf)
                .collect(Collectors.toSet())
        );

        Map<Long, ItemCategoryVo> itemCategoryVoMap = itemCategoryMapper.selectVoList(itemTypeWrapper)
            .stream()
            .collect(Collectors.toMap(ItemCategoryVo::getId, Function.identity()));

        itemVoList.forEach(itemVo -> {
            if (StrUtil.isNotBlank(itemVo.getItemCategory())) {
                itemVo.setItemCategoryInfo(itemCategoryVoMap.get(Long.valueOf(itemVo.getItemCategory())));
            }
        });
    }

    /**
     * 新增：给规格型号补商品数量
     */
    private void fillGoodsCount(List<ItemVo> itemVoList) {
        if (CollUtil.isEmpty(itemVoList)) {
            return;
        }
        List<Long> itemIds = itemVoList.stream().map(ItemVo::getId).toList();
        Map<Long, Long> goodsCountMap = itemSkuService.countByItemIds(itemIds);
        itemVoList.forEach(itemVo ->
            itemVo.setGoodsCount(goodsCountMap.getOrDefault(itemVo.getId(), 0L))
        );
    }

    /**
     * 新增物料
     *
     * @param bo
     */
    @Transactional
    public void insertByForm(ItemBo bo) {
        bo.setItemCode(generateItemCode(bo.getItemCategory()));
        validateBoBeforeSave(bo);
        Item item = MapstructUtils.convert(bo, Item.class);
        itemMapper.insert(item);

        // 保持原有入参和原有能力：仍然兼容同时保存商品列表
        if (CollUtil.isNotEmpty(bo.getSku())) {
            itemSkuService.setItemId(bo.getSku(), item.getId());
            itemSkuService.saveOrUpdateBatchByBo(bo.getSku());
        }
    }

    /**
     * 修改物料
     *
     * @param bo
     */
    @Transactional
    public void updateByForm(ItemBo bo) {
        Item oldItem = itemMapper.selectById(bo.getId());
        Assert.notNull(oldItem, "规格型号不存在");
        bo.setItemCode(StrUtil.isBlank(oldItem.getItemCode())
            ? generateItemCode(bo.getItemCategory())
            : oldItem.getItemCode());
        validateBoBeforeSave(bo);
        itemMapper.updateById(MapstructUtils.convert(bo, Item.class));

        // 保持原有入参和原有能力：仍然兼容同时保存商品列表
        if (CollUtil.isNotEmpty(bo.getSku())) {
            itemSkuService.setItemId(bo.getSku(), bo.getId());
            itemSkuService.saveOrUpdateBatchByBo(bo.getSku());
        }
    }

    private String generateItemCode(String itemCategoryId) {
        Long categoryId = parseItemCategoryId(itemCategoryId);
        ItemCategory category = itemCategoryMapper.selectById(categoryId);
        Assert.notNull(category, "物品分类不存在");

        String categoryMnemonic = buildCategoryMnemonic(category);
        String categoryPart = buildCategoryPart(categoryId);
        for (int i = 0; i < 5; i++) {
            String uniquePart = buildUniquePart();
            String itemCode = "IM-" + categoryMnemonic + "-" + categoryPart + "-" + uniquePart;
            LambdaQueryWrapper<Item> wrapper = Wrappers.lambdaQuery();
            wrapper.eq(Item::getItemCode, itemCode);
            if (itemMapper.selectCount(wrapper) == 0) {
                return itemCode;
            }
        }
        throw new ServiceException("规格型号编号生成失败，请重试");
    }

    private Long parseItemCategoryId(String itemCategoryId) {
        if (StrUtil.isBlank(itemCategoryId)) {
            throw new ServiceException("物品分类不能为空");
        }
        try {
            return Long.valueOf(itemCategoryId);
        } catch (NumberFormatException e) {
            throw new ServiceException("物品分类不正确");
        }
    }

    private String buildCategoryMnemonic(ItemCategory category) {
        String categoryName = category == null ? null : category.getCategoryName();
        StringBuilder mnemonic = new StringBuilder();
        if (StrUtil.isNotBlank(categoryName)) {
            for (int i = 0; i < categoryName.length() && mnemonic.length() < 4; i++) {
                char ch = categoryName.charAt(i);
                if (isAsciiLetterOrDigit(ch)) {
                    mnemonic.append(Character.toUpperCase(ch));
                    continue;
                }
                Character initial = resolveChineseInitial(ch);
                if (initial != null) {
                    mnemonic.append(initial);
                }
            }
        }
        if (mnemonic.length() == 0 && category != null && category.getId() != null) {
            mnemonic.append(Long.toString(category.getId(), 36).toUpperCase());
        }
        return mnemonic.length() == 0 ? "CAT" : mnemonic.toString();
    }

    private String buildCategoryPart(Long categoryId) {
        String categoryCode = Long.toString(categoryId, 36).toUpperCase();
        return categoryCode.length() > 2
            ? categoryCode.substring(categoryCode.length() - 2)
            : categoryCode;
    }

    private boolean isAsciiLetterOrDigit(char ch) {
        return (ch >= 'A' && ch <= 'Z')
            || (ch >= 'a' && ch <= 'z')
            || (ch >= '0' && ch <= '9');
    }

    private Character resolveChineseInitial(char ch) {
        byte[] bytes = String.valueOf(ch).getBytes(GBK_CHARSET);
        if (bytes.length < 2) {
            return null;
        }
        int areaCode = ((bytes[0] & 0xff) - 160) * 100 + ((bytes[1] & 0xff) - 160);
        for (int i = 0; i < PINYIN_INITIALS.length; i++) {
            if (areaCode >= PINYIN_AREA_CODES[i] && areaCode < PINYIN_AREA_CODES[i + 1]) {
                return PINYIN_INITIALS[i];
            }
        }
        return null;
    }

    private String buildUniquePart() {
        String snowflakeCode = Long.toString(IdUtil.getSnowflakeNextId(), 36).toUpperCase();
        return snowflakeCode.length() > 8
            ? snowflakeCode.substring(snowflakeCode.length() - 8)
            : snowflakeCode;
    }

    /**
     * 保存前的数据校验
     */
    private void validateBoBeforeSave(ItemBo itemBo) {
        validateItemName(itemBo);

        // 保持原有逻辑，但避免空指针
        if (CollUtil.isNotEmpty(itemBo.getSku())) {
            validateItemSkuName(itemBo.getSku());
        }
    }

    private void validateItemName(ItemBo item) {
        LambdaQueryWrapper<Item> nameWrapper = Wrappers.lambdaQuery();
        nameWrapper.eq(Item::getItemName, item.getItemName());
        nameWrapper.ne(item.getId() != null, Item::getId, item.getId());
        Assert.isTrue(itemMapper.selectCount(nameWrapper) == 0, "规格型号名称重复");

        if (StrUtil.isNotBlank(item.getItemCode())) {
            LambdaQueryWrapper<Item> codeWrapper = Wrappers.lambdaQuery();
            codeWrapper.eq(Item::getItemCode, item.getItemCode());
            codeWrapper.ne(item.getId() != null, Item::getId, item.getId());
            Assert.isTrue(itemMapper.selectCount(codeWrapper) == 0, "编号重复");
        }
    }

    private void validateItemSkuName(List<ItemSkuBo> skuVoList) {
        Assert.isTrue(
            skuVoList.stream().map(ItemSkuBo::getSkuName).distinct().count() == skuVoList.size(),
            "商品规格重复"
        );
        Assert.isTrue(
            skuVoList.stream().map(ItemSkuBo::getSkuCode).distinct().count() == skuVoList.size(),
            "编码重复"
        );
    }

    /**
     * 批量删除物料
     */
    @Transactional
    public void deleteById(Long id) {
        List<Long> skuIds = itemSkuService.queryByItemId(id).stream().map(ItemSkuVo::getId).toList();
        itemMapper.deleteById(id);
        itemSkuService.deleteByIds(skuIds);
    }
}
