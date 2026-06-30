package com.psychological.pmpmessageinbottles.service.impl;

import cn.hutool.core.util.StrUtil;
import com.psychological.common.api.dto.StudentInfoDTO;
import com.psychological.common.api.feign.StudentRemoteService;
import com.psychological.pmpmessageinbottles.domain.po.BottleMessage;
import com.psychological.pmpmessageinbottles.domain.req.ThrowBottleRequest;
import com.psychological.pmpmessageinbottles.enums.BottleStatusEnum;
import com.psychological.pmpmessageinbottles.enums.RiskLevelEnum;
import com.psychological.pmpmessageinbottles.mapper.BottleMessageMapper;
import com.psychological.pmpmessageinbottles.service.IBottleMessageService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.psychological.pmpmessageinbottles.mq.producer.BottleMessageProducer;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class BottleMessageServiceImpl extends ServiceImpl<BottleMessageMapper, BottleMessage> implements IBottleMessageService {

    private final StudentRemoteService studentRemoteService;
    private final BottleMessageProducer bottleMessageProducer;

    @Override
    public BottleMessage throwBottle(ThrowBottleRequest request) {
        // 1. 获取当前登录学生信息
        StudentInfoDTO currentStudent = studentRemoteService.getCurrentStudentInfo();
        if (currentStudent == null || currentStudent.getId() == null) {
            throw new RuntimeException("获取当前登录学生信息失败");
        }

        // 2. 格式化心情标签数组为 "焦虑-迷茫-开心" 格式
        String formattedMoodTag = null;
        if (request.getMoodTags() != null && !request.getMoodTags().isEmpty()) {
            formattedMoodTag = request.getMoodTags().stream()
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.joining("-"));
        }

        // 3. 构建漂流瓶消息
        LocalDateTime now = LocalDateTime.now();
        BottleMessage bottleMessage = new BottleMessage();
        bottleMessage.setSenderStudentId(currentStudent.getId());
        bottleMessage.setContent(request.getContent());
        bottleMessage.setMoodTag(formattedMoodTag);
        bottleMessage.setStatus(BottleStatusEnum.PENDING); // 默认待审核
        bottleMessage.setRiskLevel(RiskLevelEnum.NORMAL); // 默认普通风险
        bottleMessage.setCreateTime(now);
        bottleMessage.setUpdateTime(now);

        // 4. 插入数据库
        this.save(bottleMessage);
        log.info("学生 {} 抛送了一个漂流瓶", currentStudent.getStudentNo());

        // 5. 发送MQ消息进行审核
        bottleMessageProducer.sendBottleIdForAudit(String.valueOf(bottleMessage.getId()));

        return bottleMessage;
    }
}