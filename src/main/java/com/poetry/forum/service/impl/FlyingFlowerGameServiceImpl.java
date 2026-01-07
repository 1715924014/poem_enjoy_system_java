package com.poetry.forum.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.poetry.forum.dto.request.CreateGameRequest;
import com.poetry.forum.dto.response.GameDetailVO;
import com.poetry.forum.entity.FlyingFlowerGame;
import com.poetry.forum.entity.FlyingFlowerPlayer;
import com.poetry.forum.entity.User;
import com.poetry.forum.enums.GameStateEnum;
import com.poetry.forum.exception.BusinessException;
import com.poetry.forum.mapper.FlyingFlowerGameMapper;
import com.poetry.forum.mapper.FlyingFlowerPlayerMapper;
import com.poetry.forum.mapper.UserMapper;
import com.poetry.forum.service.AIPoemService;
import com.poetry.forum.service.FlyingFlowerGameService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

/**
 * 飞花令游戏服务实现
 */
@Service
@Slf4j
public class FlyingFlowerGameServiceImpl implements FlyingFlowerGameService {

    @Autowired
    private FlyingFlowerGameMapper gameMapper;

    @Autowired
    private FlyingFlowerPlayerMapper playerMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private AIPoemService aiPoemService;

    @Override
    @Transactional
    public GameDetailVO createAIGame(Long userId, String keyword) {
        log.info("用户{}创建AI游戏,关键字:{}", userId, keyword);

        // 1. 创建游戏记录
        FlyingFlowerGame game = new FlyingFlowerGame();
        game.setMode("ai");
        game.setStatus(GameStateEnum.PLAYING.getCode());
        game.setKeyword(keyword);
        game.setRoomCode(null);
        game.setCurrentRound(1);
        game.setCurrentPlayerId(userId); // 用户先手
        game.setStartedAt(LocalDateTime.now());
        game.setLastActionTime(LocalDateTime.now());

        gameMapper.insert(game);

        // 2. 创建人类玩家（先手）
        FlyingFlowerPlayer humanPlayer = new FlyingFlowerPlayer();
        humanPlayer.setGameId(game.getId());
        humanPlayer.setUserId(userId);
        humanPlayer.setIsAi(false);
        humanPlayer.setTurnOrder(0); // 用户先手
        humanPlayer.setWins(0);
        humanPlayer.setLosses(0);
        playerMapper.insert(humanPlayer);

        // 3. 创建AI玩家（后手）
        FlyingFlowerPlayer aiPlayer = new FlyingFlowerPlayer();
        aiPlayer.setGameId(game.getId());
        aiPlayer.setUserId(null);
        aiPlayer.setIsAi(true);
        aiPlayer.setTurnOrder(1); // AI后手
        aiPlayer.setWins(0);
        aiPlayer.setLosses(0);
        playerMapper.insert(aiPlayer);

        log.info("AI游戏创建成功,游戏ID:{},用户先手", game.getId());
        return getGameById(game.getId());
    }

    @Override
    @Transactional
    public GameDetailVO createPVPGame(Long userId, String keyword) {
        log.info("用户{}创建PVP游戏,关键字:{}", userId, keyword);

        // 1. 生成唯一房间号(6位)
        String roomCode = generateRoomCode();

        // 2. 创建游戏记录
        FlyingFlowerGame game = new FlyingFlowerGame();
        game.setMode("pvp");
        game.setStatus(GameStateEnum.WAITING.getCode());
        game.setKeyword(keyword);
        game.setRoomCode(roomCode);
        game.setCurrentRound(0);
        game.setCurrentPlayerId(null);
        game.setStartedAt(null);
        game.setLastActionTime(LocalDateTime.now());

        gameMapper.insert(game);

        // 3. 创建房主玩家
        FlyingFlowerPlayer player = new FlyingFlowerPlayer();
        player.setGameId(game.getId());
        player.setUserId(userId);
        player.setIsAi(false);
        player.setTurnOrder(0); // 房主先手
        player.setWins(0);
        player.setLosses(0);
        playerMapper.insert(player);

        log.info("PVP游戏创建成功,游戏ID:{},房间号:{}", game.getId(), roomCode);
        return getGameById(game.getId());
    }

