package com.poetry.forum.common;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;

/**
 * 性别字段反序列化器
 * 支持多种格式的性别值自动转换：
 * - 数字: 0, 1, 2
 * - 字符串: "unknown"/"0", "male"/"1", "female"/"2"
 *
 * @author Poetry Forum Team
 * @since 2025-01-07
 */
public class GenderDeserializer extends JsonDeserializer<Integer> {

    @Override
    public Integer deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String value = p.getValueAsString();

        // 如果为空，返回null
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        // 尝试直接解析为整数
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            // 如果不是数字，尝试解析字符串
            return parseGenderString(value.toLowerCase());
        }
    }

    /**
     * 解析性别字符串为数字
     *
     * @param genderStr 性别字符串（忽略大小写）
     * @return 性别代码: 0-未知, 1-男, 2-女
     */
    private Integer parseGenderString(String genderStr) {
        if (genderStr == null || genderStr.trim().isEmpty()) {
            return 0; // 默认未知
        }

        switch (genderStr.trim().toLowerCase()) {
            case "male":
            case "man":
            case "男":
            case "1":
                return 1;
            case "female":
            case "woman":
            case "女":
            case "2":
                return 2;
            case "unknown":
            case "secret":
            case "未知":
            case "保密":
            case "0":
            default:
                return 0;
        }
    }
}
