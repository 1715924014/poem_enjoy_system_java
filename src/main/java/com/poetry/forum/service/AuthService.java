package com.poetry.forum.service;

import com.poetry.forum.dto.response.LoginResponse;

/**
 * 认证服务接口
 *
 * @author Poetry Forum Team
 * @since 2025-12-29
 */
public interface AuthService {

    /**
     * 手机号登录
     *
     * @param phone 手机号
     * @param code  验证码
     * @return 登录响应
     */
    LoginResponse loginByPhone(String phone, String code);

    /**
     * 刷新token
     *
     * @param refreshToken 刷新令牌
     * @return 新的登录响应
     */
    LoginResponse refreshToken(String refreshToken);

    /**
     * 退出登录
     *
     * @param token 访问令牌
     * @param userId 用户ID
     */
    void logout(String token, Long userId);
}