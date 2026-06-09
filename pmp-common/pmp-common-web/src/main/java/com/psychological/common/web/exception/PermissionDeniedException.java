package com.psychological.common.web.exception;

import com.psychological.common.core.exception.CommonException;

public class PermissionDeniedException extends CommonException {
    public PermissionDeniedException(String message) {
        super(403, message);
    }

    @Override
    public int getStatus() {
        return 403;
    }
}
