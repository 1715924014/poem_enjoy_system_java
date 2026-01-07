package com.poetry.forum.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.poetry.forum.dto.request.MetricalCheckRequest;
import com.poetry.forum.dto.response.MetricalCheckResponse;
import com.poetry.forum.service.MetricalAssistantService;
import dev.langchain4j.model.openai.OpenAiChatModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 格律助手服务实现类
 * 使用AI检查诗词的格律（平仄、押韵、对仗等）
 */
@Service
@Slf4j
public class MetricalAssistantServiceImpl implements MetricalAssistantService {

    @Value("${metrical.llm.api-key:#{null}}")
    private String llmApiKey;

    @Value("${metrical.llm.api-url:#{null}}")
    private String llmApiUrl;

    @Value("${metrical.llm.model:Qwen2.5-14B-Instruct}")
    private String llmModel;

    @Value("${feihualing.llm.api-key:#{null}}")
    private String fallbackLlmApiKey;

    @Value("${feihualing.llm.api-url:#{null}}")
    private String fallbackLlmApiUrl;

    // LLM模型实例（懒加载）
    private OpenAiChatModel llm;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 获取LLM实例（懒加载）
     */
    private OpenAiChatModel getLLM() {
        if (llm == null) {
            synchronized (this) {
                if (llm == null) {
                    String apiKey = llmApiKey != null ? llmApiKey : fallbackLlmApiKey;
                    String apiUrl = llmApiUrl != null ? llmApiUrl : fallbackLlmApiUrl;

                    if (apiKey == null || apiUrl == null) {
                        throw new RuntimeException("格律助手AI配置未设置，请在配置文件中设置 metrical.llm 或 feihualing.llm 的配置");
                    }

                    llm = OpenAiChatModel.builder()
                            .apiKey(apiKey)
                            .baseUrl(apiUrl)
                            .modelName(llmModel)
                            .temperature(0.3)  // 降低温度，获得更准确的分析
                            .build();
                    log.info("格律助手LLM模型初始化成功: {}", llmModel);
                }
            }
        }
        return llm;
    }

    @Override
    public MetricalCheckResponse checkMetrical(MetricalCheckRequest request) {
        log.info("开始检查诗词格律，类型: {}, 内容: {}", request.getPoemType(), request.getContent());

        MetricalCheckResponse response = new MetricalCheckResponse();
        response.setOriginalContent(request.getContent());

        try {
            // 构建提示词
            String prompt = buildMetricalCheckPrompt(request);

            // 调用AI
            String aiResponse = callLLM(prompt+"/no_think");
            log.info("AI响应: {}", aiResponse);

            // 解析AI响应
            parseAIResponse(response, aiResponse);

            // 如果不是严格模式，进行宽容处理
            if (!request.getStrictMode() && !response.getIsMetricalCorrect()) {
                // 宽松模式：分数达到60分就算合格
                if (response.getScore() != null && response.getScore() >= 60) {
                    response.setIsMetricalCorrect(true);
                    log.info("宽松模式：分数{}达到60分，视为合格", response.getScore());
                }
            }

        } catch (Exception e) {
            log.error("格律检查失败", e);
            response.setIsMetricalCorrect(false);
            response.setScore(0);
            response.setSuggestions(Collections.singletonList("格律检查失败：" + e.getMessage()));
        }

        return response;
    }

