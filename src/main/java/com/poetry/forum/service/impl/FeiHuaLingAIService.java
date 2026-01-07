package com.poetry.forum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.poetry.forum.entity.FlyingFlowerGame;
import com.poetry.forum.entity.FlyingFlowerRound;
import com.poetry.forum.mapper.FlyingFlowerGameMapper;
import com.poetry.forum.mapper.FlyingFlowerRoundMapper;
import dev.langchain4j.model.openai.OpenAiChatModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 飞花令AI服务 - 负责AI在游戏中的交互
 */
@Service
@Slf4j
public class FeiHuaLingAIService {

    @Value("${feihualing.llm.api-key}")
    private String llmApiKey;

    @Value("${feihualing.llm.api-url}")
    private String llmApiUrl;

    @Value("${feihualing.llm.model}")
    private String llmModel;

    @Autowired
    private FlyingFlowerGameMapper gameMapper;

    @Autowired
    private FlyingFlowerRoundMapper roundMapper;

    // LLM模型实例（懒加载）
    private OpenAiChatModel llm;

    // 备选诗句库（用于AI无法生成时）
    private static final Map<String, List<String>> FALLBACK_POEMS = new HashMap<>();

    static {
        FALLBACK_POEMS.put("春", Arrays.asList(
                "春眠不觉晓,处处闻啼鸟",
                "春风又绿江南岸,明月何时照我还",
                "春色满园关不住,一枝红杏出墙来",
                "春江潮水连海平,海上明月共潮生",
                "好雨知时节,当春乃发生"
        ));
        FALLBACK_POEMS.put("花", Arrays.asList(
                "花开堪折直须折,莫待无花空折枝",
                "人面不知何处去,桃花依旧笑春风",
                "落花人独立,微雨燕双飞",
                "花间一壶酒,独酌无相亲",
                "感时花溅泪,恨别鸟惊心"
        ));
        FALLBACK_POEMS.put("月", Arrays.asList(
                "明月几时有,把酒问青天",
                "床前明月光,疑是地上霜",
                "海上生明月,天涯共此时",
                "月落乌啼霜满天,江枫渔火对愁眠",
                "举杯邀明月,对影成三人"
        ));
        FALLBACK_POEMS.put("风", Arrays.asList(
                "春风又绿江南岸,明月何时照我还",
                "夜来风雨声,花落知多少",
                "随风潜入夜,润物细无声",
                "风急天高猿啸哀,渚清沙白鸟飞回"
        ));
        FALLBACK_POEMS.put("雪", Arrays.asList(
                "窗含西岭千秋雪,门泊东吴万里船",
                "北风卷地白草折,胡天八月即飞雪",
                "孤舟蓑笠翁,独钓寒江雪",
                "遥知不是雪,为有暗香来"
        ));
    }

    /**
     * 获取LLM实例（懒加载）
     */
    private OpenAiChatModel getLLM() {
        if (llm == null) {
            synchronized (this) {
                if (llm == null) {
                    llm = OpenAiChatModel.builder()
                            .apiKey(llmApiKey)
                            .baseUrl(llmApiUrl)
                            .modelName(llmModel)
                            .temperature(0.7)
                            .build();
                    log.info("LLM模型初始化成功: {}", llmModel);
                }
            }
        }
        return llm;
    }

