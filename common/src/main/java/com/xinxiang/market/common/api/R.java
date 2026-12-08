package com.xinxiang.market.common.api;

import java.io.Serializable;
import java.time.Instant;

public class R<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    private int code;
    private String message;
    private T data;
    private long timestamp;

    public R() {
        this.timestamp = Instant.now().toEpochMilli();
    }

    public static <T> R<T> success(T data) {
        R<T> result = new R<>();
        result.code = ResultCode.SUCCESS.getCode();
        result.message = ResultCode.SUCCESS.getMessage();
        result.data = data;
        return result;
    }

    public static <T> R<T> success() {
        return success(null);
    }

    public static <T> R<T> fail(ResultCode code, String message) {
        R<T> result = new R<>();
        result.code = code.getCode();
        result.message = message == null ? code.getMessage() : message;
        return result;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public T getData() {
        return data;
    }

    public long getTimestamp() {
        return timestamp;
    }
}
