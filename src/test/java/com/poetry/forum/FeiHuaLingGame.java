package com.poetry.forum;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.*;
import dev.langchain4j.model.openai.OpenAiChatModel;


/**
 * 飞花令游戏类
 */
public class FeiHuaLingGame {

    // LLM配置
    private static final String LLM_API_KEY = "xx";
    private static final String LLM_API_URL = "xx";
    private static final String LLM_MODEL = "xx";

    private String targetWord;  // 关键字
    private List<Map<String, String>> history;  // 对话历史
    private List<String> usedPoems;  // 已使用的诗句
    private ObjectMapper objectMapper;

    // ① 创建一次，复用到底（线程安全）
    private final OpenAiChatModel llm = OpenAiChatModel.builder()
            .apiKey(LLM_API_KEY)
            .baseUrl(LLM_API_URL) // 去掉尾部空格
            .modelName(LLM_MODEL)
            .temperature(0.7)
            .build();

    // 备选诗句库
    private static final Map<String, List<String>> FALLBACK_POEMS = new HashMap<>();

    static {
//        FALLBACK_POEMS.put("春", Arrays.asList(
//                "春眠不觉晓,处处闻啼鸟",
//                "春风又绿江南岸,明月何时照我还",
//                "春色满园关不住,一枝红杏出墙来",
//                "春江潮水连海平,海上明月共潮生",
//                "好雨知时节,当春乃发生"
//        ));
        FALLBACK_POEMS.put("花", Arrays.asList(
                "花开堪折直须折,莫待无花空折枝",
                "人面不知何处去,桃花依旧笑春风",
                "落花人独立,微雨燕双飞",
                "花间一壶酒,独酌无相亲"
        ));
        FALLBACK_POEMS.put("月", Arrays.asList(
                "明月几时有,把酒问青天",
                "床前明月光,疑是地上霜",
                "海上生明月,天涯共此时",
                "月落乌啼霜满天,江枫渔火对愁眠"
        ));
    }

    /**
     * 构造函数
     * @param targetWord 飞花令的关键字，默认为"春"
     */
    public FeiHuaLingGame(String targetWord) {
        this.targetWord = targetWord != null ? targetWord : "春";
        this.history = new ArrayList<>();
        this.usedPoems = new ArrayList<>();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * 验证诗句是否有效
     * @param poem 待验证的诗句
     * @return 是否有效
     */
    public boolean isValidPoem(String poem) {
        // 去除空格和标点
        String cleanPoem = poem.replaceAll("[，。！？、；：\"'《》\\s]", "");

        // 检查是否包含关键字
        if (!cleanPoem.contains(targetWord)) {
            return false;
        }

        // 检查是否重复
        for (String usedPoem : usedPoems) {
            String cleanUsedPoem = usedPoem.replaceAll("[，。！？、；：\"'《》\\s]", "");
            if (cleanPoem.equals(cleanUsedPoem)) {
                return false;
            }
        }

        return true;
    }

    /**
     * 添加用户输入的诗句
     * @param poem 用户输入的诗句
     * @return 包含验证结果的Map
     */
    public Map<String, Object> addUserPoem(String poem) {
        Map<String, Object> result = new HashMap<>();

        if (!isValidPoem(poem)) {
            if (!poem.contains(targetWord)) {
                result.put("valid", false);
                result.put("message", "诗句中必须包含'" + targetWord + "'字！");
            } else {
                result.put("valid", false);
                result.put("message", "这句诗已经说过了，请换一句！");
            }
            return result;
        }

        Map<String, String> userMessage = new HashMap<>();
        userMessage.put("role", "user");
        userMessage.put("content", poem);
        history.add(userMessage);
        usedPoems.add(poem);

        result.put("valid", true);
        result.put("message", "有效的诗句！");
        return result;
    }

    /**
     * 获取AI的回复诗句
     * @return AI回复的诗句
     * @throws Exception 如果API调用失败
     */
    public String getAiResponse() throws Exception {
        // 构建提示词
        String prompt = buildPrompt();

        // 调用LLM
        String response = callLLM(prompt);

        // 提取诗句
        String poem = extractPoem(response);

        // 验证并重试（最多3次）
        int retryCount = 0;
        while (!isValidPoem(poem) && retryCount < 3) {
            retryCount++;
            prompt = buildRetryPrompt(poem);
            response = callLLM(prompt);
            poem = extractPoem(response);
        }

        // 如果仍然无效，从预设列表中选择
        if (!isValidPoem(poem)) {
            poem = getFallbackPoem();
        }

        Map<String, String> aiMessage = new HashMap<>();
        aiMessage.put("role", "assistant");
        aiMessage.put("content", poem);
        history.add(aiMessage);
        usedPoems.add(poem);

        return poem;
    }

    /**
     * 调用LLM API
     * @param prompt 提示词
     * @return LLM的回复
     * @throws Exception 如果API调用失败
     */

    private String callLLM(String prompt) {
        try {
            return llm.generate(prompt);   // 同步阻塞，已带重试
        } catch (Exception e) {
            throw new RuntimeException("LLM 调用失败: " + e.getMessage(), e);
        }
    }
    /**
     * 构建给LLM的提示词
     * @return 提示词
     */
    private String buildPrompt() {
        StringBuilder usedPoemsText = new StringBuilder();
        if (usedPoems.isEmpty()) {
            usedPoemsText.append("（暂无）");
        } else {
            for (String poem : usedPoems) {
                usedPoemsText.append("- ").append(poem).append("\n");
            }
        }

        return String.format(
                "你现在在玩飞花令游戏，关键字是\"%s\"。\n\n" +
                        "游戏规则：\n" +
                        "1. 必须回复一句包含\"%s\"字的古诗词\n" +
                        "2. 不能重复已经说过的诗句\n" +
                        "3. 只回复诗句本身，不要添加任何解释或说明\n\n" +
                        "已使用的诗句：\n%s\n" +
                        "现在轮到你了，请对一句包含\"%s\"字的诗句：   /no_think",
                targetWord, targetWord, usedPoemsText.toString(), targetWord
        );
    }

    /**
     * 构建重试提示词
     * @param invalidPoem 无效的诗句
     * @return 重试提示词
     */
    private String buildRetryPrompt(String invalidPoem) {
        String reason = usedPoems.contains(invalidPoem) ? "重复了" : "不包含'" + targetWord + "'字";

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
                invalidPoem, reason, targetWord, usedPoemsText.toString()
        );
    }

