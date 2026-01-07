package com.poetry.forum.controller;

import com.poetry.forum.service.LikeService;
import com.poetry.forum.common.UserContext;
import com.poetry.forum.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 点赞控制器
 */
@RestController
@RequestMapping()
@Slf4j
public class LikeController {

    @Autowired
    private LikeService likeService;

    // ========== 帖子点赞 ==========

    /**
     * 点赞帖子
     */
    @PostMapping("/posts/{id}/like")
    public Result<Void> likePost(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        log.info("收到点赞请求: userId={}, postId={}, 时间={}", userId, id, System.currentTimeMillis());
        likeService.like(userId, "post", id);
        log.info("点赞请求完成: userId={}, postId={}, 时间={}", userId, id, System.currentTimeMillis());
        return Result.success(null);
    }

    /**
     * 取消点赞帖子
     */
    @DeleteMapping("/posts/{id}/like")
    public Result<Void> unlikePost(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        likeService.unlike(userId, "post", id);
        return Result.success(null);
    }

    // ========== 评论点赞 ==========

    /**
     * 点赞评论
     */
    @PostMapping("/comments/{id}/like")
    public Result<Void> likeComment(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        likeService.like(userId, "comment", id);
        return Result.success(null);
    }

    /**
     * 取消点赞评论
     */
    @DeleteMapping("/comments/{id}/like")
    public Result<Void> unlikeComment(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        likeService.unlike(userId, "comment", id);
        return Result.success(null);
    }
}
