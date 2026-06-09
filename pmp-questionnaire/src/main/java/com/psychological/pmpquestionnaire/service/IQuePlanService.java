package com.psychological.pmpquestionnaire.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.psychological.pmpquestionnaire.domain.dto.QuePlanWithTemplateDTO;
import com.psychological.pmpquestionnaire.domain.po.QuePlan;
import com.psychological.pmpquestionnaire.domain.req.QuePlanCreateRequest;
import com.psychological.pmpquestionnaire.domain.req.StudentQuestionnaireQueryRequest;
import com.psychological.pmpquestionnaire.domain.vo.QuePlanVO;
import com.psychological.pmpquestionnaire.domain.vo.StudentQuestionnaireVO;
import com.baomidou.mybatisplus.extension.service.IService;

public interface IQuePlanService extends IService<QuePlan> {

    IPage<QuePlanWithTemplateDTO> selectPageWithTemplate(Page<QuePlanWithTemplateDTO> page, String planName, Integer queStatus);

    QuePlanWithTemplateDTO selectById(Long id);

    String createPlan(QuePlanCreateRequest request);

    void updatePlan(Long id, QuePlanCreateRequest request);

    String getStatusName(Integer status);

    IPage<StudentQuestionnaireVO> selectStudentQuestionnairePage(Page<QuePlanWithTemplateDTO> page, StudentQuestionnaireQueryRequest request);

    IPage<QuePlanVO> selectQuePlanPage(Page<QuePlanWithTemplateDTO> page, String planName, Integer queStatus);
}
