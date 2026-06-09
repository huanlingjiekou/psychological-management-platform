package com.psychological.common.core.exception;

import lombok.Getter;

/**
 * 400 - 请求参数错误
 * 使用场景：请求参数校验失败、用户不存在、密码错误、账号已存在、无效输入等
 */
@Getter
public class BadRequestException extends CommonException {
    private final int status = 400;

    public BadRequestException(String message) {
        super(400, message);
    }
}
