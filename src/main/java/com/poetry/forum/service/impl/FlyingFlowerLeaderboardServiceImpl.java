package com.poetry.forum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.poetry.forum.dto.response.LeaderboardVO;
import com.poetry.forum.entity.FlyingFlowerGame;
import com.poetry.forum.entity.FlyingFlowerLeaderboard;
import com.poetry.forum.entity.User;
import com.poetry.forum.enums.GameStateEnum;
import com.poetry.forum.mapper.FlyingFlowerGameMapper;
import com.poetry.forum.mapper.FlyingFlowerLeaderboardMapper;
import com.poetry.forum.mapper.UserMapper;
import com.poetry.forum.service.FlyingFlowerLeaderboardService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 飞花令排行榜服务实现
 */
@Service
@Slf4j
public class FlyingFlowerLeaderboardServiceImpl implements FlyingFlowerLeaderboardService {

    @Autowired
    private FlyingFlowerLeaderboardMapper leaderboardMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private FlyingFlowerGameMapper gameMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public List<LeaderboardVO> getLeaderboard(String period, Integer limit) {
        // 1. 计算periodKey
        String periodKey = calculatePeriodKey(period);

        // 2. 查询排行榜
        QueryWrapper<FlyingFlowerLeaderboard> wrapper = new QueryWrapper<>();
        wrapper.eq("period", period)
                .eq("period_key", periodKey)
                .orderBy(true, false, "wins", "max_rounds", "total_rounds")
                .last("LIMIT " + limit);

        List<FlyingFlowerLeaderboard> list = leaderboardMapper.selectList(wrapper);

        // 3. 转换为VO
        List<LeaderboardVO> result = new ArrayList<>();
        for (FlyingFlowerLeaderboard item : list) {
            LeaderboardVO vo = new LeaderboardVO();
            vo.setRank(item.getRank());
            vo.setWins(item.getWins());
            vo.setLosses(item.getLosses());
            vo.setMaxRounds(item.getMaxRounds());
            vo.setTotalRounds(item.getTotalRounds());

            // 查询用户信息
            User user = userMapper.selectById(item.getUserId());
            if (user != null) {
                vo.setUserId(user.getId());
                vo.setUsername(user.getUsername());
                vo.setAvatar(user.getAvatar());
                vo.setLevel(user.getLevel());
            }

            result.add(vo);
        }

        return result;
    }

    @Override
    @Transactional
    public void updatePlayerRanking(Long userId, Long gameId, Boolean isWin, Integer rounds) {
        log.info("更新排行榜:userId={}, gameId={}, isWin={}, rounds={}", userId, gameId, isWin, rounds);

        // 1. 查询游戏
        FlyingFlowerGame game = gameMapper.selectById(gameId);
        if (game == null) {
            log.warn("游戏不存在:{}", gameId);
            return;
        }

        // 2. AI模式不计入排行榜
        if ("ai".equals(game.getMode())) {
            log.info("AI模式游戏不计入排行榜:gameId={}", gameId);
            return;
        }

        // 3. 更新4个榜单(日、周、月、总)
        updateRanking(userId, isWin, rounds, "daily");
        updateRanking(userId, isWin, rounds, "weekly");
        updateRanking(userId, isWin, rounds, "monthly");
        updateRanking(userId, isWin, rounds, "all");

        log.info("排行榜更新成功:userId={}", userId);
    }

    @Override
    public LeaderboardVO getUserRanking(Long userId, String period) {
        String periodKey = calculatePeriodKey(period);

        QueryWrapper<FlyingFlowerLeaderboard> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId)
                .eq("period", period)
                .eq("period_key", periodKey);

        FlyingFlowerLeaderboard item = leaderboardMapper.selectOne(wrapper);

        if (item == null) {
            // 如果没有记录,返回空
            return null;
        }

        // 转换为VO
        LeaderboardVO vo = new LeaderboardVO();
        vo.setRank(item.getRank());
        vo.setWins(item.getWins());
        vo.setLosses(item.getLosses());
        vo.setMaxRounds(item.getMaxRounds());
        vo.setTotalRounds(item.getTotalRounds());

        return vo;
    }

    /**
     * 更新指定周期的排名数据
     */
    private void updateRanking(Long userId, Boolean isWin, Integer rounds, String period) {
        String periodKey = calculatePeriodKey(period);

        // 查询或创建记录
        QueryWrapper<FlyingFlowerLeaderboard> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId)
                .eq("period", period)
                .eq("period_key", periodKey);

        FlyingFlowerLeaderboard item = leaderboardMapper.selectOne(wrapper);

        if (item == null) {
            // 创建新记录
            item = new FlyingFlowerLeaderboard();
            item.setUserId(userId);
            item.setPeriod(period);
            item.setPeriodKey(periodKey);
            item.setWins(0);
            item.setLosses(0);
            item.setMaxRounds(0);
            item.setTotalRounds(0);
            item.setRank(null);

            leaderboardMapper.insert(item);
        }

        // 更新数据
        if (isWin) {
            item.setWins(item.getWins() + 1);
        } else {
            item.setLosses(item.getLosses() + 1);
        }

        if (rounds != null && rounds > item.getMaxRounds()) {
            item.setMaxRounds(rounds);
        }

        item.setTotalRounds(item.getTotalRounds() + rounds);

        leaderboardMapper.updateById(item);

        // 重新计算排名
        calculateRanks(period, periodKey);
    }

    /**
     * 计算排名
     */
    private void calculateRanks(String period, String periodKey) {
        // 使用SQL窗口函数更新排名
        // 注意: rank 是 MySQL 8 的保留关键字,需要使用反引号
        String sql = "UPDATE flying_flower_leaderboard t1 " +
                     "JOIN ( " +
                     "  SELECT " +
                     "    user_id, " +
                     "    ROW_NUMBER() OVER ( " +
                     "      ORDER BY wins DESC, max_rounds DESC, total_rounds DESC " +
                     "    ) as new_rank " +
                     "  FROM flying_flower_leaderboard " +
                     "  WHERE period = ? AND period_key = ? " +
                     ") t2 ON t1.user_id = t2.user_id " +
                     "SET t1.`rank` = t2.new_rank " +
                     "WHERE t1.period = ? AND t1.period_key = ?";

        try {
            int updatedRows = jdbcTemplate.update(sql, period, periodKey, period, periodKey);
            log.info("排名计算完成:period={}, periodKey={}, 更新行数={}", period, periodKey, updatedRows);
        } catch (Exception e) {
            log.error("排名计算失败:period={}, periodKey={}", period, periodKey, e);
        }
    }

    /**
     * 计算周期键
     */
    private String calculatePeriodKey(String period) {
        LocalDate now = LocalDate.now();
        DateTimeFormatter formatter;

        switch (period) {
            case "daily":
                formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                return now.format(formatter);

            case "weekly":
                // 计算周数
                formatter = DateTimeFormatter.ofPattern("yyyy-ww");
                return now.format(formatter);

            case "monthly":
                formatter = DateTimeFormatter.ofPattern("yyyy-MM");
                return now.format(formatter);

            case "all":
                return "all";

            default:
                return "all";
        }
    }
}
