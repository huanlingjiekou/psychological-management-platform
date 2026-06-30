package com.psychological.pmpmessageinbottles.service.impl;

import com.psychological.pmpmessageinbottles.service.IStudentRiskLevelService;
import com.psychological.pmpmessageinbottles.utils.RedisKeyConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudentRiskLevelServiceImpl implements IStudentRiskLevelService {

    private final StringRedisTemplate redisTemplate;

    private static final int MAX_RISK_LEVEL = 5;
    private static final int SCORE_THRESHOLD = 10;

    @Override
    public int getStudentRiskLevel(Long studentId) {
        String key = RedisKeyConstants.STUDENT_RISK_LEVEL_PREFIX + studentId;
        String value = redisTemplate.opsForValue().get(key);
        
        if (value == null) {
            return 0;
        }
        
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            log.warn("学生风险等级格式错误: studentId={}, value={}", studentId, value);
            return 0;
        }
    }

    @Override
    public int updateStudentRiskLevel(Long studentId, int riskScore) {
        int currentLevel = getStudentRiskLevel(studentId);
        
        if (riskScore < SCORE_THRESHOLD) {
            return currentLevel;
        }
        
        int newLevel = Math.min(currentLevel + 1, MAX_RISK_LEVEL);
        
        String key = RedisKeyConstants.STUDENT_RISK_LEVEL_PREFIX + studentId;
        redisTemplate.opsForValue().set(key, String.valueOf(newLevel), 30, TimeUnit.DAYS);
        
        log.info("学生风险等级更新: studentId={}, oldLevel={}, newLevel={}, riskScore={}", 
            studentId, currentLevel, newLevel, riskScore);
        
        return newLevel;
    }
}
