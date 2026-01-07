package com.poetry.forum.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poetry.forum.dto.request.CreatePostRequest;
import com.poetry.forum.dto.request.PostQueryRequest;
import com.poetry.forum.dto.response.PostDetailVO;
import com.poetry.forum.dto.response.PostListVO;
import com.poetry.forum.service.PostService;
import com.poetry.forum.common.UserContext;
import com.poetry.forum.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 帖子控制器
 */
@RestController
@RequestMapping("/posts")
@Slf4j
@Validated
public class PostController {

    @Autowired
    private PostService postService;

    /**
     * 创建帖子
     */
    @PostMapping
    public Result<PostDetailVO> createPost(@RequestBody @Valid CreatePostRequest request) {
        Long userId = UserContext.getUserId();
        PostDetailVO vo = postService.createPost(userId, request);
        return Result.success(vo);
    }

    /**
     * 更新帖子
     */
    @PutMapping("/{id}")
    public Result<PostDetailVO> updatePost(
            @PathVariable Long id,
            @RequestBody @Valid CreatePostRequest request) {
        Long userId = UserContext.getUserId();
        PostDetailVO vo = postService.updatePost(userId, id, request);
        return Result.success(vo);
    }

    /**
     * 删除帖子
     */
    @DeleteMapping("/{id}")
    public Result<Void> deletePost(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        postService.deletePost(userId, id);
        return Result.success(null);
    }

    /**
     * 获取帖子列表
     */
    @GetMapping
    public Result<Page<PostListVO>> getPostList(@Valid PostQueryRequest request) {
        Page<PostListVO> result = postService.getPostList(request);
        return Result.success(result);
    }

    /**
     * 获取我的帖子列表
     */
    @GetMapping("/my")
    public Result<Page<PostListVO>> getMyPosts(@Valid PostQueryRequest request) {
        Long userId = UserContext.getUserId();
        Page<PostListVO> result = postService.getMyPosts(userId, request);
        return Result.success(result);
    }

    /**
     * 获取帖子详情
     */
    @GetMapping("/{id}")
    public Result<PostDetailVO> getPostById(@PathVariable Long id) {
        PostDetailVO vo = postService.getPostById(id);
        return Result.success(vo);
    }
}
