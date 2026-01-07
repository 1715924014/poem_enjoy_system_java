package com.poetry.forum.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * DFA敏感词过滤工具
 *
 * @author Poetry Forum Team
 * @since 2025-12-31
 */
@Component
@Slf4j
public class SensitiveWordFilter {

    /**
     * DFA树模型
     */
    private Map<String, Object> dfaMap = new HashMap<>();

    /**
     * 敏感词替换符
     */
    private static final char REPLACEMENT_CHAR = '*';

    /**
     * 初始化敏感词库
     *
     * @param sensitiveWords 敏感词列表
     */
    public void initSensitiveWords(List<String> sensitiveWords) {
        dfaMap.clear();
        for (String word : sensitiveWords) {
            if (word == null || word.isEmpty()) {
                continue;
            }
            Map<String, Object> nowMap = dfaMap;
            for (int i = 0; i < word.length(); i++) {
                char key = word.charAt(i);
                Object value = nowMap.get(String.valueOf(key));

                if (value != null) {
                    nowMap = (Map<String, Object>) value;
                } else {
                    Map<String, Object> newWordMap = new HashMap<>();
                    nowMap.put(String.valueOf(key), newWordMap);
                    nowMap = newWordMap;
                }

                // 最后一个字符标记为结束
                if (i == word.length() - 1) {
                    nowMap.put("isEnd", true);
                }
            }
        }
        log.info("敏感词库初始化完成,共{}个敏感词", sensitiveWords.size());
    }

    /**
     * 检查文本中是否包含敏感词
     *
     * @param text 待检查文本
     * @return 是否包含敏感词
     */
    public boolean contains(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }

        for (int i = 0; i < text.length(); i++) {
            int matchLength = checkSensitiveWord(text, i);
            if (matchLength > 0) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取文本中的所有敏感词
     *
     * @param text 待检查文本
     * @return 敏感词列表
     */
    public Set<String> getSensitiveWords(String text) {
        Set<String> sensitiveWords = new HashSet<>();
        if (text == null || text.isEmpty()) {
            return sensitiveWords;
        }

        for (int i = 0; i < text.length(); i++) {
            int matchLength = checkSensitiveWord(text, i);
            if (matchLength > 0) {
                String word = text.substring(i, i + matchLength);
                sensitiveWords.add(word);
                i = i + matchLength - 1; // 跳过已检测的部分
            }
        }
        return sensitiveWords;
    }

    /**
     * 替换文本中的敏感词
     *
     * @param text 待替换文本
     * @return 替换后的文本
     */
    public String replace(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        StringBuilder result = new StringBuilder(text);
        for (int i = 0; i < text.length(); i++) {
            int matchLength = checkSensitiveWord(text, i);
            if (matchLength > 0) {
                for (int j = i; j < i + matchLength; j++) {
                    result.setCharAt(j, REPLACEMENT_CHAR);
                }
                i = i + matchLength - 1; // 跳过已替换的部分
            }
        }
        return result.toString();
    }

    /**
     * 检查敏感词
     * 返回匹配的敏感词长度,0表示不匹配
     */
    private int checkSensitiveWord(String text, int beginIndex) {
        if (dfaMap.isEmpty()) {
            return 0;
        }

        int matchLength = 0;
        int maxLength = 0;
        Map<String, Object> nowMap = dfaMap;

        for (int i = beginIndex; i < text.length(); i++) {
            char key = text.charAt(i);
            Object value = nowMap.get(String.valueOf(key));

            if (value == null) {
                break;
            }

            matchLength++;
            nowMap = (Map<String, Object>) value;

            if (nowMap.containsKey("isEnd")) {
                maxLength = matchLength;
            }
        }

        return maxLength;
    }
}
