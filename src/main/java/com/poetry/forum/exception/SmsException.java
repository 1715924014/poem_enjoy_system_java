package com.poetry.forum.exception;

/**
 * 短信异常类
 *
 * @author Poetry Forum Team
 * @since 2025-12-29
 */
public class SmsException extends BusinessException {

    public SmsException(String message) {
        super(40002, message);
    }

    public SmsException(Integer code, String message) {
        super(code, message);
    }
}