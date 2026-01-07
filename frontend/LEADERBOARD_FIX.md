# 飞花令排行榜功能对接

## 当前状态

### ✅ 已完成的部分

1. **API 服务层** - `services/flying-flower.service.ts`
   - `getLeaderboard(period, limit)` - 获取排行榜
   - `getMyRanking(period)` - 获取我的排名
   - `getMyStats()` - 获取我的统计
   - `getGlobalStats()` - 获取全局统计

2. **类型定义** - `types/api.ts`
   - `LeaderboardEntry` 接口
   - `GameStats` 接口

3. **UI 组件** - `components/forum.tsx`
   - 排行榜显示区域
   - 加载状态
   - 空状态处理

4. **后端接口** - `FlyingFlowerGameController.java`
   - `GET /flying-flower/games/leaderboard` - 获取排行榜
   - `GET /flying-flower/games/leaderboard/my-ranking` - 获取我的排名

## 测试检查清单

### 1. 前端是否调用排行榜API？

**文件**: `components/forum.tsx:86-95`

```tsx
// Load leaderboard
const loadLeaderboard = async () => {
  setLoadingLeaderboard(true)
  try {
    const data = await flyingFlowerService.getLeaderboard("week", 10)
    setLeaderboard(data)
  } catch (error: any) {
    console.error("加载排行榜失败:", error.message)
  } finally {
    setLoadingLeaderboard(false)
  }
}
```

**检查**:
- ✅ 在组件加载时调用（第125行）
- ✅ 使用正确的参数: `"week", 10`

### 2. API 映射是否正确？

**文件**: `services/flying-flower.service.ts:97-113`

```tsx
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
  )
}
```

**检查**:
- ✅ `week` → `weekly` 映射正确
- ✅ 传递了 `limit` 参数

### 3. 后端返回数据格式是否匹配？

**后端返回** (`LeaderboardVO`):
```java
public class LeaderboardVO {
    private Integer rank;
    private User user;
    private Integer score;
    private Integer winCount;
    private Integer gameCount;
}
```

**前端期望** (`LeaderboardEntry`):
```typescript
export interface LeaderboardEntry {
  rank: number
  user: {
    id: number
    username: string
    avatar?: string
  }
  score: number
  winCount: number
  gameCount: number
}
```

**检查**:
- ✅ 字段名匹配
- ✅ 类型匹配

## 可能的问题

### 问题1: 数据库中没有排行榜数据

**原因**: 游戏还没有结束，没有生成排行榜记录

**检查**:
```sql
-- 查看排行榜表是否有数据
SELECT * FROM flying_flower_leaderboard;
```

**解决**:
- 完成几场完整的飞花令游戏
- 游戏结束时会自动更新排行榜

### 问题2: API 返回空数组

**原因**:
- 数据库为空
- 或者查询条件有问题

**检查**:
```bash
# 测试API
curl http://localhost:8080/api/flying-flower/games/leaderboard?period=weekly&limit=10
```

### 问题3: 前端显示错误

**原因**: 数据结构不匹配

**检查**:
```tsx
console.log("排行榜数据:", leaderboard)
```

## 优化建议

### 1. 添加时间切换

```tsx
const [period, setPeriod] = useState<'all' | 'week' | 'month'>('week')

<div className="flex gap-2 mb-3">
  <Button
    size="sm"
    variant={period === 'all' ? 'default' : 'outline'}
    onClick={() => { setPeriod('all'); loadLeaderboard('all'); }}
  >
    总榜
  </Button>
  <Button
    size="sm"
    variant={period === 'week' ? 'default' : 'outline'}
    onClick={() => { setPeriod('week'); loadLeaderboard('week'); }}
  >
    本周
  </Button>
  <Button
    size="sm"
    variant={period === 'month' ? 'default' : 'outline'}
    onClick={() => { setPeriod('month'); loadLeaderboard('month'); }}
  >
    本月
  </Button>
</div>
```

### 2. 显示更多信息

```tsx
<div className="flex items-center justify-between p-2 rounded hover:bg-secondary/50">
  <div className="flex items-center gap-3">
    <span className="font-bold text-primary">#{entry.rank}</span>
    <Avatar className="h-8 w-8">
      <img src={entry.user.avatar || "/placeholder.svg"} alt={entry.user.username} />
    </Avatar>
    <span className="text-sm">{entry.user.username}</span>
  </div>
  <div className="text-right">
    <div className="text-sm font-medium">{entry.score} 分</div>
    <div className="text-xs text-muted-foreground">{entry.winCount}胜 / {entry.gameCount}场</div>
  </div>
</div>
```

### 3. 添加前三名特殊样式

```tsx
{entry.rank <= 3 && (
  <span className="ml-2">
    {entry.rank === 1 && '🥇'}
    {entry.rank === 2 && '🥈'}
    {entry.rank === 3 && '🥉'}
  </span>
)}
```

## 快速修复步骤

### 1. 检查后端日志

```bash
# 查看是否有排行榜相关的错误
tail -f logs/spring.log | grep -i leaderboard
```

