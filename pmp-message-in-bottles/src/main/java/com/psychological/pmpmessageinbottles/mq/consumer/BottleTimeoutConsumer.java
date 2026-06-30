package com.psychological.pmpmessageinbottles.mq.consumer;

import com.psychological.pmpmessageinbottles.config.RabbitMQConfig;
import com.psychological.pmpmessageinbottles.service.IBottlePoolService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class BottleTimeoutConsumer {

    private final IBottlePoolService bottlePoolService;

    @RabbitListener(queues = RabbitMQConfig.BOTTLE_TIMEOUT_QUEUE)
    public void handleTimeout(String message) {
        log.info("收到漂流瓶超时消息: message={}", message);
        
        try {
            String[] parts = message.split(":");
            if (parts.length != 2) {
                log.error("超时消息格式错误: {}", message);
                return;
            }
            
            String bottleId = parts[0];
            String counselorStudentId = parts[1];
            
            boolean processed = bottlePoolService.checkAndReturnBottle(bottleId, counselorStudentId);
            
            if (processed) {
                log.info("漂流瓶{}已被心理委员{}处理，无需重新入队", bottleId, counselorStudentId);
            } else {
                log.info("漂流瓶{}超时未被处理，重新入队", bottleId);
            }
            
        } catch (Exception e) {
            log.error("处理漂流瓶超时消息异常: {}", message, e);
        }
    }
}