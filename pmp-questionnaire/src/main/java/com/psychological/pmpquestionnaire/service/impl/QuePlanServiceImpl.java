package com.psychological.pmpquestionnaire.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.psychological.common.api.dto.StudentInfoDTO;
import com.psychological.common.api.dto.UserInfoDTO;
import com.psychological.common.api.feign.StudentRemoteService;
import com.psychological.common.api.feign.UserRemoteService;
import com.psychological.pmpquestionnaire.domain.dto.QuePlanWithTemplateDTO;
import com.psychological.pmpquestionnaire.domain.po.AnsRecord;
import com.psychological.pmpquestionnaire.domain.po.QueClassRelation;
import com.psychological.pmpquestionnaire.domain.po.QuePlan;
import com.psychological.pmpquestionnaire.domain.po.QueTemplete;
import com.psychological.pmpquestionnaire.domain.req.QuePlanCreateRequest;
import com.psychological.pmpquestionnaire.domain.req.StudentQuestionnaireQueryRequest;
import com.psychological.pmpquestionnaire.domain.vo.QuePlanVO;
import com.psychological.pmpquestionnaire.domain.vo.StudentQuestionnaireVO;
import com.psychological.pmpquestionnaire.mapper.AnsRecordMapper;
import com.psychological.pmpquestionnaire.mapper.QueClassRelationMapper;
import com.psychological.pmpquestionnaire.mapper.QuePlanMapper;
import com.psychological.pmpquestionnaire.service.IQuePlanService;
import com.psychological.pmpquestionnaire.service.IQueTempleteService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class QuePlanServiceImpl extends ServiceImpl<QuePlanMapper, QuePlan> implements IQuePlanService {

    private final IQueTempleteService queTempleteService;
    private final AnsRecordMapper ansRecordMapper;
    private final QueClassRelationMapper queClassRelationMapper;
    private final StudentRemoteService studentRemoteService;


    @Override
    public IPage<QuePlanWithTemplateDTO> selectPageWithTemplate(Page<QuePlanWithTemplateDTO> page, String planName, Integer queStatus) {
        return getBaseMapper().selectPageWithTemplate(page, planName, queStatus);
    }

    @Override
    public QuePlanWithTemplateDTO selectById(Long id) {
        return getBaseMapper().selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createPlan(QuePlanCreateRequest request) {
        QuePlan po = new QuePlan();
        
        if (request.getQueTempleteNumber() != null && !request.getQueTempleteNumber().isEmpty()) {
            QueTemplete template = queTempleteService.lambdaQuery()
                    .eq(QueTemplete::getQuestionnaireNumber, request.getQueTempleteNumber())
                    .one();
            if (template != null) {
                po.setQueTempleteId(template.getId());
            }
        }
        
        po.setPlanName(request.getPlanName());
        po.setProjectDescription(request.getProjectDescription());
        po.setStartTime(request.getStartTime());
        po.setEndTime(request.getEndTime());
        po.setQueStatus(request.getQueStatus() != null ? request.getQueStatus() : 0);
        po.setCreateTime(LocalDateTime.now());

        save(po);

        if (request.getClassIds() != null && !request.getClassIds().isEmpty()) {
            List<QueClassRelation> relations = new ArrayList<>();
            for (Long classId : request.getClassIds()) {
                QueClassRelation relation = new QueClassRelation();
                relation.setClassId(classId);
                relation.setQuePlanId(po.getId());
                relations.add(relation);
            }
            queClassRelationMapper.insert(relations);
        }

        return String.valueOf(po.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePlan(Long id, QuePlanCreateRequest request) {
        QuePlan po = new QuePlan();
        po.setId(id);
        po.setPlanName(request.getPlanName());
        po.setProjectDescription(request.getProjectDescription());
        po.setQueStatus(request.getQueStatus());

        updateById(po);

        if (request.getClassIds() != null) {
            List<QueClassRelation> existingRelations = queClassRelationMapper.selectList(
                    new LambdaQueryWrapper<QueClassRelation>()
                            .eq(QueClassRelation::getQuePlanId, id));

            List<Long> existingClassIds = existingRelations.stream()
                    .map(QueClassRelation::getClassId)
                    .toList();

            List<Long> newClassIds = request.getClassIds();

            List<Long> toDelete = existingClassIds.stream()
                    .filter(classId -> !newClassIds.contains(classId))
                    .toList();

            if (!toDelete.isEmpty()) {
                queClassRelationMapper.delete(
                        new LambdaQueryWrapper<QueClassRelation>()
                                .eq(QueClassRelation::getQuePlanId, id)
                                .in(QueClassRelation::getClassId, toDelete));
            }

            List<Long> toAdd = newClassIds.stream()
                    .filter(classId -> !existingClassIds.contains(classId))
                    .toList();

            if (!toAdd.isEmpty()) {
                List<QueClassRelation> relations = new ArrayList<>();
                for (Long classId : toAdd) {
                    QueClassRelation relation = new QueClassRelation();
                    relation.setClassId(classId);
                    relation.setQuePlanId(id);
                    relations.add(relation);
                }
                queClassRelationMapper.insert(relations);
            }
        }
    }

    @Override
    public String getStatusName(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "未开始";
            case 1: return "进行中";
            case 2: return "暂停";
            case 3: return "已结束";
            default: return "未知";
        }
    }

    @Override
    public IPage<StudentQuestionnaireVO> selectStudentQuestionnairePage(Page<QuePlanWithTemplateDTO> page, StudentQuestionnaireQueryRequest request) {
        StudentInfoDTO currentStudentInfo = studentRemoteService.getCurrentStudentInfo();

        IPage<QuePlanWithTemplateDTO> result = getBaseMapper().selectPageByClassId(page, currentStudentInfo.getClassId(), request.getTemplateName());
        List<Long> planId = result.getRecords().stream().map(QuePlanWithTemplateDTO::getId).toList();

        Map<Long, Long> planIdToAnsRecordId = planId.isEmpty() ? Collections.emptyMap() : loadAnsRecordMap(planId, currentStudentInfo.getId());

        return result.convert(dto -> convertToStudentQuestionnaireVO(dto, planIdToAnsRecordId));
    }

    private Map<Long, Long> loadAnsRecordMap(List<Long> planId, Long studentId) {
        LambdaQueryWrapper<AnsRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(AnsRecord::getQuePlanId, planId).eq(AnsRecord::getStudentId, studentId).select(AnsRecord::getQuePlanId, AnsRecord::getId);
        List<AnsRecord> ansRecords = ansRecordMapper.selectList(wrapper);
        return ansRecords.stream()
                .collect(Collectors.toMap(AnsRecord::getQuePlanId, AnsRecord::getId, (a, b) -> a));
    }

    @Override
    public IPage<QuePlanVO> selectQuePlanPage(Page<QuePlanWithTemplateDTO> page, String planName, Integer queStatus) {
        IPage<QuePlanWithTemplateDTO> result = getBaseMapper().selectPageWithTemplate(page, planName, queStatus);
        return result.convert(this::convertToQuePlanVO);
    }

    private StudentQuestionnaireVO convertToStudentQuestionnaireVO(QuePlanWithTemplateDTO dto, Map<Long, Long> planIdToAnsRecordId) {
        StudentQuestionnaireVO vo = new StudentQuestionnaireVO();
        vo.setId(String.valueOf(dto.getId()));
        vo.setQueTempleteNumber(dto.getQuestionnaireNumber());
        vo.setTemplateName(dto.getQueTemplateName());
        vo.setPlanName(dto.getPlanName());
        vo.setProjectDescription(dto.getProjectDescription());
        vo.setStartTime(dto.getStartTime());
        vo.setEndTime(dto.getEndTime());
        vo.setQueStatus(dto.getQueStatus());
        vo.setStatusName(getStatusName(dto.getQueStatus()));

        Long ansRecordId = planIdToAnsRecordId.get(dto.getId());
        vo.setAnsRecordId(ansRecordId != null ? String.valueOf(ansRecordId) : null);
        vo.setIsFinished(String.valueOf(ansRecordId != null));
        return vo;
    }

    private QuePlanVO convertToQuePlanVO(QuePlanWithTemplateDTO dto) {
        QuePlanVO vo = new QuePlanVO();
        vo.setId(String.valueOf(dto.getId()));
        vo.setQueTempleteNumber(dto.getQuestionnaireNumber());
        vo.setTemplateName(dto.getQueTemplateName());
        vo.setPlanName(dto.getPlanName());
        vo.setProjectDescription(dto.getProjectDescription());
        vo.setStartTime(dto.getStartTime());
        vo.setEndTime(dto.getEndTime());
        vo.setQueStatus(dto.getQueStatus());
        vo.setCreateTime(dto.getCreateTime());
        vo.setStatusName(getStatusName(dto.getQueStatus()));
        vo.setCompletionRate("0%");
        return vo;
    }
}
