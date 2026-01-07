# 飞花令游戏"诗句内容不能为空"错误修复

## 问题

```
提交诗句失败: "诗句内容不能为空"
```

## 根本原因

**前后端字段名不匹配**：

| 位置 | 字段名 | 说明 |
|-----|-------|------|
| 后端 `SubmitPoemRequest` | `content` | 诗句内容 |
| 后端 `RoundVO` | `content` | 诗句内容 |
| 前端 `SubmitPoemRequest` | `poem` ❌ | 错误 |
| 前端 `RoundVO` | `poem` ❌ | 错误 |

后端验证：
```java
@NotBlank(message = "诗句内容不能为空")
private String content;  // 期望 content 字段
```

前端发送：
```typescript
{
  poem: userInput.trim()  // ❌ 发送的是 poem 字段
}
```

结果：后端收到 `poem` 字段，但验证 `content` 字段为空，抛出验证错误。

## 已修复的文件

### ✅ 1. types/api.ts

**修复前**:
```typescript
export interface SubmitPoemRequest {
  poem: string  // ❌ 错误
}
```

**修复后**:
```typescript
export interface SubmitPoemRequest {
  content: string  // ✅ 匹配后端
}
```

### ✅ 2. components/flying-flower-game.tsx

**修复前**:
```typescript
await flyingFlowerService.submitPoem(currentGame.id, {
  poem: userInput.trim(),  // ❌ 错误
})
```

**修复后**:
```typescript
await flyingFlowerService.submitPoem(currentGame.id, {
  content: userInput.trim(),  // ✅ 正确
})
```

同时修复了显示逻辑：
```typescript
// ❌ 修复前
<p className="text-sm">{submission.poem}</p>
<p>{submission.player.username}</p>

// ✅ 修复后
<p className="text-sm">{submission.content}</p>
<p>{submission.playerName}</p>
{submission.isAi && <Badge>AI</Badge>}
```

### ✅ 3. components/flying-flower-game-v2.tsx

**修复前**:
```typescript
const result = await flyingFlowerService.submitPoem(currentGame.id, {
  poem: userInput.trim(),  // ❌
})
```

**修复后**:
```typescript
const result = await flyingFlowerService.submitPoem(currentGame.id, {
  content: userInput.trim(),  // ✅
})
```

## 字段映射总结

### SubmitPoemRequest (提交诗句)

| 前端字段 | 后端字段 | 类型 | 说明 |
|---------|---------|------|------|
| `content` | `content` | `string` | 诗句内容 ✅ |

### RoundVO (回合记录)

| 前端字段 | 后端字段 | 类型 | 说明 |
|---------|---------|------|------|
| `content` | `content` | `string` | 诗句内容 ✅ |
| `playerName` | `playerName` | `string` | 玩家名 ✅ |
| `isAi` | `isAi` | `boolean` | 是否AI ✅ |
| `isValid` | `isValid` | `boolean` | 是否有效 ✅ |
| `poemTitle` | `poemTitle` | `string?` | 诗词标题 ✅ |
| `poemAuthor` | `poemAuthor` | `string?` | 作者 ✅ |
| `poemDynasty` | `poemDynasty` | `string?` | 朝代 ✅ |
| `invalidReason` | `invalidReason` | `string?` | 无效原因 ✅ |

## 测试验证

修复后，提交诗句应该可以正常工作了：

1. **打开飞花令游戏**
   - 选择关键字（如"月"）
   - 点击"人机对战"

2. **提交诗句**
   - 输入：`床前明月光`
   - 点击"提交"或按回车

3. **预期结果**
   - ✅ 提交成功，显示Toast提示
   - ✅ 诗句显示在游戏历史中
   - ✅ 如果有效，显示绿色标记
   - ✅ 如果无效，显示红色标记和原因

4. **AI回合**
   - 等待2-3秒
   - AI自动提交诗句
   - 显示AI标记

## 相关错误排查

如果仍然出现问题，检查：

1. **浏览器控制台**
   - 查看Network标签
   - 确认请求body是 `{ content: "..." }`

2. **后端日志**
   - 确认收到的是 `content` 字段
   - 查看验证结果

3. **类型检查**
   - 确认前端TypeScript类型正确
   - 确认没有拼写错误

## 完整的提交流程

```
用户输入
  ↓
前端: { content: "床前明月光" }
  ↓
后端: SubmitPoemRequest { content: "床前明月光" }
  ↓
验证: content 不为空 ✅
  ↓
验证: 包含关键字"月" ✅
  ↓
创建: FlyingFlowerRound 记录
  ↓
返回: RoundVO { content: "床前明月光", isValid: true, ... }
  ↓
前端: 显示在游戏历史中
```

---

**修复时间**: 2025-12-31
**影响范围**: 飞花令游戏提交功能
**状态**: ✅ 已修复
