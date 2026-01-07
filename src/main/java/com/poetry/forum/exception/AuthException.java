package com.poetry.forum.exception;

/**
 * 认证异常类
 *
 * @author Poetry Forum Team
 * @since 2025-12-29
 */
public class AuthException extends BusinessException {

    public AuthException(String message) {
        super(401, message);
    }

    public AuthException(Integer code, String message) {
        super(code, message);
    }
}