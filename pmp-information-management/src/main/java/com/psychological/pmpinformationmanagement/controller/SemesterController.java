package com.psychological.pmpinformationmanagement.controller;

import com.psychological.common.api.dto.CurrentSemesterWeekDTO;
import com.psychological.common.api.dto.SemesterDTO;
import com.psychological.common.api.dto.SemesterWeeksDTO;
import com.psychological.common.api.req.SemesterQueryRequest;
import com.psychological.pmpinformationmanagement.service.ISemesterService;
import com.psychological.pmpinformationmanagement.service.ISemesterWeeksService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * <p>
 * 学期信息表 前端控制器
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-06-17
 */
@RestController
@RequestMapping("/semester")
@RequiredArgsConstructor
@Tag(name = "学期信息管理")
public class SemesterController {

    private final ISemesterService semesterService;
    private final ISemesterWeeksService semesterWeeksService;

    @GetMapping("/query")
    @Operation(summary = "查询学期列表")
    public List<SemesterDTO> querySemesters(@RequestBody SemesterQueryRequest request) {
        return semesterService.querySemesters(request.getDurationSemester(), request.getSemesterPoint());
    }

    @GetMapping("/current")
    @Operation(summary = "获取当前时间点所在的学期和周信息")
    public CurrentSemesterWeekDTO getCurrentSemesterWeek(
            @Parameter(description = "时间点", required = true)
            @RequestParam("datePoint") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate datePoint) {
        return semesterService.getCurrentSemesterWeek(datePoint);
    }

    @GetMapping("/weeks/query")
    @Operation(summary = "根据学期ID查询周次列表")
    public List<SemesterWeeksDTO> queryBySemesterId(
            @Parameter(description = "学期ID", required = true) @RequestParam("semesterId") Long semesterId,
            @Parameter(description = "是否升序（默认false降序）") @RequestParam(value = "ascending", required = false, defaultValue = "false") Boolean ascending) {
        return semesterWeeksService.queryBySemesterId(semesterId, ascending);
    }
    

    @PostMapping("/query-by-ids")
    @Operation(summary = "根据ID集合查询学期信息")
    public List<SemesterDTO> queryByIds(@RequestBody List<Long> ids) {
        return semesterService.queryByIds(ids);
    }
}
