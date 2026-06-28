package com.psychological.pmpinformationmanagement.service.impl;

import com.psychological.common.api.dto.SemesterWeeksDTO;
import com.psychological.common.api.dto.SemesterWeeksFullInfoDTO;
import com.psychological.pmpinformationmanagement.domain.po.Semester;
import com.psychological.pmpinformationmanagement.domain.po.SemesterWeeks;
import com.psychological.pmpinformationmanagement.mapper.SemesterMapper;
import com.psychological.pmpinformationmanagement.mapper.SemesterWeeksMapper;
import com.psychological.pmpinformationmanagement.service.ISemesterWeeksService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 学期周次明细表 服务实现类
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-06-17
 */
@Service
@RequiredArgsConstructor
public class SemesterWeeksServiceImpl extends ServiceImpl<SemesterWeeksMapper, SemesterWeeks> implements ISemesterWeeksService {

    private final SemesterMapper semesterMapper;

    @Override
    public List<SemesterWeeksDTO> queryBySemesterId(Long semesterId, Boolean ascending) {
        LambdaQueryWrapper<SemesterWeeks> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SemesterWeeks::getSemesterId, semesterId);
        queryWrapper.orderByDesc(SemesterWeeks::getWeekNumber);
        if (Boolean.TRUE.equals(ascending)) {
            queryWrapper.orderByAsc(SemesterWeeks::getWeekNumber);
        }

        return list(queryWrapper).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<SemesterWeeksFullInfoDTO> queryByIds(List<Long> ids) {
        // 查询周次信息
        LambdaQueryWrapper<SemesterWeeks> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(SemesterWeeks::getId, ids);
        queryWrapper.orderByAsc(SemesterWeeks::getWeekNumber);
        List<SemesterWeeks> weeksList = list(queryWrapper);

        // 获取所有学期ID
        List<Long> semesterIds = weeksList.stream()
                .map(SemesterWeeks::getSemesterId)
                .distinct()
                .collect(Collectors.toList());

        // 批量查询学期信息
        Map<Long, Semester> semesterMap = semesterIds.stream()
                .map(semesterMapper::selectById)
                .filter(semester -> semester != null)
                .collect(Collectors.toMap(Semester::getId, semester -> semester));

        // 转换为完整信息DTO
        return weeksList.stream()
                .map(week -> convertToFullInfoDTO(week, semesterMap.get(week.getSemesterId())))
                .collect(Collectors.toList());
    }

    @Override
    public List<SemesterWeeksDTO> queryBySemesterIdAndWeekNumberRange(Long semesterId, Integer start, Integer end) {
        // 验证参数
        if (start == null || end == null) {
            throw new IllegalArgumentException("周数区间不能为空");
        }

        // 验证周数范围
        if (start < 1 || end < 1) {
            throw new IllegalArgumentException("周数必须大于0");
        }

        if (start > end) {
            throw new IllegalArgumentException("开始周数不能大于结束周数");
        }

        // 查询符合条件的周次
        LambdaQueryWrapper<SemesterWeeks> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SemesterWeeks::getSemesterId, semesterId);
        queryWrapper.ge(SemesterWeeks::getWeekNumber, start);
        queryWrapper.le(SemesterWeeks::getWeekNumber, end);
        queryWrapper.orderByAsc(SemesterWeeks::getWeekNumber);

        // 转换为DTO并返回
        return list(queryWrapper).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private SemesterWeeksDTO convertToDTO(SemesterWeeks po) {
        SemesterWeeksDTO dto = new SemesterWeeksDTO();
        dto.setId(po.getId());
        dto.setSemesterId(po.getSemesterId());
        dto.setWeekNumber(po.getWeekNumber());
        dto.setWeekStartDate(po.getWeekStartDate());
        dto.setWeekEndDate(po.getWeekEndDate());
        return dto;
    }

    private SemesterWeeksFullInfoDTO convertToFullInfoDTO(SemesterWeeks weeks, Semester semester) {
        SemesterWeeksFullInfoDTO dto = new SemesterWeeksFullInfoDTO();
        // 周次信息
        dto.setId(weeks.getId());
        dto.setSemesterId(weeks.getSemesterId());
        dto.setWeekNumber(weeks.getWeekNumber());
        dto.setWeekStartDate(weeks.getWeekStartDate());
        dto.setWeekEndDate(weeks.getWeekEndDate());

        // 学期信息
        if (semester != null) {
            dto.setSemesterName(semester.getSemesterName());
            dto.setSemesterStartTime(semester.getStartTime());
            dto.setSemesterEndTime(semester.getEndTime());
            dto.setSemesterTotalWeeks(semester.getTotalWeeks());
        }

        return dto;
    }
}
