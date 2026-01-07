package com.poetry.forum.service;

import com.poetry.forum.vo.LoginStreakVO;

/**
 * 连续登录服务接口
 */
public interface LoginStreakService {

    /**
     * 记录登录
     */
    LoginStreakVO recordLogin(Long userId);

    /**
     * 获取用户连续登录信息
     */
    LoginStreakVO getLoginStreak(Long userId);

    /**
     * 检查并更新连续登录(每日任务调用)
     */
    void checkAndUpdateStreak(Long userId);
}
