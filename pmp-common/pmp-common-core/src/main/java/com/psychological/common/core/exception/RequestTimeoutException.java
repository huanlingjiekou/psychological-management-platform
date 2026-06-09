package com.psychological.common.core.exception;

import lombok.Getter;

/**
 * 408 - 请求超时
 * 使用场景：远程调用超时、接口响应超时、资源加载超时
 */
@Getter
public class RequestTimeoutException extends CommonException {
    private final int status = 408;

    public RequestTimeoutException(String message) {
        super(408, message);
    }
}
