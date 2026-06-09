package com.psychological.pmpquestionnaire.service;

import com.psychological.pmpquestionnaire.domain.dto.AnsRecordDTO;
import com.psychological.pmpquestionnaire.domain.dto.QuestionAnswerDetailDTO;
import com.psychological.pmpquestionnaire.domain.po.AnsRecord;
import com.psychological.pmpquestionnaire.domain.req.SubmitQuestionnaireRequest;
import com.baomidou.mybatisplus.extension.service.IService;

import java.time.LocalDate;
import java.util.List;

/**
 * <p>
 * 回答记录表 服务类
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-5-19
 */
public interface IAnsRecordService extends IService<AnsRecord> {

    List<AnsRecordDTO> getStudentQuestionnaireList(String studentNo, LocalDate startDate, LocalDate endDate);

    void submitQuestionnaire(SubmitQuestionnaireRequest request);

    QuestionAnswerDetailDTO getQuestionAnswerDetail(Long ansRecordId);
}
