package com.poetry.forum.service;

import com.poetry.forum.dto.request.SubmitPoemRequest;
import com.poetry.forum.dto.response.RoundVO;

/**
 * 飞花令回合服务
 */
public interface FlyingFlowerRoundService {

    /**
     * 提交诗句
     */
    RoundVO submitPoem(Long userId, Long gameId, SubmitPoemRequest request);

    /**
     * 获取当前回合信息
     */
    Object getCurrentRoundInfo(Long gameId);
}
