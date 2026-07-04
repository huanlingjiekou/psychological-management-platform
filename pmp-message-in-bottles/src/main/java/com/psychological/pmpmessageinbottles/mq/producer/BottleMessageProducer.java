package com.psychological.pmpmessageinbottles.mq.producer;

import com.psychological.pmpmessageinbottles.config.RabbitMQConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class BottleMessageProducer {

    private final RabbitTemplate rabbitTemplate;

    public void sendBottleIdForAudit(String bottleId) {
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.BOTTLE_EXCHANGE,
            RabbitMQConfig.BOTTLE_AUDIT_ROUTING_KEY,
            bottleId
        );
        log.info("发送漂流瓶审核消息: bottleId={}", bottleId);
    }

    public void sendDelayTimeoutMessage(String bottleId, String counselorStudentId, long delayMs) {
        String message = bottleId + ":" + counselorStudentId;
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.BOTTLE_DELAYED_EXCHANGE,
            RabbitMQConfig.BOTTLE_TIMEOUT_ROUTING_KEY,
            message,
            msg -> {
                msg.getMessageProperties().setDelayLong(delayMs);
                return msg;
            }
        );
        log.info("发送漂流瓶超时延迟消息: bottleId={}, counselorId={}, delayMs={}", 
            bottleId, counselorStudentId, delayMs);
    }
}