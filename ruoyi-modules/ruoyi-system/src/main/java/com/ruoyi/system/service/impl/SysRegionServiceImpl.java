package com.ruoyi.system.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.system.domain.entity.SysRegion;
import com.ruoyi.system.domain.vo.SysRegionVo;
import com.ruoyi.system.mapper.SysRegionMapper;
import com.ruoyi.system.service.SysRegionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class SysRegionServiceImpl implements SysRegionService {

    private final SysRegionMapper regionMapper;

    /**
     * 查询省级列表（包含普通省份、自治区、直辖市）
     */
    @Override
    public List<SysRegionVo> selectProvinceList() {
        LambdaQueryWrapper<SysRegion> lqw = new LambdaQueryWrapper<>();
        lqw.eq(SysRegion::getStatus, 1)
            .eq(SysRegion::getLevel, 1)
            .orderByAsc(SysRegion::getCode);

        List<SysRegionVo> list = regionMapper.selectRegionList(lqw);
        fillMunicipalityFlag(list);
        return list;
    }

    /**
     * 根据父编码查询子级
     */
    @Override
    public List<SysRegionVo> selectByParentCode(String parentCode) {
        LambdaQueryWrapper<SysRegion> lqw = new LambdaQueryWrapper<>();
        lqw.eq(SysRegion::getStatus, 1)
            .eq(SysRegion::getParentCode, parentCode)
            .orderByAsc(SysRegion::getCode);

        List<SysRegionVo> list = regionMapper.selectRegionList(lqw);
        fillMunicipalityFlag(list);
        return list;
    }

    /**
     * 根据编码查询详情
     */
    @Override
    public SysRegionVo selectByCode(String code) {
        LambdaQueryWrapper<SysRegion> lqw = new LambdaQueryWrapper<>();
        lqw.eq(SysRegion::getCode, code)
            .eq(SysRegion::getStatus, 1)
            .last("limit 1");

        SysRegionVo vo = regionMapper.selectVoOne(lqw);
        if (ObjectUtil.isNotNull(vo)) {
            vo.setMunicipality(isMunicipality(vo));
        }
        return vo;
    }

    /**
     * 填充是否为直辖市标识
     */
    private void fillMunicipalityFlag(List<SysRegionVo> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        for (SysRegionVo vo : list) {
            vo.setMunicipality(isMunicipality(vo));
        }
    }

    /**
     * 是否为直辖市节点
     * 这里按 regionType=2 判定
     */
    private boolean isMunicipality(SysRegionVo vo) {
        if (vo == null || vo.getCode() == null) {
            return false;
        }
        return "110000".equals(vo.getCode())
            || "120000".equals(vo.getCode())
            || "310000".equals(vo.getCode())
            || "500000".equals(vo.getCode());
    }
}
