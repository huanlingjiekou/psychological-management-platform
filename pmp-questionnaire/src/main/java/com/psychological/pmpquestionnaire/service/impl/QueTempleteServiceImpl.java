package com.psychological.pmpquestionnaire.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.psychological.pmpquestionnaire.domain.po.QueTemplete;
import com.psychological.pmpquestionnaire.domain.req.QueTempleteCreateRequest;
import com.psychological.pmpquestionnaire.domain.vo.QueTempleteVO;
import com.psychological.pmpquestionnaire.domain.vo.QuestionVO;
import com.psychological.pmpquestionnaire.mapper.QueTempleteMapper;
import com.psychological.pmpquestionnaire.service.IQueTempleteService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QueTempleteServiceImpl extends ServiceImpl<QueTempleteMapper, QueTemplete> implements IQueTempleteService {

    private final ObjectMapper objectMapper;

    @Override
    public IPage<QueTempleteVO> selectPageVO(Page<QueTemplete> page, String queTemplateName, String queTemDescription) {
        LambdaQueryWrapper<QueTemplete> queryWrapper = new LambdaQueryWrapper<>();

        if (queTemplateName != null && !queTemplateName.isEmpty()) {
            queryWrapper.like(QueTemplete::getQueTemplateName, queTemplateName);
        }
        if (queTemDescription != null && !queTemDescription.isEmpty()) {
            queryWrapper.like(QueTemplete::getQueTemDescription, queTemDescription);
        }

        IPage<QueTemplete> result = page(page, queryWrapper);
        return result.convert(this::convertToSimpleVO);
    }

    @Override
    public List<QueTempleteVO> selectAllVO() {
        List<QueTemplete> list = list();
        return list.stream().map(this::convertToSimpleVO).collect(Collectors.toList());
    }

    @Override
    public QueTempleteVO selectByQuestionnaireNumber(String questionnaireNumber) {
        QueTemplete po = lambdaQuery()
                .eq(QueTemplete::getQuestionnaireNumber, questionnaireNumber)
                .one();
        return convertToDetailVO(po);
    }

    @Override
    public String create(QueTempleteCreateRequest request) {
        QueTemplete po = new QueTemplete();
        po.setQuestionnaireNumber(UUID.randomUUID().toString().replace("-", "").substring(0, 16));
        po.setQueTemplateName(request.getQueTemplateName());
        po.setQueTemDescription(request.getQueTemDescription());
        try {
            String questionsJson = objectMapper.writeValueAsString(request.getQuestions());
            po.setQueTitle(questionsJson);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("序列化题目失败", e);
        }
        po.setCreateTime(LocalDateTime.now());
        save(po);
        return po.getQuestionnaireNumber();
    }

    @Override
    public void update(String questionnaireNumber, QueTempleteCreateRequest request) {
        QueTemplete existing = lambdaQuery()
                .eq(QueTemplete::getQuestionnaireNumber, questionnaireNumber)
                .one();

        QueTemplete po = new QueTemplete();
        po.setId(existing.getId());
        po.setQuestionnaireNumber(questionnaireNumber);
        po.setQueTemplateName(request.getQueTemplateName());
        po.setQueTemDescription(request.getQueTemDescription());
        try {
            String questionsJson = objectMapper.writeValueAsString(request.getQuestions());
            po.setQueTitle(questionsJson);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("序列化题目失败", e);
        }
        updateById(po);
    }

    @Override
    public void deleteByQuestionnaireNumber(String questionnaireNumber) {
        lambdaUpdate()
                .eq(QueTemplete::getQuestionnaireNumber, questionnaireNumber)
                .remove();
    }

    private QueTempleteVO convertToSimpleVO(QueTemplete po) {
        QueTempleteVO vo = new QueTempleteVO();
        vo.setQuestionnaireNumber(po.getQuestionnaireNumber());
        vo.setQueTemplateName(po.getQueTemplateName());
        vo.setQueTemDescription(po.getQueTemDescription());
        vo.setCreateTime(po.getCreateTime());
        vo.setStatus(po.getQueTitle() != null && !po.getQueTitle().isEmpty() ? "已发布" : "草稿");
        return vo;
    }

    private QueTempleteVO convertToDetailVO(QueTemplete po) {
        if (po == null) {
            return null;
        }
        QueTempleteVO vo = convertToSimpleVO(po);
        if (po.getQueTitle() != null && !po.getQueTitle().isEmpty()) {
            try {
                List<QuestionVO> questions = objectMapper.readValue(po.getQueTitle(), new TypeReference<List<QuestionVO>>() {});
                vo.setQuestions(questions);
            } catch (JsonProcessingException e) {
                vo.setQuestions(Collections.emptyList());
            }
        } else {
            vo.setQuestions(Collections.emptyList());
        }
        return vo;
    }
}
