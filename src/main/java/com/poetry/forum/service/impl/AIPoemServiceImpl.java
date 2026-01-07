package com.poetry.forum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.poetry.forum.entity.FlyingFlowerGame;
import com.poetry.forum.entity.FlyingFlowerPlayer;
import com.poetry.forum.entity.FlyingFlowerRound;
import com.poetry.forum.entity.Poem;
import com.poetry.forum.enums.GameStateEnum;
import com.poetry.forum.exception.BusinessException;
import com.poetry.forum.mapper.FlyingFlowerGameMapper;
import com.poetry.forum.mapper.FlyingFlowerPlayerMapper;
import com.poetry.forum.mapper.FlyingFlowerRoundMapper;
import com.poetry.forum.mapper.PoemMapper;
import com.poetry.forum.service.AIPoemService;
import com.poetry.forum.service.impl.FeiHuaLingAIService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

/**
 * AI诗句生成服务实现
 */
@Service
@Slf4j
public class AIPoemServiceImpl implements AIPoemService {

    @Autowired
    private PoemMapper poemMapper;

    @Autowired
    private FlyingFlowerGameMapper gameMapper;

    @Autowired
    private FlyingFlowerRoundMapper roundMapper;

    @Autowired
    private FlyingFlowerPlayerMapper playerMapper;

    @Autowired
    private FeiHuaLingAIService feiHuaLingAIService;

    @Autowired
    private com.poetry.forum.websocket.GameWebSocketHandler webSocketHandler;

    @Override
    public String generateAIPoem(String keyword, Long gameId) {
        return generateAIPoem(keyword, gameId, null);
    }

    private String generateAIPoem(String keyword, Long gameId, String excludePoem) {
        log.info("AI生成诗句,关键字:{},游戏ID:{},排除:{}", keyword, gameId, excludePoem);

        // 优先使用AI模型生成诗句（更有挑战性和趣味性）
        try {
            String aiPoem = feiHuaLingAIService.generateAIResponse(gameId, excludePoem);
            if (aiPoem != null && !aiPoem.trim().isEmpty()) {
                log.info("AI模型生成诗句成功: {}", aiPoem);
                return aiPoem;
            }
        } catch (Exception e) {
            log.warn("AI模型生成失败，尝试从诗词库查找: {}", e.getMessage());
        }

        // 备选方案: 从诗词库随机查询
        String poem = findPoemFromLibrary(keyword, gameId, excludePoem);
        if (poem != null) {
            return poem;
        }

        // 如果都失败了,返回失败
        throw new BusinessException("AI无法找到合适的诗句,认输!");
    }

    @Override
    @Async
    @Transactional
    public void triggerAITurn(Long gameId) {
        triggerAITurn(gameId, null);
    }

