# 飞花令 AI 问题快速修复

## 问题总结

### 问题1: AI 总是返回"春眠不觉晓，处处闻啼鸟" ❌
**原因**: LLM API 调用失败，使用了备选诗句库的第一个诗句

### 问题2: 第二回合提示"请等待对方回合" ❌
**原因**: 前端回合判断逻辑过于复杂，导致误判

## 已修复 ✅

### 修复1: 移除前端回合判断

**文件**: `components/flying-flower-game.tsx`

**修改前**:
```typescript
// 检查是否轮到自己
const isMyTurn = currentRound?.currentPlayerId === myUserId ||
                (currentRound?.currentPlayerId === null && ...)

if (!isMyTurn && currentRound?.submissions && currentRound.submissions.length > 0) {
  setErrorMessage('请等待对方回合')
  return
}
```

**修改后**:
```typescript
// 移除前端的回合判断，让后端来验证
// 前端只负责提交和显示后端返回的错误
// 这样可以避免前端判断和后端不一致的问题
```

**效果**:
- ✅ 第二回合可以正常提交
- ✅ 后端返回"还未轮到你"时，前端会显示
- ✅ 避免前后端判断不一致

## 待修复 ⚠️

### 修复2: LLM API 连接问题（需要后端修改）

#### 诊断步骤

1. **检查后端日志**
```bash
tail -f logs/spring.log | grep -E "LLM|AI生成"
```

2. **查看是否看到这些错误**
```
LLM调用失败，重试中...
AI生成失败，使用备选诗句库
使用备选诗句: 春眠不觉晓,处处闻啼鸟
```


#### 临时解决方案（优化备选诗句库）

如果 LLM API 暂时无法修复，修改 `FeiHuaLingAIService.java`：

```java
// 文件: src/main/java/com/poetry/forum/service/impl/FeiHuaLingAIService.java

// 修改 getFallbackPoem 方法（第 272-286 行）
private String getFallbackPoem(String keyword, List<String> usedPoems) {
    List<String> poems = FALLBACK_POEMS.getOrDefault(keyword,
            Collections.singletonList("抱歉，我一时想不出包含'" + keyword + "'字的诗句了"));

    // ✅ 添加：随机打乱顺序
    Collections.shuffle(poems);

    // 选择一个未使用的诗句
    for (String poem : poems) {
        if (isValidPoem(poem, keyword, usedPoems)) {
            log.info("使用备选诗句: {}", poem);
            return poem;
        }
    }

    // 如果都用过了，返回 null 触发认输
    log.warn("所有备选诗句都已使用，AI认输");
    return null;
}
```

**效果**:
- ✅ AI 会随机返回备选诗句，不总是同一个
- ✅ 如果所有诗句都用完，AI 会认输
- ⚠️ 但仍然不是 LLM 生成的诗句

增加详细日志：

```java
// 修改 callLLM 方法（第 170-176 行）
private String callLLM(String prompt) {
    try {
        log.info("正在调用LLM API: {}", llmApiUrl);
        log.debug("Prompt: {}", prompt);
        String response = getLLM().generate(prompt);
        log.info("LLM响应成功: {}", response);
        return response;
    } catch (Exception e) {
        log.error("LLM调用失败", e);  // ← 添加详细错误
        throw new RuntimeException("LLM调用失败: " + e.getMessage(), e);
    }
}

// 修改 getLLM 方法（第 84-99 行）
private OpenAiChatModel getLLM() {
    if (llm == null) {
        synchronized (this) {
            if (llm == null) {
                llm = OpenAiChatModel.builder()
                        .apiKey(llmApiKey)
                        .baseUrl(llmApiUrl)
                        .modelName(llmModel)
                        .temperature(0.7)
                        .timeout(java.time.Duration.ofSeconds(30))  // ← 添加超时
                        .maxRetries(2)  // ← 添加重试
                        .build();
                log.info("LLM模型初始化成功: {}", llmModel);
            }
        }
    }
    return llm;
}
```

## 测试验证

### 1. 刷新前端页面
```bash
Ctrl + Shift + R (硬刷新)
```

### 2. 测试游戏流程

1. **创建游戏** - 选择关键字"月"
2. **第一回合** - 提交"床前明月光"
   - ✅ 应该能成功提交
   - ⚠️ AI 返回"春眠不觉晓"（如果 LLM 失败）
3. **第二回合** - 提交"海上生明月"
   - ✅ 应该能成功提交（问题2已修复）
   - ✅ 不应该提示"请等待对方回合"
4. **检查后端日志** - 查看 LLM 调用情况

### 3. 预期结果

#### 如果 LLM API 正常 ✅
```
AI返回: 明月几时有，把酒问青天
AI返回: 举杯邀明月，对影成三人
AI返回: 海上生明月，天涯共此时
... (每次都不同)
```

#### 如果 LLM API 失败 ⚠️
```
AI返回: 春眠不觉晓，处处闻啼鸟
AI返回: 春风又绿江南岸，明月何时照我还  (随机化后)
AI返回: 春色满园关不住，一枝红杏出墙来  (随机化后)
... (从备选库随机选择)
```

## 下一步行动

### 立即（已完成）
- ✅ 修复前端回合判断
- ✅ 刷新前端页面测试

### 短期（可选）
- ⚠️ 如果需要临时解决 AI 诗句固定问题：
  1. 修改 `FeiHuaLingAIService.java`
  2. 添加 `Collections.shuffle(poems)`
  3. 重启后端服务

### 长期（推荐）
- 🔧 修复 LLM API 连接问题
- 📊 增加详细日志，诊断 API 失败原因
- 🌐 检查网络、API Key、模型配置

## 相关文件

### 前端（已修改）
- ✅ `components/flying-flower-game.tsx` - 移除回合判断

### 后端（待修改）
- ⚠️ `src/main/java/com/poetry/forum/service/impl/FeiHuaLingAIService.java`
  - `getFallbackPoem()` - 添加随机性
  - `callLLM()` - 增加日志
  - `getLLM()` - 添加超时和重试

## 常见问题

### Q: 为什么 AI 总是返回"春眠不觉晓"？
A: LLM API 调用失败，使用了备选诗句库。临时方案是添加随机性，永久方案是修复 API 连接。

### Q: 第二回合为什么提示错误？
A: 已修复！移除了前端回合判断，让后端来验证。

### Q: 如何确认 LLM API 是否正常？
A: 查看后端日志，看是否有"LLM响应成功"的消息。

---

**修复时间**: 2026-01-06
**版本**: v5.1 (前端回合判断修复)
**状态**: ✅ 前端已修复，后端待优化
