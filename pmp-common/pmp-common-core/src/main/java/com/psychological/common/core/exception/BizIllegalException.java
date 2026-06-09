package com.psychological.common.core.exception;

import lombok.Getter;

/**
 * 500 - 业务逻辑异常
 * 使用场景：不符合业务规则、业务状态不正确、业务流程异常
 */
@Getter
public class BizIllegalException extends CommonException {
    private final int status = 500;

    public BizIllegalException(String message) {
        super(500, message);
    }
}
