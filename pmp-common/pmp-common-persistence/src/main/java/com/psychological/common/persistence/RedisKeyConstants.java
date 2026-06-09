package com.psychological.common.persistence;

/**
 * Redis 键常量抽象类
 * 存放系统中所有 Redis 相关的键定义
 */
public abstract class RedisKeyConstants {

    /**
     * 唯一编号生成器前缀
     */
    public static final String UNIQUE_NUMBER_PREFIX = "unique:number:";
    
    /**
     * 班级编号生成器键
     */
    public static final String CLASS_NUMBER_KEY = UNIQUE_NUMBER_PREFIX + "class";
    
    /**
     * 学生编号生成器键
     */
    public static final String STUDENT_NUMBER_KEY = UNIQUE_NUMBER_PREFIX + "student";
    
    /**
     * 教师编号生成器键
     */
    public static final String INSTRUCTOR_NUMBER_KEY = UNIQUE_NUMBER_PREFIX + "instructor";
    
    /**
     * 问卷模板编号生成器键
     */
    public static final String QUE_TEMPLETE_NUMBER_KEY = UNIQUE_NUMBER_PREFIX + "que_templete";
    
    /**
     * 问卷计划编号生成器键
     */
    public static final String QUE_PLAN_NUMBER_KEY = UNIQUE_NUMBER_PREFIX + "que_plan";

    /**
     * 会话前缀
     */
    public static final String SESSION_PREFIX = "session:";
    
    /**
     * Token 前缀
     */
    public static final String TOKEN_PREFIX = "token:";
    
    /**
     * 验证码前缀
     */
    public static final String CAPTCHA_PREFIX = "captcha:";

    /**
     * 锁前缀
     */
    public static final String LOCK_PREFIX = "lock:";
    
    /**
     * 分布式锁前缀
     */
    public static final String DISTRIBUTED_LOCK_PREFIX = LOCK_PREFIX + "distributed:";

    /**
     * 避免实例化
     */
    private RedisKeyConstants() {
        throw new IllegalStateException("Cannot instantiate abstract class");
    }
}
