package com.psychological.pmpmessageinbottles.mq.consumer;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.psychological.pmpmessageinbottles.config.RabbitMQConfig;
import com.psychological.pmpmessageinbottles.domain.po.BottleMessage;
import com.psychological.pmpmessageinbottles.enums.BottleStatusEnum;
import com.psychological.pmpmessageinbottles.enums.RiskLevelEnum;
import com.psychological.pmpmessageinbottles.mapper.BottleMessageMapper;
import com.psychological.pmpmessageinbottles.service.IBottlePoolService;
import com.psychological.pmpmessageinbottles.service.IRiskAssessmentService;
import com.psychological.pmpmessageinbottles.service.ISensitiveWordAuditService;
import com.psychological.pmpmessageinbottles.service.IStudentRiskLevelService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class BottleAuditConsumer {

    private final BottleMessageMapper bottleMessageMapper;
    private final ISensitiveWordAuditService sensitiveWordAuditService;
    private final IRiskAssessmentService riskAssessmentService;
    private final IStudentRiskLevelService studentRiskLevelService;
    private final IBottlePoolService bottlePoolService;

    @RabbitListener(queues = RabbitMQConfig.BOTTLE_AUDIT_QUEUE)
    public void handleBottleAudit(String bottleId) {
        log.info("收到漂流瓶审核消息: bottleId={}", bottleId);
        
        try {
            BottleMessage bottle = bottleMessageMapper.selectById(bottleId);
            if (bottle == null) {
                log.error("漂流瓶不存在: bottleId={}", bottleId);
                return;
            }
            
            boolean qualified = sensitiveWordAuditService.isContentQualified(bottle.getContent());
            log.info("漂流瓶基础审核完成: bottleId={}, qualified={}", bottleId, qualified);
            
            LocalDateTime now = LocalDateTime.now();
            LambdaUpdateWrapper<BottleMessage> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(BottleMessage::getId, bottleId);
            
            if (!qualified) {
                updateWrapper.set(BottleMessage::getStatus, BottleStatusEnum.REJECTED);
                updateWrapper.set(BottleMessage::getRiskLevel, RiskLevelEnum.ATTENTION);
                log.warn("漂流瓶内容不合格: bottleId={}", bottleId);
            } else {
                updateWrapper.set(BottleMessage::getStatus, BottleStatusEnum.PROCESSING);
                
                int riskScore = riskAssessmentService.assessRiskScore(bottle.getContent());
                log.info("漂流瓶风险评估分数: bottleId={}, riskScore={}", bottleId, riskScore);
                
                int studentRiskLevel = studentRiskLevelService.updateStudentRiskLevel(
                    bottle.getSenderStudentId(), riskScore);
                log.info("学生风险等级: studentId={}, riskLevel={}", 
                    bottle.getSenderStudentId(), studentRiskLevel);
                
                bottlePoolService.addBottleToPool(bottle.getId(), studentRiskLevel);
            }
            
            updateWrapper.set(BottleMessage::getUpdateTime, now);
            bottleMessageMapper.update(null, updateWrapper);
            
        } catch (Exception e) {
            log.error("漂流瓶审核异常: bottleId={}", bottleId, e);
        }
    }
}