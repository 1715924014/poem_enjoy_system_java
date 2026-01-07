package com.poetry.forum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.poetry.forum.dto.request.SubmitPoemRequest;
import com.poetry.forum.dto.response.RoundVO;
import com.poetry.forum.dto.response.ValidationResultVO;
import com.poetry.forum.entity.FlyingFlowerGame;
import com.poetry.forum.entity.FlyingFlowerPlayer;
import com.poetry.forum.entity.FlyingFlowerRound;
import com.poetry.forum.entity.User;
import com.poetry.forum.enums.FinishReasonEnum;
import com.poetry.forum.enums.GameStateEnum;
import com.poetry.forum.exception.BusinessException;
import com.poetry.forum.mapper.FlyingFlowerGameMapper;
import com.poetry.forum.mapper.FlyingFlowerPlayerMapper;
import com.poetry.forum.mapper.FlyingFlowerRoundMapper;
import com.poetry.forum.mapper.UserMapper;
import com.poetry.forum.service.AIPoemService;
import com.poetry.forum.service.FlyingFlowerRoundService;
import com.poetry.forum.service.PoemValidationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * 飞花令回合服务实现
 */
@Service
@Slf4j
public class FlyingFlowerRoundServiceImpl implements FlyingFlowerRoundService {

    @Autowired
    private FlyingFlowerGameMapper gameMapper;

    @Autowired
    private FlyingFlowerPlayerMapper playerMapper;

    @Autowired
    private FlyingFlowerRoundMapper roundMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PoemValidationService validationService;

    @Autowired
    private AIPoemService aiPoemService;

    @Autowired
    private com.poetry.forum.service.FlyingFlowerLeaderboardService leaderboardService;

    @Autowired
    private PointsService pointsService;

    @Override
    @Transactional
    public RoundVO submitPoem(Long userId, Long gameId, SubmitPoemRequest request) {
        log.info("用户{}在游戏{}提交诗句:{}", userId, gameId, request.getContent());

        // 1. 查询游戏
        FlyingFlowerGame game = gameMapper.selectById(gameId);
        if (game == null) {
            throw new BusinessException("游戏不存在");
        }

        // 2. 验证游戏状态
        if (!GameStateEnum.PLAYING.getCode().equals(game.getStatus())) {
            throw new BusinessException("游戏未进行中");
        }

        // 3. 验证当前轮到该玩家
        Long currentPlayerId = game.getCurrentPlayerId();
        if (currentPlayerId == null || !currentPlayerId.equals(userId)) {
            throw new BusinessException("还未轮到你");
        }

        // 4. 验证诗句
        ValidationResultVO validationResult = validationService.validatePoem(
                request.getContent(),
                game.getKeyword(),
                gameId
        );

        // 5. 创建回合记录
        FlyingFlowerRound round = new FlyingFlowerRound();
        round.setGameId(gameId);
        round.setRoundNumber(game.getCurrentRound());
        round.setPlayerId(userId);
        round.setIsAi(false);
        round.setContent(request.getContent());
        round.setIsValid(validationResult.getValid());

        if (validationResult.getValid()) {
            // 验证通过
            round.setPoemTitle(validationResult.getPoemTitle());
            round.setPoemAuthor(validationResult.getPoemAuthor());
            round.setPoemDynasty(validationResult.getPoemDynasty());

            // 计算回合耗时
            if (game.getLastActionTime() != null) {
                long seconds = ChronoUnit.SECONDS.between(game.getLastActionTime(), LocalDateTime.now());
                round.setDuration((int) seconds);
            }

            roundMapper.insert(round);

            // 更新游戏状态
            game.setCurrentRound(game.getCurrentRound() + 1);
            game.setLastActionTime(LocalDateTime.now());

            // 切换到下一个玩家
            switchPlayer(game, userId);
            gameMapper.updateById(game);

            // 如果对手是AI,触发AI出招（传入用户刚说的诗句，防止AI重复）
            if (game.getCurrentPlayerId() == null) {
                log.info("轮到AI出招");
                try {
                    aiPoemService.triggerAITurn(gameId, request.getContent());
                } catch (Exception e) {
                    log.error("AI出招失败", e);
                }
            }

            log.info("用户{}诗句提交成功", userId);

        } else {
            // 验证失败,游戏结束
            round.setInvalidReason(validationResult.getMessage());
            roundMapper.insert(round);

            // 结束游戏,对手获胜
            endGame(gameId, userId, FinishReasonEnum.INVALID_POEM.getCode());

            log.info("用户{}诗句无效,游戏结束", userId);
        }

        // 6. 返回回合信息
        return convertToRoundVO(round);
    }

