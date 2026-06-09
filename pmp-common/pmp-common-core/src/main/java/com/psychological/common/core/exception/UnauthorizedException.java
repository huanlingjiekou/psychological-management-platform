package com.psychological.common.core.exception;

import lombok.Getter;

/**
 * 401 - 未认证
 * 使用场景：未登录、Token无效、Token过期、认证信息缺失
 */
@Getter
public class UnauthorizedException extends CommonException {
    private final int status = 401;

    public UnauthorizedException(String message) {
        super(401, message);
    }
}
