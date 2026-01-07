package com.poetry.forum.controller;

import com.poetry.forum.dto.request.CreateWorkRequest;
import com.poetry.forum.dto.response.WorkDetailVO;
import com.poetry.forum.dto.response.WorkListVO;
import com.poetry.forum.common.PageResult;
import com.poetry.forum.common.Result;
import com.poetry.forum.common.UserContext;
import com.poetry.forum.service.CollectionService;
import com.poetry.forum.service.LikeService;
import com.poetry.forum.service.WorkService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 作品控制器
 */
@RestController
@RequestMapping("/works")
@Slf4j
@Validated
public class WorkController {

    @Autowired
    private WorkService workService;

    @Autowired
    private LikeService likeService;

    @Autowired
    private CollectionService collectionService;

    /**
     * 创建作品
     */
    @PostMapping
    public Result<WorkDetailVO> createWork(@RequestBody @Valid CreateWorkRequest request) {
        Long userId = UserContext.getUserId();
        WorkDetailVO vo = workService.createWork(userId, request);
        return Result.success(vo);
    }

    /**
     * 更新作品
     */
    @PutMapping("/{id}")
    public Result<WorkDetailVO> updateWork(
            @PathVariable Long id,
            @RequestBody @Valid CreateWorkRequest request) {
        Long userId = UserContext.getUserId();
        WorkDetailVO vo = workService.updateWork(userId, id, request);
        return Result.success(vo);
    }

    /**
     * 删除作品
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteWork(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        workService.deleteWork(userId, id);
        return Result.success(null);
    }

    /**
     * 发布草稿
     */
    @PostMapping("/{id}/publish")
    public Result<WorkDetailVO> publishWork(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        WorkDetailVO vo = workService.publishWork(userId, id);
        return Result.success(vo);
    }

    /**
     * 获取作品详情
     */
    @GetMapping("/{id}")
    public Result<WorkDetailVO> getWorkById(@PathVariable Long id) {
        WorkDetailVO vo = workService.getWorkById(id);
        return Result.success(vo);
    }

    /**
     * 获取当前用户的作品列表
     */
    @GetMapping
    public Result<PageResult<WorkListVO>> getMyWorks(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        Long userId = UserContext.getUserId();
        PageResult<WorkListVO> result = workService.getWorkList(userId, status, page, pageSize);
        return Result.success(result);
    }

    /**
     * 获取指定用户的作品列表(只返回已发布)
     */
    @GetMapping("/user/{userId}")
    public Result<PageResult<WorkListVO>> getUserWorks(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        PageResult<WorkListVO> result = workService.getWorkList(userId, "published", page, pageSize);
        return Result.success(result);
    }

    /**
     * 获取公开作品列表
     */
    @GetMapping("/public")
    public Result<PageResult<WorkListVO>> getPublicWorks(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        PageResult<WorkListVO> result = workService.getPublicWorks(page, pageSize);
        return Result.success(result);
    }

    /**
     * 点赞作品
     */
    @PostMapping("/{id}/like")
    public Result<Void> likeWork(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        likeService.like(userId, "work", id);
        return Result.success(null);
    }

    /**
     * 取消点赞
     */
    @DeleteMapping("/{id}/like")
    public Result<Void> unlikeWork(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        likeService.unlike(userId, "work", id);
        return Result.success(null);
    }

    /**
     * 收藏作品
     */
    @PostMapping("/{id}/collect")
    public Result<Void> collectWork(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        collectionService.collect(userId, "work", id);
        return Result.success(null);
    }

    /**
     * 取消收藏
     */
    @DeleteMapping("/{id}/collect")
    public Result<Void> uncollectWork(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        collectionService.uncollect(userId, "work", id);
        return Result.success(null);
    }
}
