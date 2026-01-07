package com.poetry.forum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.poetry.forum.entity.User;
import com.poetry.forum.entity.FlyingFlowerGame;
import com.poetry.forum.entity.FlyingFlowerPlayer;
import com.poetry.forum.enums.GameStateEnum;
import com.poetry.forum.mapper.UserMapper;
import com.poetry.forum.mapper.FlyingFlowerGameMapper;
import com.poetry.forum.mapper.FlyingFlowerPlayerMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 积分服务 - 负责飞花令游戏积分计算和发放
 */
@Service
@Slf4j
public class PointsService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private FlyingFlowerGameMapper gameMapper;

    @Autowired
    private FlyingFlowerPlayerMapper playerMapper;

    // 积分配置（可从配置文件读取）
    @Value("${feihualing.points.win:100}")
    private int WIN_POINTS;

    @Value("${feihualing.points.loss:10}")
    private int LOSS_POINTS;

    @Value("${feihualing.points.per-round:10}")
    private int POINTS_PER_ROUND;

    @Value("${feihualing.points.bonus-first-blood:50}")
    private int FIRST_BLOOD_BONUS;

    @Value("${feihualing.points.bonus-speed:20}")
    private int SPEED_BONUS;

    /**
     * 计算并发放游戏积分
     * @param gameId 游戏ID
     */
    @Transactional
    public void calculateAndAwardPoints(Long gameId) {
        log.info("开始计算游戏{}的积分", gameId);

        // 1. 查询游戏信息
        FlyingFlowerGame game = gameMapper.selectById(gameId);
        if (game == null) {
            log.error("游戏不存在:{}", gameId);
            return;
        }

        // 验证游戏状态
        if (!GameStateEnum.FINISHED.getCode().equals(game.getStatus())) {
            log.warn("游戏未结束，不发放积分:gameId={}", gameId);
            return;
        }

        // AI模式不发放积分（或者可以减半）
        if ("ai".equals(game.getMode())) {
            log.info("AI模式游戏，积分减半:gameId={}", gameId);
            // 可以选择不发放积分，或者积分减半
            // return; // 如果不想给AI模式发积分，取消注释
        }

        // 2. 查询所有玩家
        QueryWrapper<FlyingFlowerPlayer> playerWrapper = new QueryWrapper<>();
        playerWrapper.eq("game_id", gameId);
        java.util.List<FlyingFlowerPlayer> players = playerMapper.selectList(playerWrapper);

        if (players.isEmpty()) {
            log.warn("游戏{}没有玩家", gameId);
            return;
        }

        // 3. 为每个玩家计算并发放积分
        for (FlyingFlowerPlayer player : players) {
            if (player.getIsAi()) {
                continue; // AI玩家不发积分
            }

            Integer points = calculatePlayerPoints(game, player);
            awardPointsToPlayer(player.getUserId(), points, game);
        }

        log.info("游戏{}积分发放完成", gameId);
    }

    /**
     * 计算玩家积分
     */
    private Integer calculatePlayerPoints(FlyingFlowerGame game, FlyingFlowerPlayer player) {
        int totalPoints = 0;

        // 1. 基础分：胜/负
        boolean isWinner = game.getWinnerId() != null && game.getWinnerId().equals(player.getUserId());
        if (isWinner) {
            totalPoints += WIN_POINTS;
            log.info("玩家{}获胜，基础分:{}", player.getUserId(), WIN_POINTS);
        } else {
            totalPoints += LOSS_POINTS;
            log.info("玩家{}失败，基础分:{}", player.getUserId(), LOSS_POINTS);
        }

        // 2. 回合分：每回合得分
        int rounds = game.getCurrentRound() != null ? game.getCurrentRound() : 0;
        int roundPoints = rounds * POINTS_PER_ROUND;
        totalPoints += roundPoints;
        log.info("玩家{}回合分:回合数={},积分={}", player.getUserId(), rounds, roundPoints);

        // 3. 胜利加成：连胜奖励
        if (isWinner) {
            // 查询玩家最近连胜次数
            int winStreak = getCurrentWinStreak(player.getUserId());
            int streakBonus = calculateStreakBonus(winStreak);
            totalPoints += streakBonus;
            log.info("玩家{}连胜奖励:连胜{}次,积分={}", player.getUserId(), winStreak, streakBonus);
        }

        // 4. 速度奖励：快速获胜奖励
        if (isWinner && rounds <= 5) {
            totalPoints += SPEED_BONUS;
            log.info("玩家{}快速获胜奖励:积分={}", player.getUserId(), SPEED_BONUS);
        }

        // 5. 首胜奖励：今日首胜奖励
        if (isFirstWinToday(player.getUserId())) {
            totalPoints += FIRST_BLOOD_BONUS;
            log.info("玩家{}今日首胜奖励:积分={}", player.getUserId(), FIRST_BLOOD_BONUS);
        }

        log.info("玩家{}总积分:{}", player.getUserId(), totalPoints);
        return totalPoints;
    }

    /**
     * 发放积分给玩家
     */
    private void awardPointsToPlayer(Long userId, Integer points, FlyingFlowerGame game) {
        // 更新用户积分
        User user = userMapper.selectById(userId);
        if (user == null) {
            log.error("用户不存在:{}", userId);
            return;
        }

        int currentPoints = user.getPoints() != null ? user.getPoints() : 0;
        user.setPoints(currentPoints + points);
        userMapper.updateById(user);

        log.info("发放积分成功:用户={},原积分={},新增积分={},新积分={}",
                userId, currentPoints, points, currentPoints + points);
    }

    /**
     * 获取玩家当前连胜次数
     */
    private int getCurrentWinStreak(Long userId) {
        // 查询玩家最近的游戏记录
        List<FlyingFlowerGame> recentGames = gameMapper.selectUserGamesOrderByTime(userId);

        int streak = 0;
        for (FlyingFlowerGame g : recentGames) {
            if (GameStateEnum.FINISHED.getCode().equals(g.getStatus())) {
                if (g.getWinnerId() != null && g.getWinnerId().equals(userId)) {
                    streak++;
                } else {
                    break; // 连胜中断
                }
            }
        }

        return streak;
    }

    /**
     * 计算连胜奖励
     */
    private int calculateStreakBonus(int streak) {
        if (streak < 2) return 0;
        if (streak == 2) return 20;
        if (streak == 3) return 50;
        if (streak >= 5) return 100;
        return streak * 10;
    }

    /**
     * 检查是否今日首胜
     */
    private boolean isFirstWinToday(Long userId) {
        // 查询今日已结束的游戏
        java.time.LocalDateTime todayStart = java.time.LocalDate.now().atStartOfDay();
        java.time.LocalDateTime todayEnd = todayStart.plusDays(1);

        QueryWrapper<FlyingFlowerGame> wrapper = new QueryWrapper<>();
        wrapper.eq("winner_id", userId)
                .eq("status", GameStateEnum.FINISHED.getCode())
                .ge("finished_at", todayStart)
                .lt("finished_at", todayEnd);

        Long count = gameMapper.selectCount(wrapper);
        return count == 0; // 如果今天没有胜利记录，说明这是首胜
    }

    /**
     * 扣除积分（用于作弊、违规等情况）
     */
    @Transactional
    public void deductPoints(Long userId, Integer points, String reason) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            log.error("用户不存在:{}", userId);
            return;
        }

        int currentPoints = user.getPoints() != null ? user.getPoints() : 0;
        int newPoints = Math.max(0, currentPoints - points);
        user.setPoints(newPoints);
        userMapper.updateById(user);

        log.info("扣除积分:用户={},原因={},原积分={},扣除积分={},新积分={}",
                userId, reason, currentPoints, points, newPoints);
    }
}
