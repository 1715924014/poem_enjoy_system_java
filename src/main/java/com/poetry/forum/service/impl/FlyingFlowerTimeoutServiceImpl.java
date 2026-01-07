package com.poetry.forum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.poetry.forum.entity.FlyingFlowerGame;
import com.poetry.forum.enums.FinishReasonEnum;
import com.poetry.forum.enums.GameStateEnum;
import com.poetry.forum.mapper.FlyingFlowerGameMapper;
import com.poetry.forum.service.FlyingFlowerTimeoutService;
import com.poetry.forum.websocket.GameWebSocketHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 飞花令游戏超时处理服务实现
 */
@Service
@Slf4j
public class FlyingFlowerTimeoutServiceImpl implements FlyingFlowerTimeoutService {

    @Autowired
    private FlyingFlowerGameMapper gameMapper;

    @Autowired
    private GameWebSocketHandler webSocketHandler;

    /**
     * 超时时间(秒)
     */
    private static final long TIMEOUT_SECONDS = 60;

    @Override
    @Scheduled(fixedRate = 10000) // 每10秒执行一次
    public void checkTimeoutGames() {
        log.debug("开始检查超时游戏...");

        // 1. 查询所有进行中的游戏
        QueryWrapper<FlyingFlowerGame> wrapper = new QueryWrapper<>();
        wrapper.eq("status", GameStateEnum.PLAYING.getCode());

        List<FlyingFlowerGame> playingGames = gameMapper.selectList(wrapper);

        if (playingGames.isEmpty()) {
            log.debug("没有进行中的游戏");
            return;
        }

        log.info("找到{}个进行中的游戏", playingGames.size());

        // 2. 检查每个游戏是否超时
        for (FlyingFlowerGame game : playingGames) {
            if (isGameTimeout(game.getId())) {
                log.warn("游戏{}已超时,最后操作时间:{}", game.getId(), game.getLastActionTime());
                handleGameTimeout(game.getId());
            }
        }
    }

    @Override
    public boolean isGameTimeout(Long gameId) {
        FlyingFlowerGame game = gameMapper.selectById(gameId);
        if (game == null) {
            return false;
        }

        // 只检查进行中的游戏
        if (!GameStateEnum.PLAYING.getCode().equals(game.getStatus())) {
            return false;
        }

        LocalDateTime lastActionTime = game.getLastActionTime();
        if (lastActionTime == null) {
            // 如果没有最后操作时间,使用开始时间
            lastActionTime = game.getStartedAt();
        }

        if (lastActionTime == null) {
            return false;
        }

        // 计算时间差
        Duration duration = Duration.between(lastActionTime, LocalDateTime.now());
        return duration.getSeconds() > TIMEOUT_SECONDS;
    }

    @Override
    @Transactional
    public void handleGameTimeout(Long gameId) {
        log.info("处理游戏超时:gameId={}", gameId);

        // 1. 查询游戏
        FlyingFlowerGame game = gameMapper.selectById(gameId);
        if (game == null) {
            log.warn("游戏不存在:{}", gameId);
            return;
        }

        // 2. 验证游戏状态
        if (!GameStateEnum.PLAYING.getCode().equals(game.getStatus())) {
            log.warn("游戏状态不是playing,无需处理超时:gameId={}, status={}",
                     gameId, game.getStatus());
            return;
        }

        // 3. 查找当前玩家
        Long currentUserId = game.getCurrentPlayerId();
        if (currentUserId == null) {
            // AI超时,AI认输,人类玩家获胜
            log.info("AI超时认输:gameId={}", gameId);
            endGameWithTimeout(game, null);
        } else {
            // 人类玩家超时,对手获胜
            log.info("玩家{}超时,对手获胜:gameId={}", currentUserId, gameId);
            endGameWithTimeout(game, currentUserId);
        }

        log.info("游戏超时处理完成:gameId={}", gameId);
    }

    /**
     * 结束超时游戏
     * @param game 游戏
     * @param loserId 输家ID(null表示AI输)
     */
    private void endGameWithTimeout(FlyingFlowerGame game, Long loserId) {
        // 1. 确定获胜者
        Long winnerId = null;

        if (loserId == null) {
            // AI超时,查找人类玩家作为获胜者
            // 查询该游戏的玩家列表
            QueryWrapper<com.poetry.forum.entity.FlyingFlowerPlayer> wrapper =
                new QueryWrapper<>();
            wrapper.eq("game_id", game.getId())
                   .eq("is_ai", 0);

            List<com.poetry.forum.entity.FlyingFlowerPlayer> players =
                gameMapper.selectPlayersByGameId(game.getId());

            if (!players.isEmpty()) {
                // 取第一个人类玩家
                for (com.poetry.forum.entity.FlyingFlowerPlayer player : players) {
                    if (player.getUserId() != null) {
                        winnerId = player.getUserId();
                        break;
                    }
                }
            }
        } else {
            // 人类玩家超时,查找对手作为获胜者
            List<com.poetry.forum.entity.FlyingFlowerPlayer> players =
                gameMapper.selectPlayersByGameId(game.getId());

            for (com.poetry.forum.entity.FlyingFlowerPlayer player : players) {
                // 跳过AI玩家和超时玩家
                if (player.getUserId() != null && !player.getUserId().equals(loserId)) {
                    winnerId = player.getUserId();
                    break;
                }
            }
        }

        // 2. 更新游戏状态
        game.setStatus(GameStateEnum.FINISHED.getCode());
        game.setWinnerId(winnerId);
        game.setFinishReason(FinishReasonEnum.TIMEOUT.getCode());
        game.setFinishedAt(LocalDateTime.now());

        gameMapper.updateById(game);

        log.info("游戏因超时结束:gameId={}, winnerId={}, loserId={}",
                 game.getId(), winnerId, loserId);

        // 3. TODO: 更新排行榜
        // leaderboardService.updatePlayerRanking(winnerId, game.getId(), true, null);
        // if (loserId != null) {
        //     leaderboardService.updatePlayerRanking(loserId, game.getId(), false, null);
        // }

        // 4. TODO: 检查成就解锁
        // achievementService.checkAchievements(winnerId, "timeout_win");

        // 5. WebSocket通知双方玩家
        notifyGameTimeout(game.getId(), winnerId, loserId);
    }

    /**
     * WebSocket通知游戏超时
     */
    private void notifyGameTimeout(Long gameId, Long winnerId, Long loserId) {
        String message = String.format("游戏因超时结束,玩家%s获胜",
                                       winnerId != null ? winnerId : "AI");

        // 通知获胜者
        if (winnerId != null) {
            webSocketHandler.sendToUser(winnerId, "GAME_TIMEOUT_WIN", message);
        }

        // 通知失败者
        if (loserId != null) {
            webSocketHandler.sendToUser(loserId, "GAME_TIMEOUT_LOSE", message);
        }

        // 广播给游戏所有玩家
        webSocketHandler.broadcastToGame(gameId, "GAME_FINISHED", message);
    }

    @Override
    public void updateLastActionTime(Long gameId) {
        FlyingFlowerGame game = gameMapper.selectById(gameId);
        if (game != null) {
            game.setLastActionTime(LocalDateTime.now());
            gameMapper.updateById(game);
            log.debug("更新游戏最后操作时间:gameId={}", gameId);
        }
    }
}
