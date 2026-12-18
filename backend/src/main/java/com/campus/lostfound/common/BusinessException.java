package com.campus.lostfound.common;

import lombok.Getter;

/**
 * 业务异常：用于抛出用户可读的业务错误文案
 */
@Getter
public class BusinessException extends RuntimeException {

    private final Integer code;

    public BusinessException(String message) {
        super(message);
        this.code = 400;
    }

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }
}
