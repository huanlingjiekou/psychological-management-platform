package com.psychological.common.core.exception;

import lombok.Getter;

/**
 * 异常基类
 * 使用场景：所有自定义异常的父类，提供统一的异常结构
 */
@Getter
public class CommonException extends RuntimeException {
    private final int code;

    public CommonException(String message) {
        super(message);
        this.code = 0;
    }

    public CommonException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getStatus() {
        return 500;
    }
}
