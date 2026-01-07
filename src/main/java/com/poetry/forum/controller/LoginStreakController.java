package com.poetry.forum.controller;

import com.poetry.forum.common.Result;
import com.poetry.forum.common.UserContext;
import com.poetry.forum.service.LoginStreakService;
import com.poetry.forum.vo.LoginStreakVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 连续登录Controller
 */
@RestController
@RequestMapping("/login-streak")
@Slf4j
public class LoginStreakController {

    @Autowired
    private LoginStreakService loginStreakService;

    /**
     * 获取当前用户ID
     */
    private Long getCurrentUserId() {
        // TODO: 从JWT token获取
        return UserContext.getUserId();
    }

    @PostMapping("/record")
    public Result<LoginStreakVO> recordLogin() {
        try {
            Long userId = getCurrentUserId();
            LoginStreakVO streak = loginStreakService.recordLogin(userId);
            return Result.success(streak);
        } catch (Exception e) {
            log.error("记录登录失败", e);
            return Result.error(e.getMessage());
        }
    }

    @GetMapping
    public Result<LoginStreakVO> getLoginStreak() {
        try {
            Long userId = getCurrentUserId();
            LoginStreakVO streak = loginStreakService.getLoginStreak(userId);
            return Result.success(streak);
        } catch (Exception e) {
            log.error("获取连续登录信息失败", e);
            return Result.error(e.getMessage());
        }
    }
}
