package com.poetry.forum.controller;

import com.poetry.forum.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 测试控制器
 * 用于验证项目是否正常启动
 *
 * @author Poetry Forum Team
 * @since 2025-12-29
 */
@Slf4j
@RestController
@RequestMapping("/test")
public class TestController {

    /**
     * 健康检查接口
     */
    @GetMapping("/health")
    public Result<Map<String, Object>> health() {
        Map<String, Object> data = new HashMap<>();
        data.put("status", "UP");
        data.put("service", "poetry-forum");
        data.put("time", LocalDateTime.now());
        data.put("message", "诗词赏析平台运行正常");

        return Result.success(data);
    }

    /**
     * 测试接口
     */
    @GetMapping("/hello")
    public Result<String> hello() {
        return Result.success("欢迎使用诗词赏析平台!");
    }

    /**
     * 获取系统信息
     */
    @GetMapping("/info")
    public Result<Map<String, Object>> info() {
        Map<String, Object> info = new HashMap<>();
        info.put("projectName", "诗词赏析平台");
        info.put("version", "1.0.0");
        info.put("author", "Poetry Forum Team");
        info.put("javaVersion", System.getProperty("java.version"));
        info.put("osName", System.getProperty("os.name"));
        info.put("osVersion", System.getProperty("os.version"));

        return Result.success(info);
    }
}