    /**
     * AI生成回复诗句
     * @param gameId 游戏ID
     * @return AI生成的诗句
     */
    public String generateAIResponse(Long gameId, String excludePoem) {
        log.info("AI正在为游戏{}生成诗句，排除: {}", gameId, excludePoem);

        // 1. 查询游戏信息
        FlyingFlowerGame game = gameMapper.selectById(gameId);
        if (game == null) {
            log.error("游戏{}不存在", gameId);
            return "抱歉，游戏不存在";
        }

        String keyword = game.getKeyword();

        // 2. 查询已使用的诗句
        List<FlyingFlowerRound> rounds = roundMapper.selectList(
                new QueryWrapper<FlyingFlowerRound>()
                        .eq("game_id", gameId)
                        .eq("is_valid", true)
                        .orderByAsc("round_number")
        );

        List<String> usedPoems = rounds.stream()
                .map(FlyingFlowerRound::getContent)
                .collect(Collectors.toList());

        // 如果需要排除的诗句不在usedPoems中，添加进去
        if (excludePoem != null && !usedPoems.contains(excludePoem)) {
            usedPoems.add(excludePoem);
            log.info("添加排除诗句到已使用列表: {}", excludePoem);
        }

        // 3. 构建提示词
        String prompt = buildPrompt(keyword, usedPoems);

        // 4. 调用LLM生成诗句
        String aiPoem = null;
        int retryCount = 0;
        int maxRetries = 3;

        while (retryCount < maxRetries) {
            try {
                String response = callLLM(prompt);
                aiPoem = extractPoem(response);

                // 验证诗句
                if (isValidPoem(aiPoem, keyword, usedPoems)) {
                    log.info("AI生成诗句成功: {}", aiPoem);
                    return aiPoem;
                } else {
                    log.warn("AI生成的诗句无效，重试中... ({}/{})", retryCount + 1, maxRetries);
                    prompt = buildRetryPrompt(keyword, usedPoems, aiPoem);
                    retryCount++;
                }
            } catch (Exception e) {
                log.error("AI调用失败，重试中... ({}/{})", retryCount + 1, maxRetries, e);
                retryCount++;
            }
        }

        // 5. 如果LLM失败，使用备选诗句库
        if (aiPoem == null || !isValidPoem(aiPoem, keyword, usedPoems)) {
            log.warn("AI生成失败，使用备选诗句库");
            aiPoem = getFallbackPoem(keyword, usedPoems);
        }

        return aiPoem;
    }

    /**
     * 调用LLM API
     */
    private String callLLM(String prompt) {
        try {
            return getLLM().generate(prompt);
        } catch (Exception e) {
            throw new RuntimeException("LLM调用失败: " + e.getMessage(), e);
        }
    }

    /**
     * 构建提示词
     */
    private String buildPrompt(String keyword, List<String> usedPoems) {
        StringBuilder usedPoemsText = new StringBuilder();
        if (usedPoems.isEmpty()) {
            usedPoemsText.append("（暂无）");
        } else {
            // 特别标记最后一句（用户刚说的）
            for (int i = 0; i < usedPoems.size(); i++) {
                String poem = usedPoems.get(i);
                if (i == usedPoems.size() - 1) {
                    usedPoemsText.append("- ").append(poem).append(" 【用户刚说的，绝对不能重复！】\n");
                } else {
                    usedPoemsText.append("- ").append(poem).append("\n");
                }
            }
        }

        return String.format(
                "你现在在玩飞花令游戏，关键字是\"%s\"。\n\n" +
                        "【重要规则】\n" +
                        "1. 必须回复一句包含\"%s\"字的古诗词\n" +
                        "2. 绝对不能重复已经说过的诗句（尤其是用户刚说的最后一句）\n" +
                        "3. 你必须对一句新的、不同的诗句\n" +
                        "4. 只回复诗句本身，不要添加任何解释或说明\n\n" +
                        "已使用的诗句：\n%s\n" +
                        "现在轮到你了，请对一句新的包含\"%s\"字的诗句（不要重复上面的任何一句）：   /no_think",
                keyword, keyword, usedPoemsText.toString(), keyword
        );
    }

    /**
     * 构建重试提示词
     */
    private String buildRetryPrompt(String keyword, List<String> usedPoems, String invalidPoem) {
        String reason = usedPoems.contains(invalidPoem) ? "重复了" : "不包含'" + keyword + "'字";

        StringBuilder usedPoemsText = new StringBuilder();
        for (String poem : usedPoems) {
            usedPoemsText.append("- ").append(poem).append("\n");
        }

        return String.format(
                "你上一次回复的诗句\"%s\"无效，因为它%s。\n\n" +
                        "请重新回复一句符合要求的诗句：\n" +
                        "1. 必须包含\"%s\"字\n" +
                        "2. 不能是以下已使用的诗句：\n%s" +
                        "3. 只回复诗句本身，不要添加任何解释\n\n" +
                        "请回复：   /no_think",
                invalidPoem, reason, keyword, usedPoemsText.toString()
        );
    }

    /**
     * 从AI回复中提取诗句
     */
    private String extractPoem(String response) {
        // 去除常见的前缀
        response = response.replaceAll("^(好的|那我来一句|让我想想|我来对|我对)[：：]?\\s*", "").trim();

        // 提取第一行或第一句
        String[] lines = response.split("\n");
        String poem = lines[0].trim();

        // 去除引号
        poem = poem.replaceAll("[\"'']", "");

        return poem;
    }

