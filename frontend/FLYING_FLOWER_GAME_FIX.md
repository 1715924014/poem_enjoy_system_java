# 飞花令游戏功能问题分析与修复方案

## 问题总结

飞花令游戏无法正常运行，主要有以下几个问题：

### 1. 数据类型不匹配 ⚠️

**前端期望的 GameRound 类型**:
```typescript
export interface GameRound {
  roundNumber: number
  currentPlayerId: number
  submissions: Array<{
    player: { id: number, username: string }
    poem: string
    submittedAt: string
  }>
}
```

**后端返回的 RoundVO 类型**:
```java
public class RoundVO {
    private Long id;
    private Integer roundNumber;
    private Long playerId;
    private String playerName;
    private String playerAvatar;
    private Boolean isAi;
    private String content;        // 诗句内容
    private Boolean isValid;
    private String poemTitle;
    private String poemAuthor;
    private String poemDynasty;
    private String invalidReason;
    private Integer duration;
    private LocalDateTime createdAt;
}
```

**问题**: 后端返回的是单个回合对象，而不是包含所有提交记录的回合信息。

### 2. API 接口不匹配 ⚠️

**前端调用**:
```typescript
const roundData = await flyingFlowerService.getCurrentRound(game.id)
// 期望返回 GameRound { roundNumber, submissions: [...] }
```

**后端实现**:
```java
@GetMapping("/{id}/current-round")
public Result<Object> getCurrentRoundInfo(@PathVariable Long id) {
    Object roundInfo = roundService.getCurrentRoundInfo(id);
    return Result.success(roundInfo);
}
```

**问题**: 后端返回的是 `Object`，类型不明确。

### 3. 游戏流程不完整 ⚠️

前端代码缺少以下功能：
- 游戏状态更新（轮询或 WebSocket）
- 游戏结束检测
- 游戏结果显示
- AI 回合等待处理

## 修复方案

### 步骤 1: 更新前端类型定义

```typescript
// types/api.ts

// 更新游戏回合类型
export interface GameRound {
  id: number
  roundNumber: number
  currentPlayerId: number
  currentPlayerName: string
  isAi: boolean
  status: 'waiting' | 'playing' | 'finished'
  submissions: RoundSubmission[]
  startedAt?: string
  finishedAt?: string
}

export interface RoundSubmission {
  id: number
  playerId: number
  playerName: string
  playerAvatar?: string
  isAi: boolean
  content: string
  isValid: boolean
  poemTitle?: string
  poemAuthor?: string
  poemDynasty?: string
  invalidReason?: string
  submittedAt: string
}
```

### 步骤 2: 修改游戏组件逻辑

更新 `components/flying-flower-game.tsx`:

```typescript
// 1. 添加轮询或 WebSocket 来更新游戏状态
useEffect(() => {
  if (!gameStarted || !currentGame) return

  const pollInterval = setInterval(async () => {
    try {
      const roundData = await flyingFlowerService.getCurrentRound(currentGame.id)
      setCurrentRound(roundData)

      // 检查游戏是否结束
      if (currentGame?.status === 'finished') {
        clearInterval(pollInterval)
        showGameResult()
      }
    } catch (error) {
      console.error('轮询游戏状态失败:', error)
    }
  }, 2000) // 每2秒轮询一次

  return () => clearInterval(pollInterval)
}, [gameStarted, currentGame])

// 2. 添加游戏结果展示
const showGameResult = () => {
  // 显示游戏结果对话框
}
```

### 步骤 3: 修复后端 API 返回

**选项 A**: 修改后端返回符合前端期望的格式

**选项 B**: 修改前端适配后端返回的格式（推荐，因为后端逻辑可能已经复杂）

修改 `getCurrentRound` 返回类型适配：

```typescript
// services/flying-flower.service.ts

async getCurrentRound(gameId: number): Promise<GameRound> {
  const response = await axiosInstance.get<any>(
    `/flying-flower/games/${gameId}/current-round`
  )

  // 适配后端返回的数据结构
  const roundData = response as any

  // 如果后端返回的是 RoundVO 数组（所有提交记录）
  if (Array.isArray(roundData)) {
    return {
      id: roundData[0]?.id || 0,
      roundNumber: roundData[0]?.roundNumber || 1,
      currentPlayerId: roundData[roundData.length - 1]?.playerId || 0,
      currentPlayerName: roundData[roundData.length - 1]?.playerName || '',
      isAi: roundData[roundData.length - 1]?.isAi || false,
      status: 'playing',
      submissions: roundData.map((r: any) => ({
        id: r.id,
        playerId: r.playerId,
        playerName: r.playerName,
        playerAvatar: r.playerAvatar,
        isAi: r.isAi,
        content: r.content,
        isValid: r.isValid,
        poemTitle: r.poemTitle,
        poemAuthor: r.poemAuthor,
        poemDynasty: r.poemDynasty,
        invalidReason: r.invalidReason,
        submittedAt: r.createdAt
      }))
    }
  }

  // 如果后端返回的是单个对象，需要进一步处理
  // TODO: 根据实际返回结构调整
  return roundData
}
```

