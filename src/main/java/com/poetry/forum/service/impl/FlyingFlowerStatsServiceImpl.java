package com.poetry.forum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.poetry.forum.dto.response.GameStatsVO;
import com.poetry.forum.dto.response.UserGameStatsVO;
import com.poetry.forum.entity.FlyingFlowerGame;
import com.poetry.forum.entity.FlyingFlowerPlayer;
import com.poetry.forum.enums.GameStateEnum;
import com.poetry.forum.mapper.FlyingFlowerGameMapper;
import com.poetry.forum.mapper.FlyingFlowerPlayerMapper;
import com.poetry.forum.mapper.FlyingFlowerRoundMapper;
import com.poetry.forum.service.FlyingFlowerStatsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 飞花令游戏统计服务实现
 */
@Service
@Slf4j
public class FlyingFlowerStatsServiceImpl implements FlyingFlowerStatsService {

    @Autowired
    private FlyingFlowerGameMapper gameMapper;

    @Autowired
    private FlyingFlowerPlayerMapper playerMapper;

    @Autowired
    private FlyingFlowerRoundMapper roundMapper;

    @Override
    public UserGameStatsVO getUserStats(Long userId) {
        log.info("查询用户{}的游戏统计", userId);

        UserGameStatsVO stats = new UserGameStatsVO();

        // 1. 查询该用户所有玩家记录
        QueryWrapper<FlyingFlowerPlayer> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        List<FlyingFlowerPlayer> players = playerMapper.selectList(wrapper);

        if (players.isEmpty()) {
            // 用户没有玩过游戏
            stats.setTotalGames(0);
            stats.setAiGames(0);
            stats.setPvpGames(0);
            stats.setWins(0);
            stats.setLosses(0);
            stats.setWinRate(0.0);
            stats.setMaxRounds(0);
            stats.setTotalRounds(0);
            stats.setAvgRounds(0.0);
            stats.setCurrentWinStreak(0);
            stats.setMaxWinStreak(0);
            return stats;
        }

        // 2. 统计基础数据
        stats.setTotalGames(players.size());

        int aiGames = 0;
        int pvpGames = 0;
        int wins = 0;
        int losses = 0;
        int maxRounds = 0;
        int totalRounds = 0;

        for (FlyingFlowerPlayer player : players) {
            // 查询游戏信息
            FlyingFlowerGame game = gameMapper.selectById(player.getGameId());
            if (game == null) {
                continue;
            }

            // 统计AI/PVP场次
            if ("ai".equals(game.getMode())) {
                aiGames++;
            } else if ("pvp".equals(game.getMode())) {
                pvpGames++;
            }

            // 统计胜负
            if (GameStateEnum.FINISHED.getCode().equals(game.getStatus())) {
                if (game.getWinnerId() != null && game.getWinnerId().equals(userId)) {
                    wins++;
                } else {
                    losses++;
                }
            }

            // 统计回合数
            if (game.getCurrentRound() != null) {
                totalRounds += game.getCurrentRound();
                if (game.getCurrentRound() > maxRounds) {
                    maxRounds = game.getCurrentRound();
                }
            }
        }

        stats.setAiGames(aiGames);
        stats.setPvpGames(pvpGames);
        stats.setWins(wins);
        stats.setLosses(losses);

        // 计算胜率
        int finishedGames = wins + losses;
        if (finishedGames > 0) {
            stats.setWinRate((double) wins / finishedGames * 100);
        } else {
            stats.setWinRate(0.0);
        }

        stats.setMaxRounds(maxRounds);
        stats.setTotalRounds(totalRounds);

        // 计算平均回合数
        if (players.size() > 0) {
            stats.setAvgRounds((double) totalRounds / players.size());
        } else {
            stats.setAvgRounds(0.0);
        }

        // 3. 计算连胜数据(需要按时间排序查询)
        List<FlyingFlowerGame> userGames = gameMapper.selectUserGamesOrderByTime(userId);

        int currentWinStreak = 0;
        int maxWinStreak = 0;
        boolean inStreak = true;

        for (FlyingFlowerGame game : userGames) {
            if (GameStateEnum.FINISHED.getCode().equals(game.getStatus())) {
                if (game.getWinnerId() != null && game.getWinnerId().equals(userId)) {
                    // 用户获胜
                    if (inStreak) {
                        currentWinStreak++;
                    } else {
                        inStreak = true;
                        currentWinStreak = 1;
                    }
                    if (currentWinStreak > maxWinStreak) {
                        maxWinStreak = currentWinStreak;
                    }
                } else {
                    // 用户失败
                    inStreak = false;
                    currentWinStreak = 0;
                }
            }
        }

        stats.setCurrentWinStreak(currentWinStreak);
        stats.setMaxWinStreak(maxWinStreak);

        return stats;
    }