    @Override
    @Async
    @Transactional
    public void triggerAITurn(Long gameId, String excludePoem) {
        log.info("触发AI回合,游戏ID:{},排除诗句:{}", gameId, excludePoem);

        try {
            // 1. 查询游戏
            FlyingFlowerGame game = gameMapper.selectById(gameId);
            if (game == null) {
                log.error("游戏不存在:{}", gameId);
                return;
            }

            // 验证游戏状态
            if (!GameStateEnum.PLAYING.getCode().equals(game.getStatus())) {
                log.warn("游戏未进行中:{}", gameId);
                return;
            }

            // 2. 模拟思考时间(2-5秒)
            Random random = new Random();
            int thinkTime = 2000 + random.nextInt(3000);
            Thread.sleep(thinkTime);

            // 3. AI生成诗句（传入需要排除的诗句）
            String content = generateAIPoem(game.getKeyword(), gameId, excludePoem);

            // 4. 创建AI回合记录
            FlyingFlowerRound round = new FlyingFlowerRound();
            round.setGameId(gameId);
            round.setRoundNumber(game.getCurrentRound());
            round.setPlayerId(null); // AI玩家
            round.setIsAi(true);
            round.setContent(content);
            round.setIsValid(true);

            // 查询诗词信息
            Poem poem = findPoemByContent(content);
            if (poem != null) {
                round.setPoemId(poem.getId());
                round.setPoemTitle(poem.getTitle());
                round.setPoemAuthor(poem.getAuthor());
                round.setPoemDynasty(poem.getDynasty());
            }

            round.setDuration((int) (thinkTime / 1000));
            roundMapper.insert(round);

            // 5. 更新游戏状态
            game.setCurrentRound(game.getCurrentRound() + 1);
            game.setLastActionTime(LocalDateTime.now());

            // 切换到人类玩家
            FlyingFlowerPlayer humanPlayer = switchToHumanPlayer(game);
            gameMapper.updateById(game);

            log.info("AI出招成功:{}", content);

            // 6. 通过WebSocket通知人类玩家
            if (humanPlayer != null && humanPlayer.getUserId() != null) {
                // 发送AI回复消息
                java.util.Map<String, Object> aiTurnData = new java.util.HashMap<>();
                aiTurnData.put("gameId", gameId);
                aiTurnData.put("roundNumber", round.getRoundNumber());
                aiTurnData.put("content", content);
                aiTurnData.put("isAi", true);
                aiTurnData.put("duration", round.getDuration());
                if (round.getPoemTitle() != null) {
                    aiTurnData.put("poemTitle", round.getPoemTitle());
                    aiTurnData.put("poemAuthor", round.getPoemAuthor());
                    aiTurnData.put("poemDynasty", round.getPoemDynasty());
                }

                webSocketHandler.sendToUser(humanPlayer.getUserId(), "AI_TURN", aiTurnData);
                log.info("已通知用户{}:AI出招", humanPlayer.getUserId());
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("AI回合被中断", e);
            // AI被中断,认输
            handleAIFailure(gameId);
        } catch (BusinessException e) {
            log.warn("AI无法找到诗句,认输:{}", e.getMessage());
            // AI无法找到诗句,认输
            handleAIFailure(gameId);
        } catch (Exception e) {
            log.error("AI出招失败", e);
            // AI失败,认输
            handleAIFailure(gameId);
        }
    }

    /**
     * 处理AI失败,结束游戏,人类玩家获胜
     */
    private void handleAIFailure(Long gameId) {
        try {
            FlyingFlowerGame game = gameMapper.selectById(gameId);
            if (game == null) {
                log.error("游戏不存在:{}", gameId);
                return;
            }

            // 查找人类玩家作为获胜者
            QueryWrapper<FlyingFlowerPlayer> wrapper = new QueryWrapper<>();
            wrapper.eq("game_id", gameId)
                    .eq("is_ai", false);
            FlyingFlowerPlayer humanPlayer = playerMapper.selectOne(wrapper);

            if (humanPlayer == null) {
                log.error("找不到人类玩家:{}", gameId);
                return;
            }

            // 更新游戏状态
            game.setStatus(GameStateEnum.FINISHED.getCode());
            game.setWinnerId(humanPlayer.getUserId());
            game.setFinishReason("ai_surrender");
            game.setFinishedAt(LocalDateTime.now());
            gameMapper.updateById(game);

            log.info("游戏{}结束,AI认输,获胜者:用户{}", gameId, humanPlayer.getUserId());

            // 通过WebSocket通知玩家
            java.util.Map<String, Object> endData = new java.util.HashMap<>();
            endData.put("gameId", gameId);
            endData.put("winner", "user");
            endData.put("reason", "ai_surrender");
            endData.put("winnerId", humanPlayer.getUserId());
            webSocketHandler.sendToUser(humanPlayer.getUserId(), "GAME_END", endData);

            // TODO: 更新排行榜
            // TODO: 发放奖励

        } catch (Exception e) {
            log.error("处理AI失败时出错", e);
        }
    }

    /**
     * 从诗词库查找包含关键字的诗句
     * 排除已使用的诗句
     */
    private String findPoemFromLibrary(String keyword, Long gameId, String excludePoem) {
        // 查询已使用的诗句ID
        QueryWrapper<FlyingFlowerRound> usedRoundsWrapper = new QueryWrapper<>();
        usedRoundsWrapper.eq("game_id", gameId)
                .isNotNull("poem_id");
        List<FlyingFlowerRound> usedRounds = roundMapper.selectList(usedRoundsWrapper);

        java.util.Set<Long> usedPoemIds = new java.util.HashSet<>();
        for (FlyingFlowerRound round : usedRounds) {
            if (round.getPoemId() != null) {
                usedPoemIds.add(round.getPoemId());
            }
        }

        // 查询包含关键字的诗词,排除已使用的
        QueryWrapper<Poem> wrapper = new QueryWrapper<>();
        wrapper.like("content", keyword);

        // 只有当有已使用的诗句时才排除,避免生成 id NOT IN () 的非法SQL
        if (!usedPoemIds.isEmpty()) {
            wrapper.notIn("id", usedPoemIds);
        }

        wrapper.last("ORDER BY RAND() LIMIT 10"); // 随机取10条

        List<Poem> poems = poemMapper.selectList(wrapper);

        if (poems == null || poems.isEmpty()) {
            return null;
        }

        // 随机选择一句，但要排除excludePoem
        Random random = new Random();
        for (int attempt = 0; attempt < 10; attempt++) {
            Poem selectedPoem = poems.get(random.nextInt(poems.size()));

            // 提取一句(假设内容按句号或换行分隔)
            String content = selectedPoem.getContent();
            String[] sentences = content.split("[。\n]");

            for (String sentence : sentences) {
                if (sentence.contains(keyword)) {
                    String candidate = sentence.trim();
                    // 检查是否需要排除
                    if (excludePoem == null || !candidate.equals(excludePoem)) {
                        return candidate;
                    }
                }
            }
        }

        // 如果都用过了，返回第一句（可能重复）
        Poem selectedPoem = poems.get(0);
        String content = selectedPoem.getContent();
        String[] sentences = content.split("[。\n]");
        return sentences[0].trim();
    }

    /**
     * 根据内容查询诗词
     */
    private Poem findPoemByContent(String content) {
        QueryWrapper<Poem> wrapper = new QueryWrapper<>();
        wrapper.like("content", content);
        wrapper.last("LIMIT 1");
        return poemMapper.selectOne(wrapper);
    }

    /**
     * 切换到人类玩家
     * AI出招后，需要将控制权交还给人类玩家
     * @return 人类玩家对象
     */
    private FlyingFlowerPlayer switchToHumanPlayer(FlyingFlowerGame game) {
        // 直接从玩家表中查询人类玩家（简单、可靠、适用所有模式）
        QueryWrapper<FlyingFlowerPlayer> playerWrapper = new QueryWrapper<>();
        playerWrapper.eq("game_id", game.getId())
                .eq("is_ai", false);

        FlyingFlowerPlayer humanPlayer = playerMapper.selectOne(playerWrapper);

        if (humanPlayer != null && humanPlayer.getUserId() != null) {
            game.setCurrentPlayerId(humanPlayer.getUserId());
            log.debug("AI出招完成,切换到人类玩家:{}", humanPlayer.getUserId());
            return humanPlayer;
        } else {
            log.error("无法找到人类玩家:gameId={}", game.getId());
            return null;
        }
    }
}
