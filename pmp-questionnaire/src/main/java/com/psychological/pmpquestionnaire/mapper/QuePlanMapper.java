package com.psychological.pmpquestionnaire.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.psychological.pmpquestionnaire.domain.dto.QuePlanWithTemplateDTO;
import com.psychological.pmpquestionnaire.domain.po.QuePlan;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 问卷计划表 Mapper 接口
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-05-19
 */
@Mapper
public interface QuePlanMapper extends BaseMapper<QuePlan> {

    /**
     * 分页查询问卷计划并关联查询模板信息
     */
    IPage<QuePlanWithTemplateDTO> selectPageWithTemplate(
            Page<QuePlanWithTemplateDTO> page,
            @Param("planName") String planName,
            @Param("queStatus") Integer queStatus);

    /**
     * 根据计划ID查询计划及关联模板信息
     */
    QuePlanWithTemplateDTO selectById(@Param("id") Long id);

    /**
     * 根据班级ID分页查询问卷计划（只查询发布到该班级的计划）
     */
    IPage<QuePlanWithTemplateDTO> selectPageByClassId(
            Page<QuePlanWithTemplateDTO> page,
            @Param("classId") Long classId,
            @Param("templateName") String templateName);
}
