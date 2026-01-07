package com.poetry.forum.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poetry.forum.dto.request.PostQueryRequest;
import com.poetry.forum.dto.request.CreatePostRequest;
import com.poetry.forum.dto.response.PostDetailVO;
import com.poetry.forum.dto.response.PostListVO;

/**
 * 帖子服务接口
 */
public interface PostService {

    /**
     * 创建帖子
     */
    PostDetailVO createPost(Long userId, CreatePostRequest request);

    /**
     * 更新帖子
     */
    PostDetailVO updatePost(Long userId, Long postId, CreatePostRequest request);

    /**
     * 删除帖子(软删除)
     */
    void deletePost(Long userId, Long postId);

    /**
     * 获取帖子详情
     */
    PostDetailVO getPostById(Long postId);

    /**
     * 获取帖子列表
     */
    Page<PostListVO> getPostList(PostQueryRequest request);

    /**
     * 增加浏览数
     */
    void increaseViewCount(Long postId);

    /**
     * 获取我的帖子列表
     */
    Page<PostListVO> getMyPosts(Long userId, PostQueryRequest request);
}
