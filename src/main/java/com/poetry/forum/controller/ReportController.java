package com.poetry.forum.controller;

import com.poetry.forum.annotation.RequirePermission;
import com.poetry.forum.common.Result;
import com.poetry.forum.common.UserContext;
import com.poetry.forum.entity.Report;
import com.poetry.forum.service.ReportService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 举报Controller
 *
 * @author Poetry Forum Team
 * @since 2025-12-31
 */
@RestController
@RequestMapping("/reports")
@Slf4j
public class ReportController {

    @Autowired
    private ReportService reportService;

    /**
     * 获取当前用户ID
     * 测试环境下，如果未登录则使用默认测试用户ID=1
     */
    private Long getCurrentUserId() {
        Long userId = UserContext.getUserId();
        // For testing: use default test user if not authenticated
        if (userId == null) {
            userId = 1L; // Default test user
        }
        return userId;
    }

    /**
     * 创建举报
     */
    @PostMapping
    public Result<?> createReport(
            @RequestParam String targetType,
            @RequestParam Long targetId,
            @RequestParam String reason,
            @RequestParam(required = false) String description) {
        try {
            Long reporterId = getCurrentUserId();

            // 检查是否可以举报
            if (!reportService.canReport(reporterId, targetType, targetId)) {
                return Result.error("您已经举报过该内容");
            }

            reportService.createReport(reporterId, targetType, targetId, reason, description);
            return Result.success("举报成功");
        } catch (Exception e) {
            log.error("创建举报失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取待处理的举报列表
     * 需要admin或moderator权限
     */
    @GetMapping("/pending")
    @RequirePermission(value = {"admin", "moderator", "super_admin"}, description = "查看待处理举报")
    public Result<List<Report>> getPendingReports(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        try {
            List<Report> reports = reportService.getPendingReports(page, size);
            return Result.success(reports);
        } catch (Exception e) {
            log.error("获取待处理举报列表失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 处理举报
     * 需要admin或moderator权限
     */
    @PutMapping("/{id}/handle")
    @RequirePermission(value = {"admin", "moderator", "super_admin"}, description = "处理举报")
    public Result<?> handleReport(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String handleResult) {
        try {
            Long handlerId = getCurrentUserId();
            reportService.handleReport(id, handlerId, status, handleResult);
            return Result.success("处理成功");
        } catch (Exception e) {
            log.error("处理举报失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取我的举报列表
     */
    @GetMapping("/my")
    public Result<List<Report>> getMyReports(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        try {
            Long reporterId = getCurrentUserId();
            List<Report> reports = reportService.getMyReports(reporterId, page, size);
            return Result.success(reports);
        } catch (Exception e) {
            log.error("获取我的举报列表失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 检查是否可以举报
     */
    @GetMapping("/can-report")
    public Result<Boolean> canReport(
            @RequestParam String targetType,
            @RequestParam Long targetId) {
        try {
            Long reporterId = getCurrentUserId();
            boolean canReport = reportService.canReport(reporterId, targetType, targetId);
            return Result.success(canReport);
        } catch (Exception e) {
            log.error("检查举报权限失败", e);
            return Result.error(e.getMessage());
        }
    }
}
