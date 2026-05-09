package com.ruoyi.system.controller.system;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.domain.vo.SysRegionVo;
import com.ruoyi.system.service.SysRegionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 行政区划信息
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/system/region")
public class SysRegionController {

    private final SysRegionService regionService;

    /**
     * 查询省级列表
     */
    @GetMapping("/province/list")
    public R<List<SysRegionVo>> provinceList() {
        return R.ok(regionService.selectProvinceList());
    }

    /**
     * 根据父编码查询子级列表
     */
    @GetMapping("/children/{parentCode}")
    public R<List<SysRegionVo>> children(@PathVariable String parentCode) {
        return R.ok(regionService.selectByParentCode(parentCode));
    }

    /**
     * 根据编码查询详情
     */
    @GetMapping("/{code}")
    public R<SysRegionVo> getInfo(@PathVariable String code) {
        return R.ok(regionService.selectByCode(code));
    }
}
