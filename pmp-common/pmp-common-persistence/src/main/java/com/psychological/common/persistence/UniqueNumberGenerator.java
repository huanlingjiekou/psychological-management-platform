package com.psychological.common.persistence;

import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RAtomicLong;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Random;

/**
 * 唯一编号生成器
 * 生成格式：当前年份(4位) + 递增序号(4位) + 随机数(2位)
 * 示例：2026000101
 */
@Slf4j
@Component
public class UniqueNumberGenerator {

    private final RedissonClient redissonClient;
    private final Random random = new Random();
    private static final DateTimeFormatter YEAR_FORMATTER = DateTimeFormatter.ofPattern("yyyy");

    public UniqueNumberGenerator(RedissonClient redissonClient) {
        this.redissonClient = redissonClient;
    }

    /**
     * 生成唯一编号
     *
     * @param keyPrefix Redis 键前缀，用于区分不同类型的编号
     * @return 唯一编号字符串
     */
    public String generate(String keyPrefix) {
        // 获取当前年份
        String year = LocalDate.now().format(YEAR_FORMATTER);
        
        // 获取 Redis 递增序号
        String sequence = getSequence(keyPrefix);
        
        // 生成两位随机数
        String randomNum = generateRandomNumber();
        
        // 拼接编号
        String number = year + sequence + randomNum;
        log.debug("生成唯一编号: {}", number);
        
        return number;
    }

    /**
     * 获取递增序号（4位，不足补零）
     *
     * @param keyPrefix Redis 键前缀
     * @return 4位序号字符串
     */
    private String getSequence(String keyPrefix) {
        // 每年一个新的键，格式：unique:number:{keyPrefix}:{year}
        String year = LocalDate.now().format(YEAR_FORMATTER);
        String key = RedisKeyConstants.UNIQUE_NUMBER_PREFIX + keyPrefix + ":" + year;
        
        RAtomicLong atomicLong = redissonClient.getAtomicLong(key);
        
        // 递增并获取值
        long value = atomicLong.incrementAndGet();
        
        // 格式化为4位，不足补零
        return String.format("%04d", value);
    }

    /**
     * 生成两位随机数（00-99）
     *
     * @return 两位随机数字符串
     */
    private String generateRandomNumber() {
        int num = random.nextInt(100);
        return String.format("%02d", num);
    }

    /**
     * 生成班级唯一编号
     *
     * @return 班级编号，格式：年份 + 4位递增序号 + 2位随机数
     */
    public String generateClassNumber() {
        return generate("class");
    }

    /**
     * 生成学生唯一编号
     *
     * @return 学生编号
     */
    public String generateStudentNumber() {
        return generate("student");
    }

    /**
     * 生成教师唯一编号
     *
     * @return 教师编号
     */
    public String generateInstructorNumber() {
        return generate("instructor");
    }

    /**
     * 生成问卷模板唯一编号
     *
     * @return 问卷模板编号
     */
    public String generateQueTempleteNumber() {
        return generate("que_templete");
    }

    /**
     * 生成问卷计划唯一编号
     *
     * @return 问卷计划编号
     */
    public String generateQuePlanNumber() {
        return generate("que_plan");
    }

    /**
     * 重置指定类型的编号计数器（用于测试或特殊场景）
     *
     * @param keyPrefix Redis 键前缀
     */
    public void resetSequence(String keyPrefix) {
        String year = LocalDate.now().format(YEAR_FORMATTER);
        String key = RedisKeyConstants.UNIQUE_NUMBER_PREFIX + keyPrefix + ":" + year;
        
        RAtomicLong atomicLong = redissonClient.getAtomicLong(key);
        atomicLong.set(0);
        
        log.info("重置编号计数器: {}", key);
    }

    /**
     * 获取当前序号值（用于调试）
     *
     * @param keyPrefix Redis 键前缀
     * @return 当前序号值
     */
    public long getCurrentSequence(String keyPrefix) {
        String year = LocalDate.now().format(YEAR_FORMATTER);
        String key = RedisKeyConstants.UNIQUE_NUMBER_PREFIX + keyPrefix + ":" + year;
        
        RAtomicLong atomicLong = redissonClient.getAtomicLong(key);
        return atomicLong.get();
    }
}
