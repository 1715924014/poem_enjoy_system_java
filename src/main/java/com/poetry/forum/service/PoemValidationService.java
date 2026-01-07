package com.poetry.forum.service;

import com.poetry.forum.dto.response.ValidationResultVO;

/**
 * 诗句验证服务
 */
public interface PoemValidationService {

    /**
     * 验证诗句
     * @param content 诗句内容
     * @param keyword 关键字
     * @param gameId 游戏ID
     * @return 验证结果
     */
    ValidationResultVO validatePoem(String content, String keyword, Long gameId);

    /**
     * 检查是否包含关键字
     */
    boolean containsKeyword(String content, String keyword);

    /**
     * 检查诗句是否存在于诗词库
     */
    boolean isPoemExists(String content);

    /**
     * 检查诗句是否已被使用
     */
    boolean isPoemUsed(String content, Long gameId);
}