    @Override
    @Transactional
    public GameDetailVO joinGameByCode(Long userId, String roomCode) {
        log.info("用户{}加入房间:{}", userId, roomCode);

        // 1. 根据房间号查找游戏
        FlyingFlowerGame game = gameMapper.selectByRoomCode(roomCode);
        if (game == null) {
            throw new BusinessException("房间不存在");
        }

        // 2. 验证游戏状态
        if (!GameStateEnum.WAITING.getCode().equals(game.getStatus())) {
            throw new BusinessException("游戏已开始或已结束");
        }

        // 3. 查询玩家数量
        QueryWrapper<FlyingFlowerPlayer> wrapper = new QueryWrapper<>();
        wrapper.eq("game_id", game.getId());
        List<FlyingFlowerPlayer> players = playerMapper.selectList(wrapper);

        if (players.size() >= 2) {
            throw new BusinessException("房间已满");
        }

        // 4. 检查是否是房主
        for (FlyingFlowerPlayer p : players) {
            if (p.getUserId().equals(userId)) {
                throw new BusinessException("你已经在该房间中");
            }
        }

        // 5. 创建第二个玩家
        FlyingFlowerPlayer player2 = new FlyingFlowerPlayer();
        player2.setGameId(game.getId());
        player2.setUserId(userId);
        player2.setIsAi(false);
        player2.setTurnOrder(1);
        player2.setWins(0);
        player2.setLosses(0);
        playerMapper.insert(player2);

        // 6. 开始游戏
        game.setStatus(GameStateEnum.PLAYING.getCode());
        game.setCurrentRound(1);
        game.setStartedAt(LocalDateTime.now());
        game.setLastActionTime(LocalDateTime.now());

        // 第一个玩家先手
        FlyingFlowerPlayer player1 = players.get(0);
        game.setCurrentPlayerId(player1.getUserId());

        gameMapper.updateById(game);

        log.info("用户{}成功加入房间{},游戏开始", userId, roomCode);
        return getGameById(game.getId());
    }

    @Override
    public GameDetailVO getGameById(Long gameId) {
        // 1. 查询游戏
        FlyingFlowerGame game = gameMapper.selectById(gameId);
        if (game == null) {
            throw new BusinessException("游戏不存在");
        }

        // 2. 查询玩家
        QueryWrapper<FlyingFlowerPlayer> wrapper = new QueryWrapper<>();
        wrapper.eq("game_id", gameId);
        List<FlyingFlowerPlayer> players = playerMapper.selectList(wrapper);

        // 3. 转换为VO
        GameDetailVO vo = new GameDetailVO();
        BeanUtils.copyProperties(game, vo);

        // 4. 填充玩家信息
        List<GameDetailVO.PlayerInfo> playerInfos = new java.util.ArrayList<>();
        for (FlyingFlowerPlayer player : players) {
            GameDetailVO.PlayerInfo info = new GameDetailVO.PlayerInfo();
            info.setId(player.getId());
            info.setIsAi(player.getIsAi());
            info.setTurnOrder(player.getTurnOrder());

            if (!player.getIsAi()) {
                User user = userMapper.selectById(player.getUserId());
                if (user != null) {
                    info.setUserId(user.getId());
                    info.setUsername(user.getUsername());
                    info.setAvatar(user.getAvatar());
                    info.setLevel(user.getLevel());
                }
            }

            playerInfos.add(info);
        }

        vo.setPlayers(playerInfos);

        return vo;
    }

    /**
     * 生成6位房间号
     * 使用大写字母和数字组合,排除易混淆字符(0O1I)
     */
    private String generateRoomCode() {
        String chars = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ"; // 排除0,O,1,I
        Random random = new Random();
        StringBuilder sb = new StringBuilder();

        // 最多重试10次生成唯一房间号
        for (int attempt = 0; attempt < 10; attempt++) {
            sb.setLength(0);
            for (int i = 0; i < 6; i++) {
                sb.append(chars.charAt(random.nextInt(chars.length())));
            }

            String roomCode = sb.toString();
            FlyingFlowerGame existing = gameMapper.selectByRoomCode(roomCode);
            if (existing == null) {
                return roomCode;
            }
        }

        throw new BusinessException("生成房间号失败,请重试");
    }
}
