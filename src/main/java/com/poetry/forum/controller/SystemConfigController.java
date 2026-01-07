package com.poetry.forum.controller;

import com.poetry.forum.annotation.RequirePermission;
import com.poetry.forum.common.Result;
import com.poetry.forum.entity.SystemConfig;
import com.poetry.forum.service.SystemConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 系统配置Controller
 *
 * @author Poetry Forum Team
 * @since 2025-12-31
 */
@RestController
@RequestMapping("/system/config")
@Slf4j
public class SystemConfigController {

    @Autowired
    private SystemConfigService systemConfigService;

    /**
     * 获取所有公开配置(前端可访问)
     */
    @GetMapping("/public")
    public Result<Map<String, String>> getPublicConfigs() {
        try {
            Map<String, String> configs = systemConfigService.getPublicConfigs();
            return Result.success(configs);
        } catch (Exception e) {
            log.error("获取公开配置失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取所有配置(需要管理员权限)
     */
    @GetMapping("/all")
    @RequirePermission(value = {"admin", "super_admin"}, description = "获取所有配置")
    public Result<List<SystemConfig>> getAllConfigs() {
        try {
            List<SystemConfig> configs = systemConfigService.getAllConfigs();
            return Result.success(configs);
        } catch (Exception e) {
            log.error("获取所有配置失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取指定分组的配置
     */
    @GetMapping("/group/{groupName}")
    @RequirePermission(value = {"admin", "super_admin"}, description = "获取配置分组")
    public Result<List<SystemConfig>> getConfigsByGroup(@PathVariable String groupName) {
        try {
            List<SystemConfig> configs = systemConfigService.getConfigsByGroup(groupName);
            return Result.success(configs);
        } catch (Exception e) {
            log.error("获取配置分组失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新配置(需要管理员权限)
     */
    @PutMapping("/{configKey}")
    @RequirePermission(value = {"admin", "super_admin"}, description = "更新配置")
    public Result<?> updateConfig(
            @PathVariable String configKey,
            @RequestParam String configValue) {
        try {
            systemConfigService.updateConfig(configKey, configValue);
            return Result.success("配置更新成功");
        } catch (Exception e) {
            log.error("更新配置失败", e);
            return Result.error(e.getMessage());
        }
    }
}
