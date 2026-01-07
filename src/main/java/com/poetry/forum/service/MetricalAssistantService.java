package com.poetry.forum.service;

import com.poetry.forum.dto.request.MetricalCheckRequest;
import com.poetry.forum.dto.response.MetricalCheckResponse;

/**
 * 格律助手服务接口
 */
public interface MetricalAssistantService {

    /**
     * 检查诗词格律
     * @param request 格律检查请求
     * @return 格律检查响应
     */
    MetricalCheckResponse checkMetrical(MetricalCheckRequest request);

    /**
     * 获取格律建议（AI辅助）
     * @param content 诗词内容
     * @param poemType 诗词类型
     * @return 改进建议
     */
    String getMetricalSuggestions(String content, String poemType);
}
