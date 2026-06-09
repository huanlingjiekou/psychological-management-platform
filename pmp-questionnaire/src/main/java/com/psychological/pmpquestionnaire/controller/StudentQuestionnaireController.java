package com.psychological.pmpquestionnaire.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.psychological.pmpquestionnaire.domain.dto.QuePlanWithTemplateDTO;
import com.psychological.pmpquestionnaire.domain.req.StudentQuestionnaireQueryRequest;
import com.psychological.pmpquestionnaire.domain.vo.StudentQuestionnaireVO;
import com.psychological.pmpquestionnaire.service.IQuePlanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "学生问卷管理")
@RestController
@RequestMapping("/student-questionnaire")
@RequiredArgsConstructor
public class StudentQuestionnaireController {

    private final IQuePlanService quePlanService;

    @Operation(summary = "学生分页查询问卷计划列表")
    @GetMapping("/page")
    public IPage<StudentQuestionnaireVO> page(
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "size", defaultValue = "10") Integer size,
            StudentQuestionnaireQueryRequest request) {
        return quePlanService.selectStudentQuestionnairePage(new Page<>(page, size), request);
    }
}
