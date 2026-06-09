package com.psychological.pmpkeyobjecttracking.controller;

import com.psychological.pmpkeyobjecttracking.domain.req.SubmitDailyReportRequest;
import com.psychological.pmpkeyobjecttracking.domain.vo.StudentEvaluationVO;
import com.psychological.pmpkeyobjecttracking.service.IReportFormService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 * 报告表 前端控制器
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-05-19
 */
@Tag(name = "评估报告管理")
@RestController
@RequestMapping("/report-form")
@RequiredArgsConstructor
public class ReportFormController {

    private final IReportFormService reportFormService;

    @Operation(summary = "获取学生评估列表")
    @GetMapping("/student/list")
    public List<StudentEvaluationVO> getStudentEvaluationList(
            @RequestParam(value = "studentNo", required = true) String studentNo,
            @RequestParam(value = "semester", required = true) String semester,
            @RequestParam(value = "week", required = true) String week) {
        return reportFormService.getStudentEvaluationList(studentNo, semester, week);
    }

    @Operation(summary = "提交每日报告")
    @PostMapping("/student/submit")
    public void submitDailyReport(@RequestBody SubmitDailyReportRequest request) {
        reportFormService.submitDailyReport(request);

    }
}

