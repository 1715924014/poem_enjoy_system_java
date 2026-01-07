package com.poetry.forum.controller;

import com.poetry.forum.common.Result;
import com.poetry.forum.common.UserContext;
import com.poetry.forum.service.UserFollowService;
import com.poetry.forum.vo.UserFollowVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户关注Controller
 */
@RestController
@RequestMapping("/users")
@Slf4j
public class UserFollowController {

    @Autowired
    private UserFollowService userFollowService;

    /**
     * 获取当前用户ID(临时方法,实际应从JWT token获取)
     */
    private Long getCurrentUserId() {
        // TODO: 从JWT token获取
        return UserContext.getUserId();
    }

    @PostMapping("/{userId}/follow")
    public Result<?> followUser(@PathVariable Long userId) {
        try {
            Long currentUserId = getCurrentUserId();
            userFollowService.followUser(currentUserId, userId);
            return Result.success("关注成功");
        } catch (Exception e) {
            log.error("关注用户失败", e);
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{userId}/follow")
    public Result<?> unfollowUser(@PathVariable Long userId) {
        try {
            Long currentUserId = getCurrentUserId();
            userFollowService.unfollowUser(currentUserId, userId);
            return Result.success("取消关注成功");
        } catch (Exception e) {
            log.error("取消关注失败", e);
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{userId}/follow/check")
    public Result<Boolean> checkFollowing(@PathVariable Long userId) {
        try {
            Long currentUserId = getCurrentUserId();
            boolean isFollowing = userFollowService.isFollowing(currentUserId, userId);
            return Result.success(isFollowing);
        } catch (Exception e) {
            log.error("检查关注状态失败", e);
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/following")
    public Result<List<UserFollowVO>> getFollowing(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        try {
            Long currentUserId = getCurrentUserId();
            List<UserFollowVO> following = userFollowService.getFollowingList(currentUserId, page, size);
            return Result.success(following);
        } catch (Exception e) {
            log.error("获取关注列表失败", e);
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/followers")
    public Result<List<UserFollowVO>> getFollowers(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        try {
            Long currentUserId = getCurrentUserId();
            List<UserFollowVO> followers = userFollowService.getFollowersList(currentUserId, page, size);
            return Result.success(followers);
        } catch (Exception e) {
            log.error("获取粉丝列表失败", e);
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/mutual-follow")
    public Result<List<UserFollowVO>> getMutualFollow(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        try {
            Long currentUserId = getCurrentUserId();
            List<UserFollowVO> mutualFollow = userFollowService.getMutualFollowList(currentUserId, page, size);
            return Result.success(mutualFollow);
        } catch (Exception e) {
            log.error("获取互关列表失败", e);
            return Result.error(e.getMessage());
        }
    }
}
