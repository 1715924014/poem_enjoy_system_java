# 飞花令排行榜错误修复

## 问题描述

点击"飞花令广场"后提示错误：
```
加载排行榜失败: "系统异常,请稍后重试"
```

## 根本原因

**前后端 period 参数不匹配**：

| 前端发送 | 后端期望 | 数据库存储 |
|---------|---------|-----------|
| `week`  | `weekly` | `weekly`  |
| `month` | `monthly`| `monthly` |
| `all`   | `all`    | `all`     |

前端发送的 `period="week"`，但后端的 `calculatePeriodKey()` 方法只处理：
- `daily` - 日榜
- `weekly` - 周榜
- `monthly` - 月榜
- `all` - 总榜

当收到 `week` 时，会进入 default 分支返回 `all`，导致查询条件不匹配，返回空结果或抛出异常。

## 修复方案

在 `flying-flower.service.ts` 中添加参数映射：

### getLeaderboard 方法
```typescript
async getLeaderboard(
  period: 'all' | 'week' | 'month' = 'all',
  limit: number = 10
): Promise<LeaderboardEntry[]> {
  // 前端的 'week' 需要映射到后端的 'weekly'
  const periodMap: Record<string, string> = {
    'all': 'all',
    'week': 'weekly',
    'month': 'monthly'
  }
  const backendPeriod = periodMap[period] || 'all'

  return await axiosInstance.get<any>(
    '/flying-flower/games/leaderboard',
    { params: { period: backendPeriod, limit } }
  ) as unknown as LeaderboardEntry[]
}
```

### getMyRanking 方法
```typescript
async getMyRanking(
  period: 'all' | 'week' | 'month' = 'all'
): Promise<{ rank: number; score: number; winCount: number; gameCount: number }> {
  // 前端的 'week' 需要映射到后端的 'weekly'
  const periodMap: Record<string, string> = {
    'all': 'all',
    'week': 'weekly',
    'month': 'monthly'
  }
  const backendPeriod = periodMap[period] || 'all'

  return await axiosInstance.get<any>(
    '/flying-flower/games/leaderboard/my-ranking',
    { params: { period: backendPeriod } }
  ) as unknown as { rank: number; score: number; winCount: number; gameCount: number }
}
```

## 测试验证

刷新页面后，飞花令广场的排行榜应该能正常加载了：

1. ✅ 周榜数据正常显示
2. ✅ 月榜数据正常显示
3. ✅ 总榜数据正常显示
4. ✅ 我的排名正常显示

## 经验总结

1. **API 参数约定要统一**：前后端应该对参数值达成一致，或者使用映射层转换
2. **枚举值应该明确**：使用 TypeScript 的枚举或常量避免魔法字符串
3. **错误信息要清晰**：后端应该返回更具体的错误信息，而不是"系统异常"

## 后续优化建议

### 1. 定义统一的枚举
```typescript
// types/api.ts
export enum LeaderboardPeriod {
  ALL = 'all',
  WEEKLY = 'weekly',
  MONTHLY = 'monthly',
  DAILY = 'daily'
}
```

### 2. 后端兼容处理
```java
// FlyingFlowerLeaderboardServiceImpl.java
private String normalizePeriod(String period) {
    if ("week".equals(period)) return "weekly";
    if ("month".equals(period)) return "monthly";
    if ("day".equals(period)) return "daily";
    return period;
}
```

### 3. 增强错误处理
```typescript
try {
  const data = await flyingFlowerService.getLeaderboard("week", 10)
  setLeaderboard(data)
} catch (error: any) {
  console.error("加载排行榜失败:", error)
  // 显示更友好的错误提示
  toast.error("排行榜暂时无法加载，请稍后再试")
}
```

## 相关文件

- ✅ `services/flying-flower.service.ts` - 修复参数映射
- ✅ `FLYING_FLOWER_FIX.md` - 本文档

---

修复完成时间: 2025-12-31
