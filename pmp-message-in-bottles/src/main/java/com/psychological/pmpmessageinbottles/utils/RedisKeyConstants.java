package com.psychological.pmpmessageinbottles.utils;

public abstract  class RedisKeyConstants {



    public static final String BOTTLE_KEY_POOL = "pmp:msgbot:bottle:pool:key";
    public static final String BOTTLE_NORMAL_POOL = "pmp:msgbot:bottle:pool:normal";
    public static final String BOTTLE_LOCK_PREFIX = "pmp:msgbot:bottle:lock:user:";
    public static final String STUDENT_RISK_LEVEL_PREFIX = "pmp:msgbot:student:risk:level:";

    public static final int KEY_POOL_THRESHOLD = 5;
    public static final long TIMEOUT_MINUTES = 30;
}
