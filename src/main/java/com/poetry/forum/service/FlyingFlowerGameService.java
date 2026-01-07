package com.poetry.forum.service;

import com.poetry.forum.dto.request.CreateGameRequest;
import com.poetry.forum.dto.response.GameDetailVO;

/**
 * 飞花令游戏服务
 */
public interface FlyingFlowerGameService {

    /**
     * 创建AI模式游戏
     */
    GameDetailVO createAIGame(Long userId, String keyword);

    /**
     * 创建PVP模式游戏
     */
    GameDetailVO createPVPGame(Long userId, String keyword);

    /**
     * 通过房间号加入游戏
     */
    GameDetailVO joinGameByCode(Long userId, String roomCode);

    /**
     * 获取游戏详情
     */
    GameDetailVO getGameById(Long gameId);
}