    @Override
    public String getMetricalSuggestions(String content, String poemType) {
        log.info("获取格律建议，类型: {}", poemType);

        String prompt = String.format(
                "请为以下%s提供格律改进建议，要求简洁明了，直接指出问题和修改方案：\n\n" +
                        "诗词内容：%s\n\n" +
                        "【重要】请直接返回纯JSON格式，不要使用markdown代码块标记。\n" +
                        "请以JSON格式返回，格式如下：\n" +
                        "{\n" +
                        "  \"suggestions\": [\n" +
                        "    \"问题1及修改建议\",\n" +
                        "    \"问题2及修改建议\"\n" +
                        "  ]\n" +
                        "}",
                poemType, content
        );

        try {
            String response = callLLM(prompt);

            // 清理响应中的markdown标记
            String cleanedResponse = response.trim();
            if (cleanedResponse.startsWith("```json")) {
                cleanedResponse = cleanedResponse.substring(7);
            } else if (cleanedResponse.startsWith("```")) {
                cleanedResponse = cleanedResponse.substring(3);
            }
            if (cleanedResponse.endsWith("```")) {
                cleanedResponse = cleanedResponse.substring(0, cleanedResponse.length() - 3);
            }
            cleanedResponse = cleanedResponse.trim();

            // 尝试解析JSON
            try {
                JsonNode root = objectMapper.readTree(cleanedResponse);
                JsonNode suggestionsNode = root.get("suggestions");
                if (suggestionsNode != null && suggestionsNode.isArray()) {
                    StringBuilder sb = new StringBuilder();
                    for (JsonNode node : suggestionsNode) {
                        sb.append("- ").append(node.asText()).append("\n");
                    }
                    return sb.toString();
                }
            } catch (JsonProcessingException e) {
                log.warn("JSON解析失败，返回原始响应", e);
            }

            return response;
        } catch (Exception e) {
            log.error("获取格律建议失败", e);
            return "抱歉，格律建议生成失败，请稍后重试。";
        }
    }

    /**
     * 构建格律检查提示词
     */
    private String buildMetricalCheckPrompt(MetricalCheckRequest request) {
        StringBuilder prompt = new StringBuilder();

        prompt.append("你是一位专业的古诗词格律专家。请分析以下").append(request.getPoemType()).append("的格律。\n\n");
        prompt.append("诗词内容：").append(request.getContent()).append("\n\n");

        prompt.append("请从以下几个方面进行分析：\n");
        prompt.append("1. **平仄分析**：检查每句的平仄是否符合格律要求\n");
        prompt.append("2. **押韵分析**：检查韵脚字是否符合韵部，押韵是否正确\n");

        if ("五律".equals(request.getPoemType()) || "七律".equals(request.getPoemType())) {
            prompt.append("3. **对仗分析**：检查颔联和颈联的对仗是否工整\n");
        }

        if (request.getRhymeScheme() != null && !request.getRhymeScheme().isEmpty()) {
            prompt.append("\n特别注意：请检查是否使用").append(request.getRhymeScheme()).append("韵部。\n");
        }

        prompt.append(request.getStrictMode() ? "\n**严格模式**：请严格按照格律标准检查。\n" : "\n**宽松模式**：可以适当宽容，允许少量不符合格律的情况。\n");

        prompt.append("\n【重要】请直接返回纯JSON格式，不要使用markdown代码块标记（不要```json和```），直接返回JSON对象。\n");

        prompt.append("\n请以JSON格式返回分析结果，格式如下：\n");
        prompt.append("{\n");
        prompt.append("  \"isMetricalCorrect\": true/false,\n");
        prompt.append("  \"score\": 0-100,\n");
        prompt.append("  \"analysis\": {\n");
        prompt.append("    \"toneAnalysis\": {\n");
        prompt.append("      \"isCorrect\": true/false,\n");
        prompt.append("      \"lineTones\": [\n");
        prompt.append("        {\"sentence\": \"第一句\", \"tonePattern\": \"平平仄仄\", \"isCorrect\": true, \"errorPositions\": []},\n");
        prompt.append("        ...\n");
        prompt.append("      ],\n");
        prompt.append("      \"errors\": [\"错误说明1\", \"错误说明2\"]\n");
        prompt.append("    },\n");
        prompt.append("    \"rhymeAnalysis\": {\n");
        prompt.append("      \"isCorrect\": true/false,\n");
        prompt.append("      \"rhymeWords\": [\"光\", \"霜\", \"乡\"],\n");
        prompt.append("      \"rhymeScheme\": \"阳平\",\n");
        prompt.append("      \"errors\": []\n");
        prompt.append("    }");

        if ("五律".equals(request.getPoemType()) || "七律".equals(request.getPoemType())) {
            prompt.append(",\n");
            prompt.append("    \"parallelismAnalysis\": {\n");
            prompt.append("      \"isCorrect\": true/false,\n");
            prompt.append("      \"couplet1\": \"颔联对仗评价\",\n");
            prompt.append("      \"couplet2\": \"颈联对仗评价\",\n");
            prompt.append("      \"comments\": [\"评价1\", \"评价2\"]\n");
            prompt.append("    }\n");
        }

        prompt.append("  },\n");
        prompt.append("  \"suggestions\": [\"改进建议1\", \"改进建议2\"]\n");
        prompt.append("}\n");

        return prompt.toString();
    }

