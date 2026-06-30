package com.psychological.pmpmessageinbottles.service.impl;

import com.psychological.pmpmessageinbottles.mq.producer.BottleMessageProducer;
import com.psychological.pmpmessageinbottles.service.IBottlePoolService;
import com.psychological.pmpmessageinbottles.utils.RedisKeyConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class BottlePoolServiceImpl implements IBottlePoolService {

    private final StringRedisTemplate redisTemplate;
    private final BottleMessageProducer bottleMessageProducer;

    @Override
    public void addBottleToPool(Long bottleId, int studentRiskLevel) {
        double score = System.currentTimeMillis();

        if (studentRiskLevel >= RedisKeyConstants.KEY_POOL_THRESHOLD) {
            redisTemplate.opsForZSet().add(RedisKeyConstants.BOTTLE_KEY_POOL, String.valueOf(bottleId), score);
            log.info("漂流瓶{}投入重点漂流池，学生风险等级={}", bottleId, studentRiskLevel);
        } else {
            redisTemplate.opsForZSet().add(RedisKeyConstants.BOTTLE_NORMAL_POOL, String.valueOf(bottleId), score);
            log.info("漂流瓶{}投入普通漂流池，学生风险等级={}", bottleId, studentRiskLevel);
        }
    }

    @Override
    public Long pollFromKeyPool() {
        Set<String> bottles = redisTemplate.opsForZSet().range(RedisKeyConstants.BOTTLE_KEY_POOL, 0, 0);
        if (bottles != null && !bottles.isEmpty()) {
            String bottleId = bottles.iterator().next();
            redisTemplate.opsForZSet().remove(RedisKeyConstants.BOTTLE_KEY_POOL, bottleId);
            return Long.parseLong(bottleId);
        }
        return null;
    }

    @Override
    public Long pollFromNormalPool() {
        Set<String> bottles = redisTemplate.opsForZSet().range(RedisKeyConstants.BOTTLE_NORMAL_POOL, 0, 0);
        if (bottles != null && !bottles.isEmpty()) {
            String bottleId = bottles.iterator().next();
            redisTemplate.opsForZSet().remove(RedisKeyConstants.BOTTLE_NORMAL_POOL, bottleId);
            return Long.parseLong(bottleId);
        }
        return null;
    }

    @Override
    public Long drawBottle(Long userId, boolean isCounselor) {
        Long bottleId = null;
        
        if (isCounselor) {
            bottleId = pollFromKeyPool();
            if (bottleId == null) {
                log.info("重点漂流池为空，尝试从普通池获取");
                bottleId = pollFromNormalPool();
            }
        } else {
            bottleId = pollFromNormalPool();
        }
        
        if (bottleId == null) {
            log.warn("漂流池为空，用户{}无法抽取", userId);
            return null;
        }

        String lockKey = RedisKeyConstants.BOTTLE_LOCK_PREFIX + bottleId;
        redisTemplate.opsForValue().set(lockKey, String.valueOf(userId), RedisKeyConstants.TIMEOUT_MINUTES, TimeUnit.MINUTES);
        log.info("用户{}抽取漂流瓶{}，锁定{}分钟", userId, bottleId, RedisKeyConstants.TIMEOUT_MINUTES);

        bottleMessageProducer.sendDelayTimeoutMessage(
            String.valueOf(bottleId), String.valueOf(userId), RedisKeyConstants.TIMEOUT_MINUTES * 60 * 1000L);

        return bottleId;
    }

    @Override
    public boolean checkAndReturnBottle(String bottleId, String userId) {
        String lockKey = RedisKeyConstants.BOTTLE_LOCK_PREFIX + bottleId;
        String lockValue = redisTemplate.opsForValue().get(lockKey);

        if (lockValue != null && lockValue.equals(userId)) {
            log.info("漂流瓶{}已被用户{}处理", bottleId, userId);
            return true;
        }

        redisTemplate.delete(lockKey);

        Double score = redisTemplate.opsForZSet().score(RedisKeyConstants.BOTTLE_NORMAL_POOL, bottleId);
        if (score != null) {
            redisTemplate.opsForZSet().remove(RedisKeyConstants.BOTTLE_NORMAL_POOL, bottleId);
        }
        redisTemplate.opsForZSet().add(RedisKeyConstants.BOTTLE_NORMAL_POOL, bottleId, score != null ? score : System.currentTimeMillis());
        log.info("漂流瓶{}超时未处理，重新入队", bottleId);

        return false;
    }

    @Override
    public void completeAnswer(Long bottleId, Long userId) {
        String lockKey = RedisKeyConstants.BOTTLE_LOCK_PREFIX + bottleId;
        String lockValue = redisTemplate.opsForValue().get(lockKey);
        String userIdStr = String.valueOf(userId);

        if (lockValue != null && lockValue.equals(userIdStr)) {
            redisTemplate.delete(lockKey);
            log.info("用户{}完成回答，漂流瓶{}解锁", userId, bottleId);
        }
    }
}