    /**
     * 从AI回复中提取诗句
     * @param response AI的原始回复
     * @return 提取的诗句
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
     * 当AI无法生成有效诗句时，从预设列表中选择
     * @return 备选诗句
     */
    private String getFallbackPoem() {
        List<String> poems = FALLBACK_POEMS.getOrDefault(
                targetWord,
                Collections.singletonList("抱歉，我一时想不出包含'" + targetWord + "'字的诗句了")
        );

        // 选择一个未使用的诗句
        for (String poem : poems) {
            if (isValidPoem(poem)) {
                return poem;
            }
        }

        return poems.get(0);  // 如果都用过了，返回第一个
    }

    /**
     * 获取对话历史
     * @return 对话历史列表
     */
    public List<Map<String, String>> getHistory() {
        return new ArrayList<>(history);
    }

    /**
     * 重置游戏
     * @param newTargetWord 新的关键字，如果为null则保持当前关键字
     */
    public void reset(String newTargetWord) {
        if (newTargetWord != null) {
            this.targetWord = newTargetWord;
        }
        this.history.clear();
        this.usedPoems.clear();
    }

    /**
     * 辅助方法：重复字符串（JDK 8兼容）
     * @param str 要重复的字符串
     * @param times 重复次数
     * @return 重复后的字符串
     */
    private static String repeatString(String str, int times) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < times; i++) {
            sb.append(str);
        }
        return sb.toString();
    }

    /**
     * 示例：命令行游戏
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        FeiHuaLingGame game = new FeiHuaLingGame("春");

        System.out.println("🌸 飞花令游戏开始！关键字是：" + game.targetWord);
        System.out.println(repeatString("=", 50));

        int roundNum = 1;

        while (true) {
            System.out.println("\n第 " + roundNum + " 回合");
            System.out.println(repeatString("-", 50));

            // 用户输入
            System.out.print("👤 请输入您的诗句（输入'退出'结束游戏）：");
            String userPoem = scanner.nextLine().trim();

            if ("退出".equals(userPoem)) {
                System.out.println("\n游戏结束！");
                break;
            }

            // 验证用户输入
            Map<String, Object> result = game.addUserPoem(userPoem);
            if (!(Boolean) result.get("valid")) {
                System.out.println("❌ " + result.get("message"));
                continue;
            }

            System.out.println("✅ 有效诗句！");

            // AI回复
            System.out.println("\n🤖 AI正在思考...");
            try {
                String aiPoem = game.getAiResponse();
                System.out.println("🤖 AI：" + aiPoem);
            } catch (Exception e) {
                System.err.println("❌ AI回复失败：" + e.getMessage());
                break;
            }

            roundNum++;
        }

        // 显示游戏历史
        System.out.println("\n" + repeatString("=", 50));
        System.out.println("📜 游戏历史：");
        List<Map<String, String>> history = game.getHistory();
        for (int i = 0; i < history.size(); i++) {
            Map<String, String> entry = history.get(i);
            String role = "user".equals(entry.get("role")) ? "👤 用户" : "🤖 AI";
            System.out.println((i + 1) + ". " + role + "：" + entry.get("content"));
        }

        scanner.close();
    }
}