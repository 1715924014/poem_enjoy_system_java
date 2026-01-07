package com.poetry.forum.service;

import javax.servlet.http.HttpServletRequest;

/**
 * 登录历史服务接口
 *
 * @author Poetry Forum Team
 * @since 2025-12-29
 */
public interface LoginHistoryService {

    /**
     * 记录登录历史
     *
     * @param userId     用户ID
     * @param loginType  登录方式
     * @param request    HttpServletRequest
     */
    void recordLogin(Long userId, String loginType, HttpServletRequest request);

    /**
     * 记录登录失败
     *
     * @param phone      手机号
     * @param loginType  登录方式
     * @param request    HttpServletRequest
     */
    void recordLoginFailure(String phone, String loginType, HttpServletRequest request);
}