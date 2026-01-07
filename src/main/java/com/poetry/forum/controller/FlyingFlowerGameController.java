package com.poetry.forum.controller;

import com.poetry.forum.common.Result;
import com.poetry.forum.common.UserContext;
import com.poetry.forum.dto.request.CreateGameRequest;
import com.poetry.forum.dto.request.JoinGameRequest;
import com.poetry.forum.dto.request.SubmitPoemRequest;
import com.poetry.forum.dto.response.GameDetailVO;
import com.poetry.forum.dto.response.GameStatsVO;
import com.poetry.forum.dto.response.LeaderboardVO;
import com.poetry.forum.dto.response.RoundVO;
import com.poetry.forum.dto.response.UserGameStatsVO;
import com.poetry.forum.service.FlyingFlowerGameService;
import com.poetry.forum.service.FlyingFlowerLeaderboardService;
import com.poetry.forum.service.FlyingFlowerRoundService;
import com.poetry.forum.service.FlyingFlowerStatsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 飞花令游戏控制器
 */
@RestController
@RequestMapping("/flying-flower/games")
@Slf4j
@Validated
public class FlyingFlowerGameController {

    @Autowired
    private FlyingFlowerGameService gameService;

    @Autowired
    private FlyingFlowerRoundService roundService;

    @Autowired
    private FlyingFlowerLeaderboardService leaderboardService;

    @Autowired
    private FlyingFlowerStatsService statsService;

    /**
     * 创建游戏
     */
    @PostMapping
    public Result<GameDetailVO> createGame(@RequestBody @Valid CreateGameRequest request) {
        Long userId = UserContext.getUserId();
        GameDetailVO vo;

        if ("ai".equals(request.getMode())) {
            vo = gameService.createAIGame(userId, request.getKeyword());
        } else {
            vo = gameService.createPVPGame(userId, request.getKeyword());
        }

        return Result.success(vo);
    }

    /**
     * 通过房间号加入游戏
     */
    @PostMapping("/join-by-code")
    public Result<GameDetailVO> joinGameByCode(@RequestBody @Valid JoinGameRequest request) {
        Long userId = UserContext.getUserId();
        GameDetailVO vo = gameService.joinGameByCode(userId, request.getRoomCode());
        return Result.success(vo);
    }

    /**
     * 获取游戏详情
     */
    @GetMapping("/{id}")
    public Result<GameDetailVO> getGameById(@PathVariable Long id) {
        GameDetailVO vo = gameService.getGameById(id);
        return Result.success(vo);
    }

    /**
     * 提交诗句
     */
    @PostMapping("/{id}/submit")
    public Result<RoundVO> submitPoem(
            @PathVariable Long id,
            @RequestBody @Valid SubmitPoemRequest request) {
        Long userId = UserContext.getUserId();
        RoundVO vo = roundService.submitPoem(userId, id, request);
        return Result.success(vo);
    }

    /**
     * 获取当前回合信息
     */
    @GetMapping("/{id}/current-round")
    public Result<Object> getCurrentRoundInfo(@PathVariable Long id) {
        Object roundInfo = roundService.getCurrentRoundInfo(id);
        return Result.success(roundInfo);
    }

    /**
     * 获取排行榜
     */
    @GetMapping("/leaderboard")
    public Result<List<LeaderboardVO>> getLeaderboard(
            @RequestParam(defaultValue = "all") String period,
            @RequestParam(defaultValue = "10") Integer limit) {
        List<LeaderboardVO> leaderboard = leaderboardService.getLeaderboard(period, limit);
        return Result.success(leaderboard);
    }

    /**
     * 获取用户在排行榜中的排名
     */
    @GetMapping("/leaderboard/my-ranking")
    public Result<LeaderboardVO> getMyRanking(
            @RequestParam(defaultValue = "all") String period) {
        Long userId = UserContext.getUserId();
        LeaderboardVO ranking = leaderboardService.getUserRanking(userId, period);
        return Result.success(ranking);
    }

    /**
     * 获取用户游戏统计
     */
    @GetMapping("/stats/my")
    public Result<UserGameStatsVO> getMyStats() {
        Long userId = UserContext.getUserId();
        UserGameStatsVO stats = statsService.getUserStats(userId);
        return Result.success(stats);
    }

    /**
     * 获取全局游戏统计
     */
    @GetMapping("/stats/global")
    public Result<GameStatsVO> getGlobalStats() {
        GameStatsVO stats = statsService.getGlobalStats();
        return Result.success(stats);
    }
}
