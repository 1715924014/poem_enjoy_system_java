package com.poetry.forum.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.poetry.forum.dto.response.ValidationResultVO;
import com.poetry.forum.entity.Poem;
import com.poetry.forum.entity.FlyingFlowerRound;
import com.poetry.forum.exception.BusinessException;
import com.poetry.forum.mapper.FlyingFlowerRoundMapper;
import com.poetry.forum.mapper.PoemMapper;
import com.poetry.forum.service.PoemValidationService;
import dev.langchain4j.model.openai.OpenAiChatModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 诗句验证服务实现
 */
@Service
@Slf4j
public class PoemValidationServiceImpl implements PoemValidationService {

    @Autowired
    private PoemMapper poemMapper;

    @Autowired
    private FlyingFlowerRoundMapper roundMapper;

    @Value("${feihualing.llm.api-key}")
    private String llmApiKey;

    @Value("${feihualing.llm.api-url}")
    private String llmApiUrl;

    @Value("${feihualing.llm.model}")
    private String llmModel;

    // LLM模型实例（懒加载）
    private OpenAiChatModel llm;

    @Override
    public ValidationResultVO validatePoem(String content, String keyword, Long gameId) {
        ValidationResultVO result = new ValidationResultVO();
        result.setValid(false);

        // 1. 基础验证
        if (StrUtil.isBlank(content)) {
            result.setMessage("诗句不能为空");
            return result;
        }

        // 标准化诗句内容(去除空格和标点)
        String normalizedContent = normalizeContent(content);

        if (normalizedContent.length() < 2) {
            result.setMessage("诗句内容过短");
            return result;
        }

        // 2. 检查是否包含关键字
        if (!containsKeyword(normalizedContent, keyword)) {
            result.setMessage("诗句不包含关键字: " + keyword);
            return result;
        }

        // 3. 检查诗句是否已被使用
        if (isPoemUsed(normalizedContent, gameId)) {
            result.setMessage("该诗句已在游戏中使用过");
            return result;
        }

        // 4. 使用AI验证诗句（优先）或数据库验证（备选）
        Poem poem = findPoemInLibrary(normalizedContent);

        // 如果数据库中找不到，使用AI验证
        if (poem == null) {
            log.info("数据库未找到诗句，使用AI验证: {}", content);
            boolean isValidByAI = validatePoemByAI(content, keyword);

            if (!isValidByAI) {
                result.setMessage("AI验证：这不是有效的古诗词句");
                return result;
            }

            // AI验证通过，但没有数据库记录
            result.setValid(true);
            result.setMessage("验证通过（AI验证）");
            result.setPoemSource("AI验证");
            result.setIsAi(true);
            return result;
        }

        // 验证通过（数据库验证）
        result.setValid(true);
        result.setMessage("验证通过");
        result.setPoemSource(poem.getTitle() + "·" + poem.getAuthor());
        result.setPoemTitle(poem.getTitle());
        result.setPoemAuthor(poem.getAuthor());
        result.setPoemDynasty(poem.getDynasty());
        result.setIsAi(false);

        return result;
    }

    @Override
    public boolean containsKeyword(String content, String keyword) {
        if (StrUtil.isBlank(content) || StrUtil.isBlank(keyword)) {
            return false;
        }

        // 简单检查是否包含关键字(支持简繁体统一)
        String normalizedContent = content.replaceAll("[^一-龥]", "");
        return normalizedContent.contains(keyword);
    }

    @Override
    public boolean isPoemExists(String content) {
        return findPoemInLibrary(content) != null;
    }

    @Override
    public boolean isPoemUsed(String content, Long gameId) {
        if (gameId == null) {
            return false;
        }

        String normalizedContent = normalizeContent(content);

        // 查询本局游戏是否已使用该诗句
        List<FlyingFlowerRound> rounds = roundMapper.selectByGameId(gameId);

        for (FlyingFlowerRound round : rounds) {
            if (round.getContent() != null) {
                String roundContent = normalizeContent(round.getContent());
                if (roundContent.equals(normalizedContent)) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * 标准化诗句内容(去除空格和标点符号)
     */
    private String normalizeContent(String content) {
        if (StrUtil.isBlank(content)) {
            return "";
        }

        return content
                .replaceAll("\\s+", "") // 去除空格
                .replaceAll("[，。！？、；：\"''（）【】《》]", ""); // 去除常见标点
    }

    /**
     * 在诗词库中查找诗句
     * 支持完全匹配和模糊匹配
     */
    private Poem findPoemInLibrary(String content) {
        String normalizedContent = normalizeContent(content);

        // 方案1: 完全匹配
        QueryWrapper<Poem> wrapper = new QueryWrapper<>();
        wrapper.apply("REPLACE(REPLACE(content, ' ', ''), '。', '') = {0}", normalizedContent);
        Poem poem = poemMapper.selectOne(wrapper);

        if (poem != null) {
            return poem;
        }

        // 方案2: 模糊匹配(容错处理)
        // 查询包含该诗句内容的诗词
        QueryWrapper<Poem> fuzzyWrapper = new QueryWrapper<>();
        fuzzyWrapper.like("content", normalizedContent.substring(0, Math.min(5, normalizedContent.length())));
        List<Poem> poems = poemMapper.selectList(fuzzyWrapper);

        // 简单匹配:如果诗词内容包含该诗句(允许个别字差异)
        for (Poem p : poems) {
            String poemContent = normalizeContent(p.getContent());
            if (poemContent.contains(normalizedContent) || normalizedContent.contains(poemContent)) {
                return p;
            }
        }

        return null;
    }

    /**
     * 使用AI验证诗句是否为有效的古诗词
     * @param content 诗句内容
     * @param keyword 关键字
     * @return 是否有效
     */
    private boolean validatePoemByAI(String content, String keyword) {
        try {
            // 构建验证提示词
            String prompt = buildValidationPrompt(content, keyword);

            // 调用LLM
            String response = getLLM().generate(prompt);

            // 解析AI响应
            return parseAIValidationResponse(response);

        } catch (Exception e) {
            log.error("AI验证失败: {}", e.getMessage());
            // AI验证失败时，默认返回false
            return false;
        }
    }

    /**
     * 构建AI验证提示词
     */
    private String buildValidationPrompt(String content, String keyword) {
        return String.format(
                "请判断以下内容是否为真实的古诗词句：\n" +
                        "诗句：%s\n" +
                        "关键字：%s\n\n" +
                        "判断标准：\n" +
                        "1. 是否为真实存在的古诗词句（可以是唐诗、宋词、元曲等）\n" +
                        "2. 是否包含关键字\"%s\"\n" +
                        "3. 不是现代人编造的假古诗\n\n" +
                        "请只回答：有效 或 无效   /no_think",
                content, keyword, keyword
        );
    }

    /**
     * 解析AI验证响应
     */
    private boolean parseAIValidationResponse(String response) {
        if (StrUtil.isBlank(response)) {
            return false;
        }

        String normalizedResponse = response.trim().toLowerCase();

        // 检查是否包含"有效"
        if (normalizedResponse.contains("有效") || normalizedResponse.contains("true")) {
            return true;
        }

        // 检查是否包含"无效"
        if (normalizedResponse.contains("无效") || normalizedResponse.contains("false")) {
            return false;
        }

        // 默认返回false
        log.warn("无法解析AI验证响应: {}", response);
        return false;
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
                            .temperature(0.3) // 降低温度，提高准确性
                            .build();
                    log.info("LLM模型初始化成功（验证服务）: {}", llmModel);
                }
            }
        }
        return llm;
    }
}