    @Override
    public GameStatsVO getGlobalStats() {
        log.info("查询全局游戏统计");

        GameStatsVO stats = new GameStatsVO();

        // 1. 总游戏场次
        QueryWrapper<FlyingFlowerGame> totalWrapper = new QueryWrapper<>();
        totalWrapper.isNotNull("id");
        stats.setTotalGames(gameMapper.selectCount(totalWrapper));

        // 2. 进行中的游戏
        QueryWrapper<FlyingFlowerGame> playingWrapper = new QueryWrapper<>();
        playingWrapper.eq("status", GameStateEnum.PLAYING.getCode());
        stats.setPlayingGames(gameMapper.selectCount(playingWrapper));

        // 3. AI模式场次
        QueryWrapper<FlyingFlowerGame> aiWrapper = new QueryWrapper<>();
        aiWrapper.eq("mode", "ai");
        stats.setAiGames(gameMapper.selectCount(aiWrapper));

        // 4. PVP模式场次
        QueryWrapper<FlyingFlowerGame> pvpWrapper = new QueryWrapper<>();
        pvpWrapper.eq("mode", "pvp");
        stats.setPvpGames(gameMapper.selectCount(pvpWrapper));

        // 5. 今日游戏场次
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = todayStart.plusDays(1);

        QueryWrapper<FlyingFlowerGame> todayWrapper = new QueryWrapper<>();
        todayWrapper.ge("created_at", todayStart)
                   .lt("created_at", todayEnd);
        stats.setTodayGames(gameMapper.selectCount(todayWrapper));

        // 6. 完成原因统计
        GameStatsVO.FinishReasonStats finishReasonStats = new GameStatsVO.FinishReasonStats();

        // 诗句无效
        QueryWrapper<FlyingFlowerGame> invalidWrapper = new QueryWrapper<>();
        invalidWrapper.eq("finish_reason", "invalid_poem");
        finishReasonStats.setInvalidPoem(gameMapper.selectCount(invalidWrapper));

        // 超时
        QueryWrapper<FlyingFlowerGame> timeoutWrapper = new QueryWrapper<>();
        timeoutWrapper.eq("finish_reason", "timeout");
        finishReasonStats.setTimeout(gameMapper.selectCount(timeoutWrapper));

        // 正常完成
        QueryWrapper<FlyingFlowerGame> normalWrapper = new QueryWrapper<>();
        normalWrapper.eq("finish_reason", "normal");
        finishReasonStats.setNormal(gameMapper.selectCount(normalWrapper));

        // 放弃
        QueryWrapper<FlyingFlowerGame> surrenderWrapper = new QueryWrapper<>();
        surrenderWrapper.eq("finish_reason", "surrender");
        finishReasonStats.setSurrender(gameMapper.selectCount(surrenderWrapper));

        stats.setFinishReasonStats(finishReasonStats);

        return stats;
    }

    @Override
    public void updateUserStats(Long userId, Boolean isWin, Integer rounds, String mode) {
        // 统计数据通过查询计算,不需要单独存储
        // 该接口可以用于触发缓存更新等操作
        log.info("更新用户统计:userId={}, isWin={}, rounds={}, mode={}",
                 userId, isWin, rounds, mode);

        // TODO: 清除用户统计缓存
        // cacheManager.evict("userStats", userId);
    }

    @Override
    public void incrementGlobalStats(String mode, String finishReason) {
        // 统计数据通过查询计算,不需要单独存储
        log.info("增加全局统计:mode={}, finishReason={}", mode, finishReason);

        // TODO: 清除全局统计缓存
        // cacheManager.evict("globalStats");
    }
}
