package com.poetry.forum.controller;

import com.poetry.forum.common.Constants;
import com.poetry.forum.common.Result;
import com.poetry.forum.common.UserContext;
import com.poetry.forum.dto.request.PhoneLoginRequest;
import com.poetry.forum.dto.response.LoginResponse;
import com.poetry.forum.service.AuthService;
import com.poetry.forum.service.LoginHistoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

/**
 * 认证控制器
 *
 * @author Poetry Forum Team
 * @since 2025-12-29
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@Validated
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private LoginHistoryService loginHistoryService;

    /**
     * 手机号登录
     *
     * @param request  登录请求
     * @param httpRequest HttpServletRequest
     * @return LoginResponse
     */
    @PostMapping("/phone/login")
    public Result<LoginResponse> loginByPhone(@RequestBody @Valid PhoneLoginRequest request,
                                              HttpServletRequest httpRequest) {
        log.info("手机号登录请求: phone={}", request.getPhone());

        // 执行登录
        LoginResponse response = authService.loginByPhone(request.getPhone(), request.getCode());

        // 记录登录历史
        try {
            loginHistoryService.recordLogin(response.getUserId(),
                    Constants.LoginType.PHONE, httpRequest);
        } catch (Exception e) {
            log.error("记录登录历史失败", e);
        }

        log.info("登录成功: userId={}, username={}, isNewUser={}",
                response.getUserId(), response.getUsername(), response.getIsNewUser());

        return Result.success(response);
    }

    /**
     * 刷新Token
     *
     * @param refreshToken 刷新令牌
     * @return LoginResponse
     */
    @PostMapping("/refresh")
    public Result<LoginResponse> refreshToken(@RequestHeader("Refresh-Token") String refreshToken) {
        log.info("刷新Token请求");

        LoginResponse response = authService.refreshToken(refreshToken);

        log.info("Token刷新成功: userId={}", response.getUserId());

        return Result.success(response);
    }

    /**
     * 退出登录
     *
     * @param token Token
     */
    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader(value = "Authorization", required = false) String token) {
        Long userId = UserContext.getUserId();

        if (token != null && token.startsWith(Constants.TOKEN_PREFIX)) {
            token = token.substring(Constants.TOKEN_PREFIX.length());
        }

        log.info("退出登录请求: userId={}", userId);

        authService.logout(token, userId);

        // 清除ThreadLocal
        UserContext.clear();

        return Result.success(null);
    }
}