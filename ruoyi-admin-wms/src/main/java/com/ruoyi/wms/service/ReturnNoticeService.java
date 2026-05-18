package com.ruoyi.wms.service;

import com.ruoyi.common.mybatis.core.page.PageQuery;
import com.ruoyi.common.mybatis.core.page.TableDataInfo;
import com.ruoyi.wms.domain.bo.ReturnNoticeBo;
import com.ruoyi.wms.domain.vo.ReturnNoticeVo;

import java.util.Collection;

/**
 * 返回通知单Service接口
 *
 * @author zcc
 * @date 2026-05-11
 */
public interface ReturnNoticeService {

    /**
     * 查询返回通知单
     */
    ReturnNoticeVo queryById(Long id);

    /**
     * 查询返回通知单列表
     */
    TableDataInfo<ReturnNoticeVo> queryPageList(ReturnNoticeBo bo, PageQuery pageQuery);

    /**
     * 新增返回通知单（保存草稿）
     */
    Long insertByBo(ReturnNoticeBo bo);

    /**
     * 修改返回通知单（编辑草稿）
     */
    void updateByBo(ReturnNoticeBo bo);

    /**
     * 提交返回通知单
     */
    void submit(ReturnNoticeBo bo);

    /**
     * 确认出库
     */
    void confirm(Long id);

    /**
     * 作废返回通知单
     */
    void voidById(Long id);

    /**
     * 删除返回通知单（草稿）
     */
    void deleteByIds(Collection<Long> ids);

}