### 2. 测试API

```bash
# 使用 curl 测试
curl http://localhost:8080/api/flying-flower/games/leaderboard?period=weekly&limit=10

# 或者在浏览器中访问
http://localhost:8080/api/flying-flower/games/leaderboard?period=weekly&limit=10
```

### 3. 查看浏览器控制台

```bash
# 打开浏览器开发者工具（F12）
# 查看 Network 标签
# 查找 /leaderboard 请求
# 查看返回的数据
```

### 4. 添加调试日志

在 `components/forum.tsx` 中添加：

```tsx
const loadLeaderboard = async () => {
  setLoadingLeaderboard(true)
  try {
    console.log("开始加载排行榜...")
    const data = await flyingFlowerService.getLeaderboard("week", 10)
    console.log("排行榜数据:", data)
    setLeaderboard(data)
  } catch (error: any) {
    console.error("加载排行榜失败:", error)
    console.error("错误详情:", error.response?.data)
  } finally {
    setLoadingLeaderboard(false)
  }
}
```

## 完整修复代码

如果需要修复，这里是完整的排行榜组件代码：

```tsx
// 在 forum.tsx 中

// 1. 状态定义（已经有了）
const [leaderboard, setLeaderboard] = useState<LeaderboardEntry[]>([])
const [loadingLeaderboard, setLoadingLeaderboard] = useState(false)
const [period, setPeriod] = useState<'all' | 'week' | 'month'>('week')

// 2. 加载函数
const loadLeaderboard = async (selectedPeriod: 'all' | 'week' | 'month' = 'week') => {
  setLoadingLeaderboard(true)
  try {
    console.log(`加载排行榜 (${selectedPeriod})...`)
    const data = await flyingFlowerService.getLeaderboard(selectedPeriod, 10)
    console.log("排行榜数据:", data)
    setLeaderboard(data)
  } catch (error: any) {
    console.error("加载排行榜失败:", error)
    // 显示错误提示
    if (error.response?.status === 404) {
      console.warn("排行榜接口返回404，可能是路由配置问题")
    }
  } finally {
    setLoadingLeaderboard(false)
  }
}

// 3. UI 组件
<Card className="p-4">
  <div className="flex items-center justify-between mb-3">
    <h3 className="font-semibold">排行榜</h3>
    <div className="flex gap-1">
      <Button
        size="sm"
        variant={period === 'week' ? 'default' : 'ghost'}
        onClick={() => { setPeriod('week'); loadLeaderboard('week'); }}
      >
        本周
      </Button>
      <Button
        size="sm"
        variant={period === 'month' ? 'default' : 'ghost'}
        onClick={() => { setPeriod('month'); loadLeaderboard('month'); }}
      >
        本月
      </Button>
      <Button
        size="sm"
        variant={period === 'all' ? 'default' : 'ghost'}
        onClick={() => { setPeriod('all'); loadLeaderboard('all'); }}
      >
        总榜
      </Button>
    </div>
  </div>

  {loadingLeaderboard ? (
    <div className="text-center py-8 text-muted-foreground">
      <p>加载中...</p>
    </div>
  ) : leaderboard.length > 0 ? (
    <div className="space-y-2">
      {leaderboard.map((entry) => (
        <div key={entry.rank} className="flex items-center justify-between p-2 rounded hover:bg-secondary/50 transition-colors">
          <div className="flex items-center gap-3">
            <div className="flex items-center justify-center w-8 h-8 rounded-full bg-primary/10">
              <span className="font-bold text-primary text-sm">
                {entry.rank}
              </span>
            </div>
            {entry.rank <= 3 && (
              <span className="text-lg">
                {entry.rank === 1 && '🥇'}
                {entry.rank === 2 && '🥈'}
                {entry.rank === 3 && '🥉'}
              </span>
            )}
            <Avatar className="h-8 w-8">
              <img src={entry.user.avatar || "/placeholder.svg"} alt={entry.user.username} />
            </Avatar>
            <span className="text-sm font-medium">{entry.user.username}</span>
          </div>
          <div className="text-right">
            <div className="text-sm font-bold text-primary">{entry.score} 分</div>
            <div className="text-xs text-muted-foreground">{entry.winCount}胜 / {entry.gameCount}场</div>
          </div>
        </div>
      ))}
    </div>
  ) : (
    <div className="text-center py-8 text-muted-foreground">
      <p>暂无排行数据</p>
      <p className="text-xs mt-1">完成几场游戏后即可上榜</p>
    </div>
  )}
</Card>
```

## 总结

### 当前状态
- ✅ API 已对接
- ✅ UI 已存在
- ✅ 类型定义正确
- ⚠️ 需要测试是否能正常显示

### 下一步
1. 刷新前端页面
2. 查看浏览器控制台
3. 检查是否有错误
4. 测试API是否返回数据
5. 如果有数据但没显示，检查数据格式

---

**检查时间**: 2026-01-06
**优先级**: 中
**状态**: 📝 待测试验证
