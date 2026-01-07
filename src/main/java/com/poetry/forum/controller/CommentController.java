package com.poetry.forum.controller;

import com.poetry.forum.dto.request.CreateCommentRequest;
import com.poetry.forum.dto.response.CommentListResult;
import com.poetry.forum.dto.response.CommentVO;
import com.poetry.forum.service.CommentService;
import com.poetry.forum.common.UserContext;
import com.poetry.forum.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 评论控制器
 */
@RestController
@RequestMapping()
@Slf4j
@Validated
public class CommentController {

    @Autowired
    private CommentService commentService;

    /**
     * 创建评论
     */
    @PostMapping("/posts/{postId}/comments")
    public Result<CommentVO> createComment(
            @PathVariable Long postId,
            @RequestBody @Valid CreateCommentRequest request) {
        Long userId = UserContext.getUserId();
        CommentVO vo = commentService.createComment(userId, postId, request);
        return Result.success(vo);
    }

    /**
     * 删除评论
     */
    @DeleteMapping("/comments/{id}")
    public Result<Void> deleteComment(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        commentService.deleteComment(userId, id);
        return Result.success(null);
    }

    /**
     * 获取帖子的评论列表
     */
    @GetMapping("/posts/{postId}/comments")
    public Result<CommentListResult> getCommentList(
            @PathVariable Long postId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        CommentListResult result = commentService.getCommentList(postId, page, pageSize);
        return Result.success(result);
    }
}
