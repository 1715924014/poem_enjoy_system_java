package com.poetry.forum.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poetry.forum.entity.FlyingFlowerRound;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 飞花令游戏回合Mapper
 */
@Mapper
public interface FlyingFlowerRoundMapper extends BaseMapper<FlyingFlowerRound> {

    /**
     * 查询游戏的所有回合记录
     */
    List<FlyingFlowerRound> selectByGameId(@Param("gameId") Long gameId);

    /**
     * 查询游戏最近的N条回合记录
     */
    List<FlyingFlowerRound> selectRecentRounds(@Param("gameId") Long gameId, @Param("limit") Integer limit);
}
