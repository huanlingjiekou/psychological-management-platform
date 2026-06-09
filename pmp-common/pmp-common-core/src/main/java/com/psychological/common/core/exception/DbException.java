package com.psychological.common.core.exception;

import lombok.Getter;

/**
 * 500 - 数据库操作异常
 * 使用场景：数据插入失败、数据更新失败、数据删除失败、查询超时、数据库连接异常
 */
@Getter
public class DbException extends CommonException {
    private final int status = 500;

    public DbException(String message) {
        super(500, message);
    }

    public DbException(String message, Throwable cause) {
        super(500, message);
        initCause(cause);
    }
}
