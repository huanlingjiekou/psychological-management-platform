package com.psychological.pmpmessageinbottles.service.impl;

import cn.hutool.core.util.StrUtil;
import com.psychological.common.api.dto.StudentInfoDTO;
import com.psychological.common.api.feign.StudentRemoteService;
import com.psychological.common.web.util.UserContext;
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
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new RuntimeException("获取当前用户信息失败");
        }

        String formattedMoodTag = null;
        if (request.getMoodTags() != null && !request.getMoodTags().isEmpty()) {
            formattedMoodTag = request.getMoodTags().stream()
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.joining("-"));
        }

        LocalDateTime now = LocalDateTime.now();
        BottleMessage bottleMessage = new BottleMessage();
        bottleMessage.setSenderUserId(userId);
        bottleMessage.setContent(request.getContent());
        bottleMessage.setMoodTag(formattedMoodTag);
        bottleMessage.setStatus(BottleStatusEnum.PENDING);
        bottleMessage.setRiskLevel(RiskLevelEnum.NORMAL);
        bottleMessage.setCreateTime(now);
        bottleMessage.setUpdateTime(now);

        this.save(bottleMessage);
        log.info("用户 {} 抛送了一个漂流瓶", userId);

        bottleMessageProducer.sendBottleIdForAudit(String.valueOf(bottleMessage.getId()));

        return bottleMessage;
    }
}