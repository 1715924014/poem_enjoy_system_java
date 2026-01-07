package com.poetry.forum.service;

/**
 * 短信服务接口
 *
 * @author Poetry Forum Team
 * @since 2025-12-29
 */
public interface SmsService {

    /**
     * 发送登录验证码
     *
     * @param phone 手机号
     */
    void sendLoginCode(String phone);

    /**
     * 发送绑定验证码
     *
     * @param phone 手机号
     */
    void sendBindCode(String phone);

    /**
     * 验证验证码
     *
     * @param phone 手机号
     * @param code  验证码
     * @param type  类型
     * @return true-验证成功 false-验证失败
     */
    boolean verifyCode(String phone, String code, String type);

    /**
     * 检查发送频率限制
     *
     * @param phone 手机号
     * @return true-可以发送 false-发送频繁
     */
    boolean checkSendLimit(String phone);
}