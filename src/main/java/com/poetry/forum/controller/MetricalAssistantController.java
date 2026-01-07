package com.poetry.forum.controller;

import com.poetry.forum.common.Result;
import com.poetry.forum.dto.request.MetricalCheckRequest;
import com.poetry.forum.dto.response.MetricalCheckResponse;
import com.poetry.forum.service.MetricalAssistantService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 格律助手控制器
 * 提供诗词格律检查功能
 */
@RestController
@RequestMapping("/metrical")
@Slf4j
public class MetricalAssistantController {

    @Autowired
    private MetricalAssistantService metricalAssistantService;

    /**
     * 检查诗词格律
     */
    @PostMapping("/check")
    public Result<MetricalCheckResponse> checkMetrical(@Valid @RequestBody MetricalCheckRequest request) {
        log.info("收到格律检查请求，类型: {}, 内容长度: {}",
                request.getPoemType(), request.getContent().length());

        try {
            MetricalCheckResponse response = metricalAssistantService.checkMetrical(request);
            return Result.success(response);
        } catch (Exception e) {
            log.error("格律检查失败", e);
            return Result.error("格律检查失败: " + e.getMessage());
        }
    }

    /**
     * 获取格律改进建议
     */
    @GetMapping("/suggestions")
    public Result<String> getSuggestions(
            @RequestParam String content,
            @RequestParam String poemType) {
        log.info("收到格律建议请求，类型: {}", poemType);

        try {
            String suggestions = metricalAssistantService.getMetricalSuggestions(content, poemType);
            return Result.success(suggestions);
        } catch (Exception e) {
            log.error("获取格律建议失败", e);
            return Result.error("获取格律建议失败: " + e.getMessage());
        }
    }

    /**
     * 简化的格律检查接口（GET方法）
     */
    @GetMapping("/check")
    public Result<MetricalCheckResponse> checkMetricalSimple(
            @RequestParam String content,
            @RequestParam String poemType,
            @RequestParam(defaultValue = "false") Boolean strictMode) {
        log.info("收到简化格律检查请求，类型: {}", poemType);

        try {
            MetricalCheckRequest request = new MetricalCheckRequest();
            request.setContent(content);
            request.setPoemType(poemType);
            request.setStrictMode(strictMode);

            MetricalCheckResponse response = metricalAssistantService.checkMetrical(request);
            return Result.success(response);
        } catch (Exception e) {
            log.error("简化格律检查失败", e);
            return Result.error("格律检查失败: " + e.getMessage());
        }
    }
}
