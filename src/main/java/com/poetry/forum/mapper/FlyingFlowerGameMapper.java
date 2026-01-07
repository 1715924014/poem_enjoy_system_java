package com.poetry.forum.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poetry.forum.entity.FlyingFlowerGame;
import com.poetry.forum.entity.FlyingFlowerPlayer;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 飞花令游戏Mapper
 */
@Mapper
public interface FlyingFlowerGameMapper extends BaseMapper<FlyingFlowerGame> {

    /**
     * 根据房间号查询游戏
     */
    FlyingFlowerGame selectByRoomCode(@Param("roomCode") String roomCode);

    /**
     * 更新最后操作时间
     */
    void updateLastActionTime(@Param("gameId") Long gameId);

    /**
     * 查询游戏的玩家列表
     */
    List<FlyingFlowerPlayer> selectPlayersByGameId(@Param("gameId") Long gameId);

    /**
     * 查询用户的所有游戏(按时间排序)
     */
    List<FlyingFlowerGame> selectUserGamesOrderByTime(@Param("userId") Long userId);
}
