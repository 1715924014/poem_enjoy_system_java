package com.poetry.forum.controller;

import com.poetry.forum.common.Result;
import com.poetry.forum.common.UserContext;
import com.poetry.forum.dto.AchievementDTO;
import com.poetry.forum.service.AchievementService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 成就Controller
 */
@RestController
@RequestMapping("/achievements")
@Slf4j
public class AchievementController {

    @Autowired
    private AchievementService achievementService;

    /**
     * 获取当前用户ID
     */
    private Long getCurrentUserId() {
        // TODO: 从JWT token获取
        return UserContext.getUserId();
    }

    @GetMapping("/my")
    public Result<List<AchievementDTO>> getMyAchievements() {
        try {
            Long userId = getCurrentUserId();
            List<AchievementDTO> achievements = achievementService.getUserAchievements(userId);
            return Result.success(achievements);
        } catch (Exception e) {
            log.error("获取成就列表失败", e);
            return Result.error(e.getMessage());
        }
    }

    @GetMapping
    public Result<List<AchievementDTO>> getAllAchievements() {
        try {
            List<AchievementDTO> achievements = achievementService.getAllAchievements();
            return Result.success(achievements);
        } catch (Exception e) {
            log.error("获取成就配置失败", e);
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/check")
    public Result<?> checkAchievements(
            @RequestParam String type) {
        try {
            Long userId = getCurrentUserId();

            switch (type.toUpperCase()) {
                case "CREATION":
                    achievementService.checkCreationAchievements(userId);
                    break;
                case "SOCIAL":
                    achievementService.checkSocialAchievements(userId);
                    break;
                case "GAME":
                    achievementService.checkGameAchievements(userId);
                    break;
                case "ACTIVITY":
                    achievementService.checkActivityAchievements(userId);
                    break;
                default:
                    return Result.error("不支持的成就类型");
            }

            return Result.success("成就检查完成");
        } catch (Exception e) {
            log.error("检查成就失败", e);
            return Result.error(e.getMessage());
        }
    }
}
