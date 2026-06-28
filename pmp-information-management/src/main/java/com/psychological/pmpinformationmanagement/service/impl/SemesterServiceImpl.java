package com.psychological.pmpinformationmanagement.service.impl;

import com.psychological.common.api.dto.CurrentSemesterWeekDTO;
import com.psychological.common.api.dto.SemesterDTO;
import com.psychological.pmpinformationmanagement.domain.po.Semester;
import com.psychological.pmpinformationmanagement.domain.po.SemesterWeeks;
import com.psychological.pmpinformationmanagement.mapper.SemesterMapper;
import com.psychological.pmpinformationmanagement.mapper.SemesterWeeksMapper;
import com.psychological.pmpinformationmanagement.service.ISemesterService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 学期信息表 服务实现类
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-06-17
 */
@Service
@RequiredArgsConstructor
public class SemesterServiceImpl extends ServiceImpl<SemesterMapper, Semester> implements ISemesterService {

    private final SemesterWeeksMapper semesterWeeksMapper;

    @Override
    public List<SemesterDTO> querySemesters(Integer durationSemester, LocalDate semesterPoint) {
        // 查询所有学期
        List<Semester> allSemesters = list(new LambdaQueryWrapper<Semester>()
                .orderByAsc(Semester::getStartTime));

        // 找到时间锚点所在的学期索引
        int startIndex = 0;
        for (int i = 0; i < allSemesters.size(); i++) {
            Semester semester = allSemesters.get(i);
            if (!semesterPoint.isBefore(semester.getStartTime()) && !semesterPoint.isAfter(semester.getEndTime())) {
                startIndex = i;
                break;
            }
        }

        // 截取从锚点学期开始的指定数量学期
        int endIndex = Math.min(startIndex + durationSemester, allSemesters.size());
        List<Semester> resultSemesters = allSemesters.subList(startIndex, endIndex);

        // 转换为DTO
        return resultSemesters.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public CurrentSemesterWeekDTO getCurrentSemesterWeek(LocalDate datePoint) {
        CurrentSemesterWeekDTO dto = new CurrentSemesterWeekDTO();

        // 查找时间点所在的学期
        Semester semester = lambdaQuery()
                .le(Semester::getStartTime, datePoint)
                .ge(Semester::getEndTime, datePoint)
                .one();

        if (semester == null) {
            return dto;
        }

        // 填充学期信息
        dto.setSemesterId(semester.getId());
        dto.setSemesterName(semester.getSemesterName());
        dto.setSemesterStartTime(semester.getStartTime());
        dto.setSemesterEndTime(semester.getEndTime());
        dto.setSemesterTotalWeeks(semester.getTotalWeeks());

        // 计算当前为学期的第几周
        long daysSinceStart = ChronoUnit.DAYS.between(semester.getStartTime(), datePoint);
        int currentWeekOfSemester = (int) (daysSinceStart / 7) + 1;
        dto.setCurrentWeekOfSemester(currentWeekOfSemester);

        // 查找对应的周次
        SemesterWeeks week = semesterWeeksMapper.selectOne(
                new LambdaQueryWrapper<SemesterWeeks>()
                        .eq(SemesterWeeks::getSemesterId, semester.getId())
                        .le(SemesterWeeks::getWeekStartDate, datePoint)
                        .ge(SemesterWeeks::getWeekEndDate, datePoint)
        );

        if (week != null) {
            dto.setWeekId(week.getId());
            dto.setWeekNumber(week.getWeekNumber());
            dto.setWeekStartDate(week.getWeekStartDate());
            dto.setWeekEndDate(week.getWeekEndDate());
        }

        return dto;
    }

    @Override
    public List<SemesterDTO> queryByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }

        List<Semester> semesters = list(new LambdaQueryWrapper<Semester>()
                .in(Semester::getId, ids));

        return semesters.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private SemesterDTO convertToDTO(Semester po) {
        SemesterDTO dto = new SemesterDTO();
        dto.setId(po.getId());
        dto.setSemesterName(po.getSemesterName());
        dto.setStartTime(po.getStartTime());
        dto.setEndTime(po.getEndTime());
        dto.setTotalWeeks(po.getTotalWeeks());
        return dto;
    }
}
