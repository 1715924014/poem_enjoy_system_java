package com.poetry.forum.controller;

import com.poetry.forum.common.Result;
import com.poetry.forum.common.UserContext;
import com.poetry.forum.dto.UserDTO;
import com.poetry.forum.service.BlacklistService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 黑名单Controller
 */
@RestController
@RequestMapping("/blacklist")
@Slf4j
public class BlacklistController {

    @Autowired
    private BlacklistService blacklistService;

    /**
     * 获取当前用户ID
     */
    private Long getCurrentUserId() {
        // TODO: 从JWT token获取
        return UserContext.getUserId();
    }

    @PostMapping("/{blockedUserId}")
    public Result<?> blockUser(
            @PathVariable Long blockedUserId,
            @RequestParam(required = false) String reason) {
        try {
            Long userId = getCurrentUserId();
            blacklistService.blockUser(userId, blockedUserId, reason);
            return Result.success("拉黑成功");
        } catch (Exception e) {
            log.error("拉黑用户失败", e);
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{blockedUserId}")
    public Result<?> unblockUser(
            @PathVariable Long blockedUserId) {
        try {
            Long userId = getCurrentUserId();
            blacklistService.unblockUser(userId, blockedUserId);
            return Result.success("取消拉黑成功");
        } catch (Exception e) {
            log.error("取消拉黑失败", e);
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{blockedUserId}/check")
    public Result<Boolean> isBlocked(
            @PathVariable Long blockedUserId) {
        try {
            Long userId = getCurrentUserId();
            boolean blocked = blacklistService.isBlocked(userId, blockedUserId);
            return Result.success(blocked);
        } catch (Exception e) {
            log.error("检查黑名单失败", e);
            return Result.error(e.getMessage());
        }
    }

    @GetMapping
    public Result<List<UserDTO>> getBlacklist(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        try {
            Long userId = getCurrentUserId();
            List<UserDTO> blacklist = blacklistService.getBlacklist(userId, page, size);
            return Result.success(blacklist);
        } catch (Exception e) {
            log.error("获取黑名单列表失败", e);
            return Result.error(e.getMessage());
        }
    }
}
