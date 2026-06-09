package com.psychological.common.core.exception;

import lombok.Getter;

/**
 * 403 - 无权限
 * 使用场景：没有操作该资源的权限、越权访问
 */
@Getter
public class ForbiddenException extends CommonException {
    private final int status = 403;

    public ForbiddenException(String message) {
        super(403, message);
    }
}
