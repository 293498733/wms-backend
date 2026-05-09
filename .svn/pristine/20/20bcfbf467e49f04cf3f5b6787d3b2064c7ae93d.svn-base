package com.ruoyi.system.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.ruoyi.common.mybatis.core.mapper.BaseMapperPlus;
import com.ruoyi.system.domain.entity.SysRegion;
import com.ruoyi.system.domain.vo.SysRegionVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SysRegionMapper extends BaseMapperPlus<SysRegion, SysRegionVo> {

    /**
     * 查询行政区划列表
     */
    List<SysRegionVo> selectRegionList(@Param(Constants.WRAPPER) Wrapper<SysRegion> queryWrapper);
}
