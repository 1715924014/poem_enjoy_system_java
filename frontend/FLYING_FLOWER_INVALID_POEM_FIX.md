# 飞花令游戏 - 无效诗句提交修复

## 问题描述

用户反馈：**数据库中存在的诗句可以正常提交，但如果提交数据库中没有的诗句，点击提交按钮后没有任何反应**。

## 根本原因

### 后端逻辑（正确）

在 `FlyingFlowerRoundServiceImpl.java` 中，当诗句验证失败时：

```java
// 验证失败,游戏结束
round.setInvalidReason(validationResult.getMessage());
roundMapper.insert(round);

// 结束游戏,对手获胜
endGame(gameId, userId, FinishReasonEnum.INVALID_POEM.getCode());
```

后端会：
1. ❌ 将诗句标记为无效（`isValid = false`）
2. ❌ 设置失败原因（`invalidReason`）
3. ❌ **结束游戏**（重要！）
4. 返回无效的 `RoundVO`

### 前端逻辑（错误）

**修复前**的 `flying-flower-game.tsx` 和 `flying-flower-game-v2.tsx`：

```typescript
// 检查提交结果
const lastSubmission = Array.isArray(result) ? result[result.length - 1] : result
if (lastSubmission?.isValid === false) {
  toast.warning(lastSubmission.invalidReason || '诗句不符合要求，请重新输入')
  setLoading(false)
  return  // ❌ 直接返回，没有刷新游戏状态
}

toast.success('提交成功！')

// 只有成功时才刷新状态
const roundData = await flyingFlowerService.getCurrentRound(currentGame.id)
setCurrentRound(roundData)
```

问题：
1. ❌ 只显示 warning，使用户误以为可以继续提交
2. ❌ 没有刷新游戏状态
3. ❌ 没有检查游戏是否已结束
4. ❌ 没有显示游戏结果
5. ❌ 用户继续点击提交按钮，但游戏已经结束，所以"没有反应"

## 修复方案

### ✅ 修复后的逻辑

```typescript
// 1. 立即刷新状态（无论成功或失败）
const roundData = await flyingFlowerService.getCurrentRound(currentGame.id)
setCurrentRound(roundData)

// 2. 重新获取游戏状态（检查是否已结束）
const gameInfo = await flyingFlowerService.getGameDetail(currentGame.id)
setCurrentGame(gameInfo)

// 3. 检查提交结果
const lastSubmission = Array.isArray(result) ? result[result.length - 1] : result
if (lastSubmission?.isValid === false) {
  toast.error(lastSubmission.invalidReason || '诗句不符合要求，游戏结束')

  // 4. 如果游戏已结束，显示结果
  if (gameInfo.status === 'finished') {
    handleGameEnd(gameInfo)
  }
  setUserInput("")
  return
}

toast.success('提交成功！')
setUserInput("")
```

改进点：
1. ✅ **总是刷新状态** - 无论诗句是否有效
2. ✅ **检查游戏状态** - 获取最新的游戏信息
3. ✅ **检测游戏结束** - 如果 `status === 'finished'`，显示结果
4. ✅ **使用 error 而非 warning** - 明确告知用户游戏已结束
5. ✅ **调用游戏结束处理** - 显示获胜者和自动关闭对话框

## 游戏规则说明

### 诗句有效 ✅
- 包含关键字
- 在数据库中存在
- 显示诗词出处（作者、标题、朝代）
- 继续游戏，切换到对手回合

### 诗句无效 ❌
- 不包含关键字
- 或不在数据库中
- **立即结束游戏**
- 对手获胜
- 显示失败原因
- 3秒后自动关闭对话框

## 用户体验改进

### 修复前 ❌
1. 用户输入不存在的诗句
2. 点击"提交"
3. 显示黄色 warning："诗句不符合要求，请重新输入"
4. 用户以为可以继续输入
5. 再次点击"提交"
6. **没有任何反应**（因为游戏已结束）
7. 用户困惑

### 修复后 ✅
1. 用户输入不存在的诗句
2. 点击"提交"
3. 显示红色 error："诗句不符合要求，游戏结束"
4. 诗句立即显示在历史中（标记为无效）
5. 显示游戏结束 Toast
6. 显示获胜者（AI）
7. 3秒后自动关闭对话框
8. 用户清楚知道游戏已结束

## 测试场景

### 场景1：数据库中存在的诗句 ✅
1. 创建游戏（关键字：月）
2. 输入：`床前明月光`
3. 点击"提交"
4. ✅ 显示：提交成功
5. ✅ 显示：诗句出处（唐 李白《静夜思》）
6. ✅ 显示：AI 正在思考中...
7. ✅ 游戏继续

### 场景2：数据库中不存在的诗句 ❌
1. 创建游戏（关键字：月）
2. 输入：`我写了一句假的诗`（不在数据库中）
3. 点击"提交"
4. ✅ 显示：error Toast - "诗句不符合要求，游戏结束"
5. ✅ 诗句显示在历史中（红色"无效"标记）
6. ✅ 显示失败原因
7. ✅ 显示：游戏结束 Toast
8. ✅ 显示：AI 获胜
9. ✅ 3秒后对话框自动关闭

### 场景3：提交不包含关键字的诗句 ❌
1. 创建游戏（关键字：月）
2. 输入：`白日依山尽`（不包含"月"）
3. 点击"提交"
4. ✅ 显示：error Toast - "诗句不包含关键字"（或类似提示）
5. ✅ 游戏结束
6. ✅ AI 获胜
7. ✅ 自动关闭

## 相关文件

### 前端文件（已修复）
- ✅ `components/flying-flower-game.tsx` - 主游戏组件
- ✅ `components/flying-flower-game-v2.tsx` - 备用游戏组件

### 后端文件（无需修改）
- ✅ `FlyingFlowerRoundServiceImpl.java` - 后端逻辑正确
- ✅ `PoemValidationService.java` - 诗句验证服务
- ✅ `AIPoemService.java` - AI 诗句生成

## 验证步骤

1. **刷新前端页面**
   ```bash
   # Ctrl + Shift + R (硬刷新)
   ```

2. **测试有效诗句**
   - 打开飞花令游戏
   - 选择关键字"月"
   - 输入：`床前明月光`
   - 点击"提交"
   - ✅ 应该显示成功并继续游戏

3. **测试无效诗句**
   - 输入：`随便写一句诗`（数据库中不存在）
   - 点击"提交"
   - ✅ 应该显示游戏结束
   - ✅ 显示错误提示
   - ✅ 对话框自动关闭

4. **测试不包含关键字**
   - 输入：`白日依山尽`（不包含"月"）
   - 点击"提交"
   - ✅ 应该显示游戏结束
   - ✅ 显示错误原因

## 注意事项

1. **游戏规则**：诗句无效会导致游戏立即结束，这是飞花令的规则
2. **错误级别**：使用 `toast.error` 而不是 `toast.warning`，因为游戏已经结束
3. **状态刷新**：无论提交成功或失败，都要刷新游戏状态
4. **用户反馈**：清晰告知用户游戏已结束，避免重复提交

---

**修复时间**: 2026-01-06
**版本**: v3.1 (无效诗句处理修复)
**状态**: ✅ 已完成，请刷新页面测试
