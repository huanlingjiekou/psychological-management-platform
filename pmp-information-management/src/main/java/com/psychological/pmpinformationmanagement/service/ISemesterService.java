package com.psychological.pmpinformationmanagement.service;

import com.psychological.common.api.dto.CurrentSemesterWeekDTO;
import com.psychological.common.api.dto.SemesterDTO;
import com.psychological.pmpinformationmanagement.domain.po.Semester;
import com.baomidou.mybatisplus.extension.service.IService;

import java.time.LocalDate;
import java.util.List;

/**
 * <p>
 * 学期信息表 服务类
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-06-17
 */
public interface ISemesterService extends IService<Semester> {

    /**
     * 根据时间锚点查询指定数量的学期
     * @param durationSemester 查询之后的几个学期
     * @param semesterPoint 学期时间锚点
     * @return 学期DTO列表
     */
    List<SemesterDTO> querySemesters(Integer durationSemester, LocalDate semesterPoint);

    /**
     * 根据时间点获取当前学期和周信息
     * @param datePoint 时间点
     * @return 学期周信息DTO
     */
    CurrentSemesterWeekDTO getCurrentSemesterWeek(LocalDate datePoint);

    /**
     * 根据ID集合查询学期信息
     * @param ids 学期ID集合
     * @return 学期DTO列表
     */
    List<SemesterDTO> queryByIds(List<Long> ids);
}
