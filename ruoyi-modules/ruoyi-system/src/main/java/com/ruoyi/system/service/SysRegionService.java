package com.ruoyi.system.service;

import com.ruoyi.system.domain.vo.SysRegionVo;

import java.util.List;

public interface SysRegionService {

    /**
     * 查询省级列表
     */
    List<SysRegionVo> selectProvinceList();

    /**
     * 根据父编码查询子级列表
     */
    List<SysRegionVo> selectByParentCode(String parentCode);

    /**
     * 根据编码查询详情
     */
    SysRegionVo selectByCode(String code);
}
