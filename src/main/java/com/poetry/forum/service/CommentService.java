package com.poetry.forum.service;

import com.poetry.forum.dto.request.CreateCommentRequest;
import com.poetry.forum.dto.response.CommentListResult;
import com.poetry.forum.dto.response.CommentVO;

/**
 * 评论服务接口
 */
public interface CommentService {

    /**
     * 创建评论
     */
    CommentVO createComment(Long userId, Long postId, CreateCommentRequest request);

    /**
     * 删除评论(软删除+级联)
     */
    void deleteComment(Long userId, Long commentId);

    /**
     * 获取帖子的评论列表(两层结构)
     */
    CommentListResult getCommentList(Long postId, Integer page, Integer pageSize);
}
