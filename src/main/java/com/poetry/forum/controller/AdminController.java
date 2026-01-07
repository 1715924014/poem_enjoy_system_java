package com.poetry.forum.controller;

import com.poetry.forum.annotation.RequirePermission;
import com.poetry.forum.common.Result;
import com.poetry.forum.common.UserContext;
import com.poetry.forum.dto.UserDTO;
import com.poetry.forum.service.AdminService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理员Controller
 *
 * @author Poetry Forum Team
 * @since 2025-12-31
 */
@RestController
@RequestMapping("/admin")
@Slf4j
public class AdminController {

    @Autowired
    private AdminService adminService;

    /**
     * 获取当前用户ID
     */
    private Long getCurrentUserId() {
        return UserContext.getUserId();
    }

    /**
     * 设置用户角色
     * 需要admin或super_admin权限
     */
    @PutMapping("/users/{userId}/role")
    @RequirePermission(value = {"admin", "super_admin"}, description = "设置用户角色")
    public Result<?> setUserRole(
            @PathVariable Long userId,
            @RequestParam String role) {
        try {
            Long operatorId = getCurrentUserId();
            adminService.setUserRole(operatorId, userId, role);
            return Result.success("角色设置成功");
        } catch (Exception e) {
            log.error("设置用户角色失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 设置用户状态(禁用/启用)
     * 需要admin或super_admin权限
     */
    @PutMapping("/users/{userId}/status")
    @RequirePermission(value = {"admin", "super_admin"}, description = "设置用户状态")
    public Result<?> setUserStatus(
            @PathVariable Long userId,
            @RequestParam Integer status) {
        try {
            Long operatorId = getCurrentUserId();
            adminService.setUserStatus(operatorId, userId, status);
            return Result.success("状态设置成功");
        } catch (Exception e) {
            log.error("设置用户状态失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取管理员列表
     * 需要admin或super_admin权限
     */
    @GetMapping("/users/admins")
    @RequirePermission(value = {"admin", "super_admin"}, description = "获取管理员列表")
    public Result<List<UserDTO>> getAdminList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        try {
            List<UserDTO> admins = adminService.getAdminList(page, size);
            return Result.success(admins);
        } catch (Exception e) {
            log.error("获取管理员列表失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取版主列表
     * 需要admin或super_admin权限
     */
    @GetMapping("/users/moderators")
    @RequirePermission(value = {"admin", "super_admin"}, description = "获取版主列表")
    public Result<List<UserDTO>> getModeratorList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        try {
            List<UserDTO> moderators = adminService.getModeratorList(page, size);
            return Result.success(moderators);
        } catch (Exception e) {
            log.error("获取版主列表失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 检查权限
     * 用于前端判断是否显示某些按钮
     */
    @GetMapping("/permission/check")
    public Result<Boolean> checkPermission(@RequestParam String role) {
        try {
            Long userId = getCurrentUserId();
            boolean hasPermission = adminService.checkPermission(userId, role);
            return Result.success(hasPermission);
        } catch (Exception e) {
            log.error("检查权限失败", e);
            return Result.error(e.getMessage());
        }
    }
}