    @Override
    public Object getCurrentRoundInfo(Long gameId) {
        FlyingFlowerGame game = gameMapper.selectById(gameId);
        if (game == null) {
            throw new BusinessException("游戏不存在");
        }

        // 查询所有回合记录
        List<FlyingFlowerRound> recentRounds = roundMapper.selectByGameId(gameId);

        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("gameId", gameId);
        result.put("currentRound", game.getCurrentRound());
        result.put("currentPlayerId", game.getCurrentPlayerId());
        result.put("keyword", game.getKeyword());
        result.put("status", game.getStatus());
        result.put("recentRounds", recentRounds);

        return result;
    }

    /**
     * 切换到下一个玩家
     */
    private void switchPlayer(FlyingFlowerGame game, Long currentUserId) {
        QueryWrapper<FlyingFlowerPlayer> wrapper = new QueryWrapper<>();
        wrapper.eq("game_id", game.getId());
        List<FlyingFlowerPlayer> players = playerMapper.selectList(wrapper);

        for (FlyingFlowerPlayer player : players) {
            // AI玩家的userId为null,需要特殊处理
            boolean isCurrentPlayer;
            if (player.getIsAi()) {
                // AI玩家不可能是当前玩家(因为AI玩家currentPlayerId为null)
                isCurrentPlayer = false;
            } else {
                // 真实玩家,比较userId
                isCurrentPlayer = currentUserId != null && currentUserId.equals(player.getUserId());
            }

            if (!isCurrentPlayer) {
                // 切换到对手
                if (player.getIsAi()) {
                    game.setCurrentPlayerId(null); // AI回合
                } else {
                    game.setCurrentPlayerId(player.getUserId());
                }
                break;
            }
        }
    }

    /**
     * 结束游戏
     */
    private void endGame(Long gameId, Long loserId, String finishReason) {
        FlyingFlowerGame game = gameMapper.selectById(gameId);

        // 查找对手作为获胜者
        QueryWrapper<FlyingFlowerPlayer> wrapper = new QueryWrapper<>();
        wrapper.eq("game_id", gameId);
        List<FlyingFlowerPlayer> players = playerMapper.selectList(wrapper);

        Long winnerId = null;
        for (FlyingFlowerPlayer player : players) {
            // AI玩家的userId为null,需要特殊处理
            boolean isLoser;
            if (player.getIsAi()) {
                // AI玩家
                isLoser = loserId == null; // AI失败时loserId为null
            } else {
                // 真实玩家
                isLoser = loserId != null && loserId.equals(player.getUserId());
            }

            if (!isLoser) {
                winnerId = player.getUserId();
                // 如果对手是AI,winnerId会是null,这是正常的
                break;
            }
        }

        // 更新游戏状态
        game.setStatus(GameStateEnum.FINISHED.getCode());
        game.setWinnerId(winnerId); // AI获胜时为null
        game.setFinishReason(finishReason);
        game.setFinishedAt(LocalDateTime.now());
        gameMapper.updateById(game);

        log.info("游戏{}结束,获胜者:{},原因:{}", gameId,
                winnerId == null ? "AI" : "用户" + winnerId, finishReason);

        // 更新排行榜和统计（PVP模式）
        if ("pvp".equals(game.getMode())) {
            try {
                // 确认失败者ID（方法参数中已有，但需要排除AI）
                Long actualLoserId = null;
                for (FlyingFlowerPlayer player : players) {
                    boolean isLoser;
                    if (player.getIsAi()) {
                        isLoser = loserId == null;
                    } else {
                        isLoser = loserId != null && loserId.equals(player.getUserId());
                    }

                    if (!isLoser && !player.getIsAi()) {
                        actualLoserId = player.getUserId();
                        break;
                    }
                }

                // 更新获胜者排名
                if (winnerId != null && leaderboardService != null) {
                    leaderboardService.updatePlayerRanking(winnerId, gameId, true, game.getCurrentRound());
                }

                // 更新失败者排名
                if (actualLoserId != null && leaderboardService != null) {
                    leaderboardService.updatePlayerRanking(actualLoserId, gameId, false, game.getCurrentRound());
                }

                // 发放积分
                if (pointsService != null) {
                    pointsService.calculateAndAwardPoints(gameId);
                }

                log.info("排行榜和积分更新完成:gameId={},winnerId={},loserId={}", gameId, winnerId, actualLoserId);

            } catch (Exception e) {
                log.error("更新排行榜或发放积分失败:gameId={}", gameId, e);
            }
        } else {
            log.info("AI模式游戏，不更新排行榜:gameId={}", gameId);
        }

        // TODO: 检查成就解锁
        // TODO: 通过WebSocket通知双方玩家
    }

    /**
     * 转换为RoundVO
     */
    private RoundVO convertToRoundVO(FlyingFlowerRound round) {
        RoundVO vo = new RoundVO();
        BeanUtils.copyProperties(round, vo);

        if (!round.getIsAi() && round.getPlayerId() != null) {
            User user = userMapper.selectById(round.getPlayerId());
            if (user != null) {
                vo.setPlayerName(user.getUsername());
                vo.setPlayerAvatar(user.getAvatar());
            }
        }

        return vo;
    }
}
