package com.psychological.pmpinformationmanagement.controller;

import com.psychological.common.api.dto.SemesterWeeksDTO;
import com.psychological.common.api.dto.SemesterWeeksFullInfoDTO;
import com.psychological.pmpinformationmanagement.domain.vo.WeekNumberVO;
import com.psychological.pmpinformationmanagement.domain.vo.WeekListVO;
import com.psychological.pmpinformationmanagement.service.ISemesterWeeksService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * <p>
 * 学期周次明细表 前端控制器
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-06-17
 */
@RestController
@RequestMapping("/semester-weeks")
@RequiredArgsConstructor
@Tag(name = "学期周次管理")
public class SemesterWeeksController {

    private final ISemesterWeeksService semesterWeeksService;

    @PostMapping("/query-by-ids")
    @Operation(summary = "根据ID集合查询周次列表（包含完整学期信息）")
    public List<SemesterWeeksFullInfoDTO> queryByIds(
            @Parameter(description = "周次ID集合", required = true)
            @RequestBody List<Long> ids) {
        return semesterWeeksService.queryByIds(ids);
    }

    @GetMapping("/query-by-range")
    @Operation(summary = "根据学期ID和周数区间查询周次列表")
    public List<SemesterWeeksDTO> queryBySemesterIdAndWeekNumberRange(
            @Parameter(description = "学期ID", required = true)
            @RequestParam("semesterId") Long semesterId,
            @Parameter(description = "开始周数", required = true)
            @RequestParam("start") Integer start,
            @Parameter(description = "结束周数", required = true)
            @RequestParam("end") Integer end) {
        return semesterWeeksService.queryBySemesterIdAndWeekNumberRange(semesterId, start, end);
    }

    @GetMapping("/query-by-semester/{semesterId}")
    @Operation(summary = "根据学期ID查询所有周次列表（精简版）")
    public List<WeekNumberVO> queryBySemesterId(
            @Parameter(description = "学期ID", required = true)
            @PathVariable("semesterId") Long semesterId) {
        List<SemesterWeeksDTO> weeksList = semesterWeeksService.queryBySemesterId(semesterId, false);
        return weeksList.stream()
                .map(dto -> {
                    WeekNumberVO vo = new WeekNumberVO();
                    vo.setId(dto.getId());
                    vo.setWeekNumber(dto.getWeekNumber());
                    vo.setWeekStartDate(dto.getWeekStartDate() != null ? dto.getWeekStartDate().toString() : null);
                    vo.setWeekEndDate(dto.getWeekEndDate() != null ? dto.getWeekEndDate().toString() : null);
                    return vo;
                })
                .toList();
    }

    @GetMapping("/query-by-semester-with-default/{semesterId}")
    @Operation(summary = "根据学期ID查询所有周次列表（包含默认周）")
    public WeekListVO queryBySemesterIdWithDefault(
            @Parameter(description = "学期ID", required = true)
            @PathVariable("semesterId") Long semesterId) {
        List<SemesterWeeksDTO> weeksList = semesterWeeksService.queryBySemesterId(semesterId, false);
        
        if (weeksList.isEmpty()) {
            return new WeekListVO(List.of(), null);
        }

        // 计算默认周ID：当前时间所在周或最后一周
        LocalDate now = LocalDate.now();
        Long defaultWeekId = weeksList.stream()
                .filter(w -> !now.isBefore(w.getWeekStartDate()) && !now.isAfter(w.getWeekEndDate()))
                .findFirst()
                .map(SemesterWeeksDTO::getId)
                .orElse(weeksList.get(weeksList.size() - 1).getId());

        // 转换为VO列表
        List<WeekNumberVO> weekVOList = weeksList.stream()
                .map(dto -> {
                    WeekNumberVO vo = new WeekNumberVO();
                    vo.setId(dto.getId());
                    vo.setWeekNumber(dto.getWeekNumber());
                    vo.setWeekStartDate(dto.getWeekStartDate() != null ? dto.getWeekStartDate().toString() : null);
                    vo.setWeekEndDate(dto.getWeekEndDate() != null ? dto.getWeekEndDate().toString() : null);
                    return vo;
                })
                .toList();

        return new WeekListVO(weekVOList, defaultWeekId);
    }
}