    /**
     * 验证诗句是否有效
     */
    private boolean isValidPoem(String poem, String keyword, List<String> usedPoems) {
        if (poem == null || poem.trim().isEmpty()) {
            return false;
        }

        // 标准化：去除空格和标点
        String cleanPoem = poem.replaceAll("[，。！？、；：\"'《》\\s]", "");

        // 1. 检查是否包含关键字
        if (!cleanPoem.contains(keyword)) {
            log.warn("AI诗句不包含关键字'{}': {}", keyword, poem);
            return false;
        }

        // 2. 检查是否与已使用的诗句重复
        for (String usedPoem : usedPoems) {
            String cleanUsedPoem = usedPoem.replaceAll("[，。！？、；：\"'《》\\s]", "");
            if (cleanPoem.equals(cleanUsedPoem)) {
                log.warn("AI诗句重复了已使用的诗句: {} == {}", poem, usedPoem);
                return false;
            }
        }

        // 3. 额外检查：AI诗句是否过于相似（编辑距离检查）
        for (String usedPoem : usedPoems) {
            String cleanUsedPoem = usedPoem.replaceAll("[，。！？、；：\"'《》\\s]", "");
            if (isTooSimilar(cleanPoem, cleanUsedPoem)) {
                log.warn("AI诗句与已使用的诗句过于相似: {} ~ {}", poem, usedPoem);
                return false;
            }
        }

        return true;
    }

    /**
     * 检查两个诗句是否过于相似
     * 使用编辑距离算法
     */
    private boolean isTooSimilar(String poem1, String poem2) {
        if (poem1.equals(poem2)) {
            return true;
        }

        // 如果长度差异太大，不相似
        int len1 = poem1.length();
        int len2 = poem2.length();
        if (Math.abs(len1 - len2) > 3) {
            return false;
        }

        // 计算编辑距离
        int maxLen = Math.max(len1, len2);
        int distance = levenshteinDistance(poem1, poem2);

        // 如果相似度超过80%，认为过于相似
        double similarity = 1.0 - (double) distance / maxLen;
        return similarity > 0.8;
    }

    /**
     * 计算编辑距离（Levenshtein距离）
     */
    private int levenshteinDistance(String s1, String s2) {
        int len1 = s1.length();
        int len2 = s2.length();

        int[][] dp = new int[len1 + 1][len2 + 1];

        for (int i = 0; i <= len1; i++) {
            dp[i][0] = i;
        }
        for (int j = 0; j <= len2; j++) {
            dp[0][j] = j;
        }

        for (int i = 1; i <= len1; i++) {
            for (int j = 1; j <= len2; j++) {
                if (s1.charAt(i - 1) == s2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1];
                } else {
                    dp[i][j] = Math.min(Math.min(dp[i - 1][j], dp[i][j - 1]), dp[i - 1][j - 1]) + 1;
                }
            }
        }

        return dp[len1][len2];
    }

    /**
     * 获取备选诗句
     */
    private String getFallbackPoem(String keyword, List<String> usedPoems) {
        List<String> poems = FALLBACK_POEMS.getOrDefault(keyword,
                Collections.singletonList("抱歉，我一时想不出包含'" + keyword + "'字的诗句了"));

        // 选择一个未使用的诗句
        for (String poem : poems) {
            if (isValidPoem(poem, keyword, usedPoems)) {
                log.info("使用备选诗句: {}", poem);
                return poem;
            }
        }

        // 如果都用过了，返回第一个（并标记重复）
        return poems.get(0);
    }

    /**
     * 个性化AI回复（增加趣味性）
     * @param mood AI的心情（可选）
     * @return 带有情感色彩的AI回复
     */
    public String generateAIResponseWithMood(Long gameId, String mood) {
        String poem = generateAIResponse(gameId, null);

        // 根据心情添加不同的前缀
        String prefix = "";
        if ("confident".equals(mood)) {
            prefix = "这题难不倒我！";
        } else if ("thinking".equals(mood)) {
            prefix = "让我想想... ";
        } else if ("excited".equals(mood)) {
            prefix = "好诗！我也来一句：";
        }

        return prefix.isEmpty() ? poem : prefix + poem;
    }
}