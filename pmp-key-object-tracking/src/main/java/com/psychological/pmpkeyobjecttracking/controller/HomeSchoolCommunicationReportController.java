package com.psychological.pmpkeyobjecttracking.controller;

import com.psychological.pmpkeyobjecttracking.domain.req.UpdateHomeSchoolCommunicationReportRequest;
import com.psychological.pmpkeyobjecttracking.domain.vo.HomeSchoolCommunicationReportVO;
import com.psychological.pmpkeyobjecttracking.service.IHomeSchoolCommunicationReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * 家校汇报表 前端控制器
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-06-22
 */
@RestController
@RequestMapping("/home-school-communication-report")
@RequiredArgsConstructor
@Tag(name = "家校沟通报告管理")
public class HomeSchoolCommunicationReportController {

    private final IHomeSchoolCommunicationReportService homeSchoolCommunicationReportService;

    @GetMapping("/query")
    @Operation(summary = "根据起始周次ID、结束周次ID和重点关注附加信息ID查询家校沟通报告")
    public HomeSchoolCommunicationReportVO queryByWeekIdsAndAddInfoId(
            @Parameter(description = "起始周次ID", required = true)
            @RequestParam("startWeekId") Long startWeekId,
            @Parameter(description = "结束周次ID", required = true)
            @RequestParam("endWeekId") Long endWeekId,
            @Parameter(description = "重点关注附加信息ID", required = true)
            @RequestParam("addInfoId") Long addInfoId) {
        return homeSchoolCommunicationReportService.queryByWeekIdsAndAddInfoId(startWeekId, endWeekId, addInfoId);
    }

    @PutMapping
    @Operation(summary = "更新家校沟通报告")
    public void updateHomeSchoolCommunicationReport(@RequestBody UpdateHomeSchoolCommunicationReportRequest request) {
        homeSchoolCommunicationReportService.updateHomeSchoolCommunicationReport(request);
    }
}