### 步骤 4: 添加错误处理和用户提示

```typescript
// components/flying-flower-game.tsx

import { toast } from "@/components/ui/toast"

const startAIGame = async () => {
  setLoading(true)
  try {
    const game = await flyingFlowerService.createGame({
      mode: "ai",
      keyword,
    })
    setCurrentGame(game)
    setGameStarted(true)

    // Load first round
    const roundData = await flyingFlowerService.getCurrentRound(game.id)
    setCurrentRound(roundData)

    toast.success('游戏创建成功！')
  } catch (error: any) {
    console.error("创建游戏失败:", error)
    toast.error("创建游戏失败: " + error.message)
  } finally {
    setLoading(false)
  }
}

const submitPoem = async () => {
  if (!currentGame || !userInput.trim()) {
    toast.warning('请输入诗句')
    return
  }

  setLoading(true)
  try {
    const result = await flyingFlowerService.submitPoem(currentGame.id, {
      poem: userInput.trim(),
    })

    // 检查提交是否成功
    if (result.isValid === false) {
      toast.warning(result.invalidReason || '诗句不符合要求')
    } else {
      toast.success('提交成功！')
    }

    // Reload current round
    const roundData = await flyingFlowerService.getCurrentRound(currentGame.id)
    setCurrentRound(roundData)

    setUserInput("")
  } catch (error: any) {
    console.error("提交诗句失败:", error)
    toast.error("提交失败: " + error.message)
  } finally {
    setLoading(false)
  }
}
```

## 优先级修复

### 🔴 高优先级（必须修复）

1. **修复类型定义不匹配**
   - 更新 `GameRound` 接口以匹配后端返回
   - 或者添加数据适配层

2. **修复游戏状态轮询**
   - 添加定时轮询获取游戏状态
   - 处理 AI 回合

3. **添加错误提示**
   - 使用 Toast 替代 alert
   - 显示提交验证结果

### 🟡 中优先级（建议修复）

4. **添加游戏结束处理**
   - 显示游戏结果
   - 显示赢家信息
   - 更新排行榜

5. **优化用户体验**
   - 添加加载动画
   - 添加提交等待状态
   - 添加 AI 思考动画

### 🟢 低优先级（可选）

6. **使用 WebSocket 替代轮询**
   - 实时游戏状态更新
   - 更好的性能

7. **添加 PVP 功能**
   - 房间匹配
   - 多人对战

## 快速修复代码

为了快速让游戏运行起来，可以先做最小化修复：

```typescript
// components/flying-flower-game.tsx

// 1. 添加简单的轮询
useEffect(() => {
  if (!gameStarted || !currentGame) return

  const timer = setInterval(async () => {
    try {
      const roundData = await flyingFlowerService.getCurrentRound(currentGame.id)
      setCurrentRound(roundData)
    } catch (error) {
      console.error('获取回合信息失败:', error)
    }
  }, 3000)

  return () => clearInterval(timer)
}, [gameStarted, currentGame])

// 2. 简化数据显示
{currentRound?.submissions && currentRound.submissions.length > 0 ? (
  currentRound.submissions.map((submission, index) => (
    <div key={index} className="p-3 rounded bg-secondary/30">
      <p className="text-xs text-muted-foreground mb-1">
        {submission.player.username}
        {submission.isAi && <Badge variant="outline" className="ml-2">AI</Badge>}
      </p>
      <p className="text-sm">{submission.poem}</p>
      {submission.isValid === false && (
        <p className="text-xs text-destructive mt-1">
          {submission.invalidReason || '诗句不符合要求'}
        </p>
      )}
    </div>
  ))
) : (
  <p className="text-center text-muted-foreground text-sm py-4">
    游戏开始！请输入包含"{currentGame?.keyword || keyword}"字的诗句
  </p>
)}
```

## 需要确认的后端实现

在修复前端之前，需要确认后端以下几点：

1. ✅ `GET /flying-flower/games/{id}/current-round` 返回什么数据结构？
2. ✅ `POST /flying-flower/games/{id}/submit` 是否会自动处理 AI 回合？
3. ✅ 游戏何时结束？什么条件触发游戏结束？
4. ✅ 是否有 WebSocket 支持实时推送？

## 下一步

1. 先确认后端 API 的实际返回数据
2. 根据实际返回更新前端类型定义
3. 添加数据适配层
4. 添加轮询或 WebSocket
5. 测试完整游戏流程

---

**创建时间**: 2025-12-31
**优先级**: 🔴 高
**状态**: 待修复
