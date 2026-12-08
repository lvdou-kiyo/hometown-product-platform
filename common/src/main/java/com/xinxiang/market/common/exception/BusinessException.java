package com.xinxiang.market.common.exception;

import com.xinxiang.market.common.api.ResultCode;

public class BusinessException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private final ResultCode code;

    public BusinessException(ResultCode code) {
        super(code.getMessage());
        this.code = code;
    }

    public BusinessException(ResultCode code, String message) {
        super(message);
        this.code = code;
    }

    public ResultCode getCode() {
        return code;
    }
}