    /**
     * 调用LLM
     */
    private String callLLM(String prompt) {
        try {
            return getLLM().generate(prompt);
        } catch (Exception e) {
            throw new RuntimeException("LLM调用失败: " + e.getMessage(), e);
        }
    }

    /**
     * 解析AI响应
     */
    private void parseAIResponse(MetricalCheckResponse response, String aiResponse) {
        try {
            // 清理AI响应：移除markdown代码块标记
            String cleanedResponse = aiResponse.trim();

            // 移除开头的```json或```
            if (cleanedResponse.startsWith("```json")) {
                cleanedResponse = cleanedResponse.substring(7);
            } else if (cleanedResponse.startsWith("```")) {
                cleanedResponse = cleanedResponse.substring(3);
            }

            // 移除结尾的```
            if (cleanedResponse.endsWith("```")) {
                cleanedResponse = cleanedResponse.substring(0, cleanedResponse.length() - 3);
            }

            cleanedResponse = cleanedResponse.trim();

            log.debug("清理后的AI响应: {}", cleanedResponse);

            // 尝试解析JSON
            JsonNode root = objectMapper.readTree(cleanedResponse);

            // 解析总体结果
            response.setIsMetricalCorrect(root.path("isMetricalCorrect").asBoolean(false));
            response.setScore(root.path("score").asInt(0));

            // 解析分析详情
            JsonNode analysisNode = root.path("analysis");
            if (analysisNode.isObject()) {
                MetricalCheckResponse.MetricalAnalysis analysis = new MetricalCheckResponse.MetricalAnalysis();

                // 解析平仄分析
                JsonNode toneAnalysisNode = analysisNode.path("toneAnalysis");
                if (toneAnalysisNode.isObject()) {
                    MetricalCheckResponse.MetricalAnalysis.ToneAnalysis toneAnalysis =
                            new MetricalCheckResponse.MetricalAnalysis.ToneAnalysis();

                    toneAnalysis.setIsCorrect(toneAnalysisNode.path("isCorrect").asBoolean(false));

                    // 解析每句平仄
                    List<MetricalCheckResponse.LineTone> lineTones = new ArrayList<>();
                    JsonNode lineTonesNode = toneAnalysisNode.path("lineTones");
                    if (lineTonesNode.isArray()) {
                        for (JsonNode lineNode : lineTonesNode) {
                            MetricalCheckResponse.LineTone lineTone = new MetricalCheckResponse.LineTone();
                            lineTone.setSentence(lineNode.path("sentence").asText());
                            lineTone.setTonePattern(lineNode.path("tonePattern").asText());
                            lineTone.setIsCorrect(lineNode.path("isCorrect").asBoolean(false));

                            // 解析错误位置
                            List<Integer> errorPositions = new ArrayList<>();
                            JsonNode positionsNode = lineNode.path("errorPositions");
                            if (positionsNode.isArray()) {
                                for (JsonNode posNode : positionsNode) {
                                    errorPositions.add(posNode.asInt());
                                }
                            }
                            lineTone.setErrorPositions(errorPositions);

                            lineTones.add(lineTone);
                        }
                    }
                    toneAnalysis.setLineTones(lineTones);

                    // 解析错误说明
                    List<String> toneErrors = new ArrayList<>();
                    JsonNode toneErrorsNode = toneAnalysisNode.path("errors");
                    if (toneErrorsNode.isArray()) {
                        for (JsonNode errorNode : toneErrorsNode) {
                            toneErrors.add(errorNode.asText());
                        }
                    }
                    toneAnalysis.setErrors(toneErrors);

                    analysis.setToneAnalysis(toneAnalysis);
                }

                // 解析押韵分析
                JsonNode rhymeAnalysisNode = analysisNode.path("rhymeAnalysis");
                if (rhymeAnalysisNode.isObject()) {
                    MetricalCheckResponse.MetricalAnalysis.RhymeAnalysis rhymeAnalysis =
                            new MetricalCheckResponse.MetricalAnalysis.RhymeAnalysis();

                    rhymeAnalysis.setIsCorrect(rhymeAnalysisNode.path("isCorrect").asBoolean(false));

                    // 解析韵脚字
                    List<String> rhymeWords = new ArrayList<>();
                    JsonNode rhymeWordsNode = rhymeAnalysisNode.path("rhymeWords");
                    if (rhymeWordsNode.isArray()) {
                        for (JsonNode wordNode : rhymeWordsNode) {
                            rhymeWords.add(wordNode.asText());
                        }
                    }
                    rhymeAnalysis.setRhymeWords(rhymeWords);

                    rhymeAnalysis.setRhymeScheme(rhymeAnalysisNode.path("rhymeScheme").asText());

                    // 解析错误说明
                    List<String> rhymeErrors = new ArrayList<>();
                    JsonNode rhymeErrorsNode = rhymeAnalysisNode.path("errors");
                    if (rhymeErrorsNode.isArray()) {
                        for (JsonNode errorNode : rhymeErrorsNode) {
                            rhymeErrors.add(errorNode.asText());
                        }
                    }
                    rhymeAnalysis.setErrors(rhymeErrors);

                    analysis.setRhymeAnalysis(rhymeAnalysis);
                }

                // 解析对仗分析（仅律诗）
                JsonNode parallelismNode = analysisNode.path("parallelismAnalysis");
                if (parallelismNode.isObject()) {
                    MetricalCheckResponse.MetricalAnalysis.ParallelismAnalysis parallelismAnalysis =
                            new MetricalCheckResponse.MetricalAnalysis.ParallelismAnalysis();

                    parallelismAnalysis.setIsCorrect(parallelismNode.path("isCorrect").asBoolean(false));
                    parallelismAnalysis.setCouplet1(parallelismNode.path("couplet1").asText());
                    parallelismAnalysis.setCouplet2(parallelismNode.path("couplet2").asText());

                    List<String> comments = new ArrayList<>();
                    JsonNode commentsNode = parallelismNode.path("comments");
                    if (commentsNode.isArray()) {
                        for (JsonNode commentNode : commentsNode) {
                            comments.add(commentNode.asText());
                        }
                    }
                    parallelismAnalysis.setComments(comments);

                    analysis.setParallelismAnalysis(parallelismAnalysis);
                }

                response.setAnalysis(analysis);
            }

            // 解析改进建议
            List<String> suggestions = new ArrayList<>();
            JsonNode suggestionsNode = root.path("suggestions");
            if (suggestionsNode.isArray()) {
                for (JsonNode suggestionNode : suggestionsNode) {
                    suggestions.add(suggestionNode.asText());
                }
            }
            response.setSuggestions(suggestions);

        } catch (JsonProcessingException e) {
            log.warn("JSON解析失败，使用默认值", e);
            // JSON解析失败，使用默认值
            response.setIsMetricalCorrect(false);
            response.setScore(0);
            response.setSuggestions(Collections.singletonList("AI响应格式错误，请重试"));
        }
    }
}
