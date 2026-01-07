package com.poetry.forum.service;

/**
 * AI诗句生成服务
 */
public interface AIPoemService {

    /**
     * AI生成诗句
     * @param keyword 关键字
     * @param gameId 游戏ID
     * @return 生成的诗句内容
     */
    String generateAIPoem(String keyword, Long gameId);

    /**
     * 触发AI回合(异步)
     * @param gameId 游戏ID
     */
    void triggerAITurn(Long gameId);

    /**
     * 触发AI回合(异步) - 排除指定诗句
     * @param gameId 游戏ID
     * @param excludePoem 需要排除的诗句（通常是用户刚说的）
     */
    void triggerAITurn(Long gameId, String excludePoem);
}
