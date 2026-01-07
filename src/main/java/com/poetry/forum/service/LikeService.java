package com.poetry.forum.service;

/**
 * 点赞服务接口
 */
public interface LikeService {

    /**
     * 点赞(幂等操作)
     */
    void like(Long userId, String targetType, Long targetId);

    /**
     * 取消点赞
     */
    void unlike(Long userId, String targetType, Long targetId);

    /**
     * 检查是否已点赞
     */
    boolean isLiked(Long userId, String targetType, Long targetId);
}
