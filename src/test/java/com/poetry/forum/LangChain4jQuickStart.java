package com.poetry.forum;


import dev.langchain4j.model.openai.OpenAiChatModel;

public class LangChain4jQuickStart {
    public static void main(String[] args) {
        // 1. 创建模型实例（baseUrl 指向你自己部署的 OpenAI 兼容服务）
        OpenAiChatModel model = OpenAiChatModel.builder()
                .apiKey(LLM_API_KEY)   // 你的 key
                .baseUrl(LLM_API_URL)         // 注意去掉尾部空格
                .modelName(LLM_MODEL)                  // 模型名
                .temperature(0.7)
                .build();

        // 2. 单次调用
        String resp = model.generate(
                "飞花令，关键字“春”，已使用诗句：[春眠不觉晓，处处闻啼鸟]。请再对一句，只返回诗句本身，不要解释。"
        );
        System.out.println("AI 回复：" + resp);
    }
}