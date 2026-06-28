package com.psychological.pmpkeyobjecttracking.controller;

import com.psychological.pmpkeyobjecttracking.domain.req.AddWeeklyReportRequest;
import com.psychological.pmpkeyobjecttracking.domain.req.QueryWeeklyReportRequest;
import com.psychological.pmpkeyobjecttracking.domain.req.UpdateWeeklyReportRequest;
import com.psychological.pmpkeyobjecttracking.domain.vo.WeeklyReportVO;
import com.psychological.pmpkeyobjecttracking.service.IWeeklyReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 周报表 前端控制器
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-06-22
 */
@Tag(name = "周报表管理")
@RestController
@RequestMapping("/weekly-report")
@RequiredArgsConstructor
public class WeeklyReportController {

    private final IWeeklyReportService weeklyReportService;

    @Operation(summary = "添加周报表")
    @PostMapping
    public Long addWeeklyReport(@RequestBody AddWeeklyReportRequest request) {
        return weeklyReportService.addWeeklyReport(request);
    }

    @Operation(summary = "更新周报表")
    @PutMapping
    public void updateWeeklyReport(@RequestBody UpdateWeeklyReportRequest request) {
        weeklyReportService.updateWeeklyReport(request);
    }

    @Operation(summary = "根据重点关注附加信息ID和周次ID列表查询周报表")
    @PostMapping("/query")
    public List<WeeklyReportVO> queryByWeekIds(@Valid @RequestBody QueryWeeklyReportRequest request) {
        return weeklyReportService.queryByWeekIds(request.getWeekIds(), request.getAddInfoId());
    }

    
}
