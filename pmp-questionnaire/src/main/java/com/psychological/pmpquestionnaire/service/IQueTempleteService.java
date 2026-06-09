package com.psychological.pmpquestionnaire.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.psychological.pmpquestionnaire.domain.po.QueTemplete;
import com.psychological.pmpquestionnaire.domain.req.QueTempleteCreateRequest;
import com.psychological.pmpquestionnaire.domain.vo.QueTempleteVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface IQueTempleteService extends IService<QueTemplete> {

    IPage<QueTempleteVO> selectPageVO(Page<QueTemplete> page, String queTemplateName, String queTemDescription);

    List<QueTempleteVO> selectAllVO();

    QueTempleteVO selectByQuestionnaireNumber(String questionnaireNumber);

    String create(QueTempleteCreateRequest request);

    void update(String questionnaireNumber, QueTempleteCreateRequest request);

    void deleteByQuestionnaireNumber(String questionnaireNumber);
}
