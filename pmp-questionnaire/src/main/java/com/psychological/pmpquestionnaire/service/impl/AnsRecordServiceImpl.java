package com.psychological.pmpquestionnaire.service.impl;

import com.psychological.common.api.dto.StudentInfoDTO;
import com.psychological.common.api.feign.StudentRemoteService;
import com.psychological.pmpquestionnaire.domain.dto.AnsRecordDTO;
import com.psychological.pmpquestionnaire.domain.dto.QuestionAnswerDetailDTO;
import com.psychological.pmpquestionnaire.domain.po.AnsRecord;
import com.psychological.pmpquestionnaire.domain.po.QuePlan;
import com.psychological.pmpquestionnaire.domain.po.QueTemplete;
import com.psychological.pmpquestionnaire.domain.req.SubmitQuestionnaireRequest;
import com.psychological.pmpquestionnaire.mapper.AnsRecordMapper;
import com.psychological.pmpquestionnaire.service.IAnsRecordService;
import com.psychological.pmpquestionnaire.service.IQuePlanService;
import com.psychological.pmpquestionnaire.service.IQueTempleteService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 回答记录表 服务实现类
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-05-19
 */
@Service
@RequiredArgsConstructor
public class AnsRecordServiceImpl extends ServiceImpl<AnsRecordMapper, AnsRecord> implements IAnsRecordService {

    private final StudentRemoteService studentRemoteService;
    private final IQuePlanService quePlanService;
    private final IQueTempleteService queTempleteService;
    private final ObjectMapper objectMapper;


    @Override
    public List<AnsRecordDTO> getStudentQuestionnaireList(String studentNo, LocalDate startDate, LocalDate endDate) {
        StudentInfoDTO studentInfoDTO = studentRemoteService.getStudentInfoDTO(studentNo);
        Long studentId = studentInfoDTO.getId();
        List<AnsRecord> ansRecords = lambdaQuery()
                .eq(AnsRecord::getStudentId, studentId)
                .ge(AnsRecord::getSubmissionTime, startDate.atStartOfDay())
                .le(AnsRecord::getSubmissionTime, endDate.atTime(23, 59, 59))
                .select(AnsRecord::getId, AnsRecord::getQuePlanId, AnsRecord::getScore, AnsRecord::getSubmissionTime)
                .orderByDesc(AnsRecord::getSubmissionTime)
                .list();
        
        if (ansRecords.isEmpty()) {
            return new ArrayList<>();
        }
        
        List<Long> planIds = ansRecords.stream().map(AnsRecord::getQuePlanId).toList();
        List<QuePlan> quePlans = quePlanService.lambdaQuery()
                .in(QuePlan::getId, planIds)
                .select(QuePlan::getId, QuePlan::getPlanName)
                .list();
        Map<Long, String> planIdToPlanName = quePlans.stream()
                .collect(Collectors.toMap(QuePlan::getId, QuePlan::getPlanName));
        
        ArrayList<AnsRecordDTO> list = new ArrayList<>();
        for (AnsRecord ansRecord : ansRecords) {
            AnsRecordDTO dto = new AnsRecordDTO();
            dto.setId(ansRecord.getId());
            dto.setSubmissionTime(ansRecord.getSubmissionTime());
            dto.setTitle(planIdToPlanName.get(ansRecord.getQuePlanId()));
            dto.setScore(ansRecord.getScore());
            list.add(dto);
        }

        return list;
    }

    @Override
    public void submitQuestionnaire(SubmitQuestionnaireRequest request) {
        StudentInfoDTO currentStudentInfo = studentRemoteService.getCurrentStudentInfo();
        StudentInfoDTO studentInfoDTO = studentRemoteService.getStudentInfoDTO(currentStudentInfo.getStudentNo());
        Long quePlanId = Long.parseLong(request.getQuePlanId());
        QuePlan one = quePlanService.lambdaQuery().eq(QuePlan::getId, quePlanId).one();
        Long studentId = studentInfoDTO.getId();
        AnsRecord ansRecord = new AnsRecord();
        ansRecord.setQuePlanId(quePlanId);
        ansRecord.setStudentId(studentId);
        ansRecord.setQueTempleteId(one.getQueTempleteId());
        ansRecord.setSubmissionTime(LocalDateTime.now());
        
        try {
            ansRecord.setAnsDetail(objectMapper.writeValueAsString(request.getAnswers()));
        } catch (Exception e) {
            ansRecord.setAnsDetail("{}");
        }
        
        save(ansRecord);
    }

    @Override
    public QuestionAnswerDetailDTO getQuestionAnswerDetail(Long ansRecordId) {
        AnsRecord ansRecord = getById(ansRecordId);
        if (ansRecord == null) {
            return null;
        }
        
        QuePlan quePlan = quePlanService.lambdaQuery().eq(QuePlan::getId,ansRecord.getQuePlanId()).one();
        QueTemplete queTemplete = queTempleteService.getById(quePlan.getQueTempleteId());
        
        QuestionAnswerDetailDTO dto = new QuestionAnswerDetailDTO();
        dto.setAnsRecordId(ansRecord.getId());
        dto.setQuePlanId(quePlan.getId());
        dto.setPlanName(quePlan.getPlanName());
        dto.setTemplateName(queTemplete.getQueTemplateName());
        dto.setScore(ansRecord.getScore());
        dto.setSubmissionTime(ansRecord.getSubmissionTime());
        
        try {
            List<QuestionAnswerDetailDTO.QuestionWithAnswer> questions = new ArrayList<>();
            
            List<Map<String, Object>> queTitleList = objectMapper.readValue(
                    queTemplete.getQueTitle(),
                    new TypeReference<List<Map<String, Object>>>() {}
            );
            
            Map<String, Object> answers = objectMapper.readValue(
                    ansRecord.getAnsDetail(),
                    new TypeReference<Map<String, Object>>() {}
            );
            
            for (Map<String, Object> questionMap : queTitleList) {
                QuestionAnswerDetailDTO.QuestionWithAnswer qwa = new QuestionAnswerDetailDTO.QuestionWithAnswer();
                qwa.setQuestionId((String) questionMap.get("id"));
                qwa.setType((String) questionMap.get("type"));
                qwa.setContent((String) questionMap.get("content"));
                
                Object optionsObj = questionMap.get("options");
                if (optionsObj instanceof List) {
                    qwa.setOptions(((List<?>) optionsObj).stream()
                            .map(Object::toString)
                            .collect(Collectors.toList()));
                }
                
                qwa.setAnswer(answers.get(qwa.getQuestionId()));
                questions.add(qwa);
            }
            
            dto.setQuestions(questions);
        } catch (Exception e) {
            dto.setQuestions(new ArrayList<>());
        }
        
        return dto;
    }
}
