package com.psychological.pmpinformationmanagement.service;

import com.psychological.common.api.dto.SemesterWeeksDTO;
import com.psychological.common.api.dto.SemesterWeeksFullInfoDTO;
import com.psychological.pmpinformationmanagement.domain.po.SemesterWeeks;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 学期周次明细表 服务类
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-06-17
 */
public interface ISemesterWeeksService extends IService<SemesterWeeks> {

    /**
     * 根据学期ID查询周次列表
     * @param semesterId 学期ID
     * @param ascending 是否升序（默认false降序）
     * @return 周次DTO列表
     */
    List<SemesterWeeksDTO> queryBySemesterId(Long semesterId, Boolean ascending);

    /**
     * 根据ID集合查询周次列表（包含完整学期信息）
     * @param ids 周次ID集合
     * @return 周次完整信息DTO列表
     */
    List<SemesterWeeksFullInfoDTO> queryByIds(List<Long> ids);

    /**
     * 根据学期ID和周数区间查询周次列表
     * @param semesterId 学期ID
     * @param start 开始周数
     * @param end 结束周数
     * @return 周次DTO列表
     */
    List<SemesterWeeksDTO> queryBySemesterIdAndWeekNumberRange(Long semesterId, Integer start, Integer end);
}
