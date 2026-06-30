package com.psychological.pmpmessageinbottles.service.impl;

import com.psychological.pmpmessageinbottles.mq.producer.BottleMessageProducer;
import com.psychological.pmpmessageinbottles.service.IBottlePoolService;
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

    private static final String KEY_POOL_KEY = "pmp:msgbot:bottle:pool:key";
    private static final String NORMAL_POOL_KEY = "pmp:msgbot:bottle:pool:normal";
    private static final String LOCK_KEY_PREFIX = "pmp:msgbot:bottle:lock:";
    private static final int KEY_POOL_THRESHOLD = 5;
    private static final long TIMEOUT_MINUTES = 30;

    @Override
    public void addBottleToPool(Long bottleId, int studentRiskLevel) {
        double score = System.currentTimeMillis();

        if (studentRiskLevel >= KEY_POOL_THRESHOLD) {
            redisTemplate.opsForZSet().add(KEY_POOL_KEY, String.valueOf(bottleId), score);
            log.info("漂流瓶{}投入重点漂流池，学生风险等级={}", bottleId, studentRiskLevel);
        } else {
            redisTemplate.opsForZSet().add(NORMAL_POOL_KEY, String.valueOf(bottleId), score);
            log.info("漂流瓶{}投入普通漂流池，学生风险等级={}", bottleId, studentRiskLevel);
        }
    }

    @Override
    public Long pollFromKeyPool() {
        Set<String> bottles = redisTemplate.opsForZSet().range(KEY_POOL_KEY, 0, 0);
        if (bottles != null && !bottles.isEmpty()) {
            String bottleId = bottles.iterator().next();
            redisTemplate.opsForZSet().remove(KEY_POOL_KEY, bottleId);
            return Long.parseLong(bottleId);
        }
        return null;
    }

    @Override
    public Long pollFromNormalPool() {
        Set<String> bottles = redisTemplate.opsForZSet().range(NORMAL_POOL_KEY, 0, 0);
        if (bottles != null && !bottles.isEmpty()) {
            String bottleId = bottles.iterator().next();
            redisTemplate.opsForZSet().remove(NORMAL_POOL_KEY, bottleId);
            return Long.parseLong(bottleId);
        }
        return null;
    }

    @Override
    public Long counselorDrawBottle(String counselorStudentId) {
        Long bottleId = pollFromNormalPool();
        
        if (bottleId == null) {
            log.warn("普通漂流池为空，心理委员{}无法抽取", counselorStudentId);
            return null;
        }

        String lockKey = LOCK_KEY_PREFIX + bottleId;
        redisTemplate.opsForValue().set(lockKey, counselorStudentId, TIMEOUT_MINUTES, TimeUnit.MINUTES);
        log.info("心理委员{}抽取漂流瓶{}，锁定{}分钟", counselorStudentId, bottleId, TIMEOUT_MINUTES);

        bottleMessageProducer.sendDelayTimeoutMessage(
            String.valueOf(bottleId), counselorStudentId, TIMEOUT_MINUTES * 60 * 1000L);

        return bottleId;
    }

    @Override
    public Long instructorDrawBottle(Long instructorUserId) {
        Long bottleId = pollFromKeyPool();
        
        if (bottleId == null) {
            log.info("重点漂流池为空，尝试从普通池获取");
            bottleId = pollFromNormalPool();
        }
        
        if (bottleId == null) {
            log.warn("漂流池为空，辅导员{}无法抽取", instructorUserId);
            return null;
        }

        String lockKey = LOCK_KEY_PREFIX + bottleId;
        redisTemplate.opsForValue().set(lockKey, "instructor:" + instructorUserId, TIMEOUT_MINUTES, TimeUnit.MINUTES);
        log.info("辅导员{}抽取漂流瓶{}，锁定{}分钟", instructorUserId, bottleId, TIMEOUT_MINUTES);

        bottleMessageProducer.sendDelayTimeoutMessage(
            String.valueOf(bottleId), "instructor:" + instructorUserId, TIMEOUT_MINUTES * 60 * 1000L);

        return bottleId;
    }

    @Override
    public boolean checkAndReturnBottle(String bottleId, String counselorStudentId) {
        String lockKey = LOCK_KEY_PREFIX + bottleId;
        String lockValue = redisTemplate.opsForValue().get(lockKey);

        if (lockValue != null && lockValue.equals(counselorStudentId)) {
            log.info("漂流瓶{}已被心理委员{}处理", bottleId, counselorStudentId);
            return true;
        }

        redisTemplate.delete(lockKey);

        Double score = redisTemplate.opsForZSet().score(NORMAL_POOL_KEY, bottleId);
        if (score != null) {
            redisTemplate.opsForZSet().remove(NORMAL_POOL_KEY, bottleId);
        }
        redisTemplate.opsForZSet().add(NORMAL_POOL_KEY, bottleId, score != null ? score : System.currentTimeMillis());
        log.info("漂流瓶{}超时未处理，重新入队", bottleId);

        return false;
    }

    @Override
    public void counselorCompleteAnswer(Long bottleId, String counselorStudentId) {
        String lockKey = LOCK_KEY_PREFIX + bottleId;
        String lockValue = redisTemplate.opsForValue().get(lockKey);

        if (lockValue != null && lockValue.equals(counselorStudentId)) {
            redisTemplate.delete(lockKey);
            log.info("心理委员{}完成回答，漂流瓶{}解锁", counselorStudentId, bottleId);
        }
    }

    @Override
    public void instructorCompleteAnswer(Long bottleId, Long counselorUserId) {
        String lockKey = LOCK_KEY_PREFIX + bottleId;
        String lockValue = redisTemplate.opsForValue().get(lockKey);
        String instructorId = "instructor:" + counselorUserId;

        if (lockValue != null && lockValue.equals(instructorId)) {
            redisTemplate.delete(lockKey);
            log.info("辅导员{}完成处理，漂流瓶{}解锁", counselorUserId, bottleId);
        }
    }
}
