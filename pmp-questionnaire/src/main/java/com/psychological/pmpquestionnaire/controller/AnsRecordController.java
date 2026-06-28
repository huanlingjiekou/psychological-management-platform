package com.psychological.pmpquestionnaire.controller;

import com.psychological.pmpquestionnaire.domain.dto.AnsRecordDTO;
import com.psychological.pmpquestionnaire.domain.dto.QuestionAnswerDetailDTO;
import com.psychological.pmpquestionnaire.domain.req.SubmitQuestionnaireRequest;
import com.psychological.pmpquestionnaire.domain.vo.QuestionAnswerDetailVO;
import com.psychological.pmpquestionnaire.domain.vo.StudentQuestionnaireRecordVO;
import com.psychological.pmpquestionnaire.service.IAnsRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * <p>
 * 回答记录表 前端控制器
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-05-19
 */
@Tag(name = "问卷记录管理")
@RestController
@RequestMapping("/ans-record")
@RequiredArgsConstructor
public class AnsRecordController {

    private final IAnsRecordService ansRecordService;

    @Operation(summary = "获取学生问卷列表")
    @GetMapping("/student/list")
    public List<StudentQuestionnaireRecordVO> getStudentQuestionnaireList(
            @RequestParam("studentNo") String studentNo,
            @RequestParam("semester") String semester) {
        String[] parts = semester.split("-");
        int year = Integer.parseInt(parts[0]);
        int month = Integer.parseInt(parts[1]);
        
        LocalDate[] dateRange = parseSemesterToDateRange(year, month);
        
        List<AnsRecordDTO> studentQuestionnaireList = ansRecordService.getStudentQuestionnaireList(studentNo, dateRange[0], dateRange[1]);
        
        return studentQuestionnaireList.stream()
                .map(this::convertToVO)
                .toList();
    }

    @Operation(summary = "提交问卷")
    @PostMapping("/submit")
    public void submitQuestionnaire(@RequestBody SubmitQuestionnaireRequest request) {
        ansRecordService.submitQuestionnaire(request);
    }

    @Operation(summary = "获取答题详情")
    @GetMapping("/detail/{ansRecordId}")
    public QuestionAnswerDetailVO getQuestionAnswerDetail(@PathVariable("ansRecordId") Long ansRecordId) {
        QuestionAnswerDetailDTO dto = ansRecordService.getQuestionAnswerDetail(ansRecordId);
        if (dto == null) {
            return null;
        }
        return convertToDetailVO(dto);
    }

    private LocalDate[] parseSemesterToDateRange(int year, int month) {
        if (month == 9) {
            return new LocalDate[]{LocalDate.of(year, 9, 1), LocalDate.of(year + 1, 1, 15)};
        } else {
            return new LocalDate[]{LocalDate.of(year, 3, 1), LocalDate.of(year, 7, 15)};
        }
    }

    private StudentQuestionnaireRecordVO convertToVO(AnsRecordDTO dto) {
        StudentQuestionnaireRecordVO vo = new StudentQuestionnaireRecordVO();
        vo.setId(String.valueOf(dto.getId()));
        vo.setTitle(dto.getTitle());
        vo.setScore(dto.getScore());
        if (dto.getSubmissionTime() != null) {
            vo.setDate(dto.getSubmissionTime().toLocalDate());
        }
        return vo;
    }

    private QuestionAnswerDetailVO convertToDetailVO(QuestionAnswerDetailDTO dto) {
        QuestionAnswerDetailVO vo = new QuestionAnswerDetailVO();
        vo.setAnsRecordId(String.valueOf(dto.getAnsRecordId()));
        vo.setPlanName(dto.getPlanName());
        vo.setTemplateName(dto.getTemplateName());
        vo.setScore(dto.getScore());
        if (dto.getSubmissionTime() != null) {
            vo.setSubmissionTime(dto.getSubmissionTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }
        
        List<QuestionAnswerDetailVO.QuestionWithAnswerVO> questionVOs = dto.getQuestions().stream()
                .map(qwa -> {
                    QuestionAnswerDetailVO.QuestionWithAnswerVO qvo = new QuestionAnswerDetailVO.QuestionWithAnswerVO();
                    qvo.setQuestionId(qwa.getQuestionId());
                    qvo.setType(qwa.getType());
                    qvo.setTypeName(getQuestionTypeName(qwa.getType()));
                    qvo.setContent(qwa.getContent());
                    qvo.setOptions(qwa.getOptions());
                    qvo.setAnswer(formatAnswer(qwa.getAnswer()));
                    return qvo;
                })
                .toList();
        vo.setQuestions(questionVOs);
        
        return vo;
    }

    private String getQuestionTypeName(String type) {
        if (type == null) return "未知";
        return switch (type) {
            case "single" -> "单选题";
            case "multiple" -> "多选题";
            case "fill" -> "问答题";
            default -> "未知";
        };
    }

    private String formatAnswer(Object answer) {
        if (answer == null) return "";
        if (answer instanceof List) {
            return String.join("、", ((List<?>) answer).stream().map(Object::toString).toList());
        }
        return answer.toString();
    }
}

