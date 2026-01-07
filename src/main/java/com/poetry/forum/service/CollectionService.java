package com.poetry.forum.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poetry.forum.dto.response.PoemListVO;
import com.poetry.forum.entity.UserCollection;

/**
 * 收藏服务接口
 */
public interface CollectionService {

    /**
     * 收藏诗词
     * @param userId 用户ID
     * @param poemId 诗词ID
     */
    void collectPoem(Long userId, Long poemId);

    /**
     * 取消收藏诗词
     * @param userId 用户ID
     * @param poemId 诗词ID
     */
    void uncollectPoem(Long userId, Long poemId);

    /**
     * 检查是否已收藏诗词
     * @param userId 用户ID
     * @param poemId 诗词ID
     * @return 是否已收藏
     */
    boolean isCollected(Long userId, Long poemId);

    /**
     * 获取用户收藏列表
     * @param userId 用户ID
     * @param page 页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    Page<PoemListVO> getUserCollections(Long userId, Integer page, Integer pageSize);

    /**
     * 通用收藏方法
     * @param userId 用户ID
     * @param targetType 目标类型(poem/post/work)
     * @param targetId 目标ID
     */
    void collect(Long userId, String targetType, Long targetId);

    /**
     * 通用取消收藏方法
     * @param userId 用户ID
     * @param targetType 目标类型(poem/post/work)
     * @param targetId 目标ID
     */
    void uncollect(Long userId, String targetType, Long targetId);

    /**
     * 通用检查是否已收藏
     * @param userId 用户ID
     * @param targetType 目标类型(poem/post/work)
     * @param targetId 目标ID
     * @return 是否已收藏
     */
    boolean isCollected(Long userId, String targetType, Long targetId);
}
