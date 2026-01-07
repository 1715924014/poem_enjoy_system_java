# 飞花令排行榜功能优化完成

## 修改内容

### ✅ 前端优化

#### 1. 添加时间段切换

**文件**: `components/forum.tsx`

**新增状态**:
```tsx
const [period, setPeriod] = useState<'all' | 'week' | 'month'>('week')
```

**优化加载函数**:
```tsx
const loadLeaderboard = async (selectedPeriod: 'all' | 'week' | 'month' = 'week') => {
  setLoadingLeaderboard(true)
  try {
    console.log(`加载排行榜 (${selectedPeriod})...`)
    const data = await flyingFlowerService.getLeaderboard(selectedPeriod, 10)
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

**特点**:
- ✅ 支持动态切换时间段
- ✅ 添加了详细的日志
- ✅ 错误处理更完善

#### 2. 优化UI显示

**时间切换按钮**:
```tsx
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
```

**特点**:
- 🔄 三个时间段：本周、本月、总榜
- 🎨 当前选中的按钮高亮
- 💫 点击切换时重新加载数据

**排名显示优化**:
```tsx
<div className={`
  flex items-center justify-center w-8 h-8 rounded-full font-bold text-sm
  ${entry.rank === 1 ? 'bg-yellow-100 text-yellow-700' : ''}
  ${entry.rank === 2 ? 'bg-gray-100 text-gray-700' : ''}
  ${entry.rank === 3 ? 'bg-orange-100 text-orange-700' : ''}
  ${entry.rank > 3 ? 'bg-primary/10 text-primary' : ''}
`}>
  {entry.rank}
</div>

{entry.rank <= 3 && (
  <span className="text-lg">
    {entry.rank === 1 && '🥇'}
    {entry.rank === 2 && '🥈'}
    {entry.rank === 3 && '🥉'}
  </span>
)}
```

**特点**:
- 🥇 第1名：金色背景 + 金牌
- 🥈 第2名：银色背景 + 银牌
- 🥉 第3名：铜色背景 + 铜牌
- 📊 其他排名：主题色背景

**详细信息显示**:
```tsx
<div className="text-right">
  <div className="text-sm font-bold text-primary">{entry.score} 分</div>
  <div className="text-xs text-muted-foreground">{entry.winCount}胜 / {entry.gameCount}场</div>
</div>
```

**显示内容**:
- 🏆 积分（大字，加粗）
- 📊 胜场数 / 总场数（小字，灰色）

**空状态优化**:
```tsx
<div className="text-center py-8 text-muted-foreground">
  <p>暂无排行数据</p>
  <p className="text-xs mt-1">完成几场游戏后即可上榜</p>
</div>
```

**特点**:
- 💬 友好的提示信息
- 📝 说明如何上榜
- 🎯 引导用户玩游戏

## 新界面效果

```
┌─────────────────────────────────────┐
│ 排行榜                        [本周][本月][总榜] │
├─────────────────────────────────────┤
│ 🥇 1 张三                         120 分        │
│    🥇                                5胜 / 5场    │
│                                     │
│ 🥈 2 李四                          98 分         │
│    🥈                                4胜 / 5场    │
│                                     │
│ 🥉 3 王五                          85 分         │
│    🥉                                3胜 / 4场    │
│                                     │
│ 4  赵六                           70 分         │
│    ●                                2胜 / 3场    │
└─────────────────────────────────────┘
```

## API接口说明

### 接口1: 获取排行榜

**端点**: `GET /api/flying-flower/games/leaderboard`

**参数**:
- `period`: `all` | `weekly` | `monthly`
- `limit`: 数量（默认10）

**示例**:
```bash
# 本周排行
GET /api/flying-flower/games/leaderboard?period=weekly&limit=10

# 本月排行
GET /api/flying-flower/games/leaderboard?period=monthly&limit=10

# 总排行
GET /api/flying-flower/games/leaderboard?period=all&limit=10
```

**返回**:
```json
[
  {
    "rank": 1,
    "user": {
      "id": 1,
      "username": "张三",
      "avatar": "http://..."
    },
    "score": 120,
    "winCount": 5,
    "gameCount": 5
  }
]
```

### 接口2: 获取我的排名

**端点**: `GET /api/flying-flower/games/leaderboard/my-ranking`

**参数**:
- `period`: `all` | `weekly` | `monthly`

**示例**:
```bash
GET /api/flying-flower/games/leaderboard/my-ranking?period=weekly
```

**返回**:
```json
{
  "rank": 3,
  "score": 85,
  "winCount": 3,
  "gameCount": 4
}
```

## 数据流程

### 1. 页面加载
```
用户访问论坛页面
  ↓
自动调用 loadLeaderboard('week')
  ↓
请求后端 API
  ↓
显示本周排行榜
```

### 2. 切换时间段
```
用户点击"本月"按钮
  ↓
setPeriod('month')
  ↓
调用 loadLeaderboard('month')
  ↓
重新请求后端 API
  ↓
更新显示本月排行榜
```

### 3. 排行榜更新时机

**自动更新**:
- 游戏结束时
- 后端自动更新排行榜记录
- 前端需要刷新页面才能看到

**手动刷新**:
- 切换时间段
- 重新进入页面

## 排行榜规则

### 积分计算

根据后端实现，积分可能基于：
- 🏆 胜场数
- ⏱️ 用时
- 🎯 诗句质量
- 🎮 对手强度

### 排名规则

1. 按积分降序排列
2. 积分相同按胜场数排列
3. 胜场数相同按游戏时间排列

## 测试验证

### 测试步骤

1. **打开论坛页面**
   ```
   http://localhost:3000/forum
   ```

2. **切换到"游戏"标签**
   - 点击"游戏"按钮

3. **查看排行榜**
   - 应该显示本周排行榜
   - 或者显示"暂无排行数据"

4. **测试时间切换**
   - 点击"本月"按钮
   - 点击"总榜"按钮
   - 观察数据是否变化

5. **查看控制台**
   ```javascript
   F12 → Console
   // 应该看到:
   "加载排行榜 (week)..."
   "排行榜数据: [...]"
   ```

### 预期结果

#### 情况1: 有排行榜数据

```
✅ 显示排行榜列表
✅ 显示排名、用户名、积分
✅ 显示胜场/总场次
✅ 前三名特殊样式（奖牌 + 彩色背景）
✅ 可以切换时间段
```

#### 情况2: 没有排行榜数据

```
✅ 显示"暂无排行数据"
✅ 显示提示："完成几场游戏后即可上榜"
✅ 不显示排行榜列表
```

#### 情况3: API错误

```
❌ 控制台显示错误
❌ 显示"暂无排行数据"
❌ 需要检查后端服务
```

## 故障排查

### 问题1: 排行榜一直显示"加载中..."

**检查**:
1. 打开浏览器控制台（F12）
2. 查看 Network 标签
3. 查找 `/leaderboard` 请求
4. 查看请求状态

**可能原因**:
- 后端服务未启动
- 接口路径错误
- 数据库连接问题

### 问题2: 显示"暂无排行数据"

**检查**:
1. 控制台是否有错误
2. 返回的数据是否为空数组 `[]`
3. 数据库中是否有排行榜记录

**可能原因**:
- 数据库为空
- 还没有人完成游戏
- 查询条件太严格

### 问题3: 切换时间段没有反应

**检查**:
1. 控制台是否有新的日志
2. Network 是否有新的请求
3. 请求参数是否正确

**可能原因**:
- 按钮点击事件未绑定
- 状态更新失败
- API 调用失败

## 数据库表结构

### flying_flower_leaderboard

```sql
CREATE TABLE flying_flower_leaderboard (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    period VARCHAR(20) NOT NULL,  -- 'weekly', 'monthly', 'all'
    score INT DEFAULT 0,
    win_count INT DEFAULT 0,
    game_count INT DEFAULT 0,
    created_at DATETIME,
    updated_at DATETIME,
    UNIQUE KEY uk_user_period (user_id, period)
);
```

### 数据说明

- **user_id**: 用户ID
- **period**: 时间段（weekly/monthly/all）
- **score**: 积分
- **win_count**: 胜场数
- **game_count**: 总场次数
- **created_at**: 记录创建时间
- **updated_at**: 记录更新时间

## 下一步优化

### 可选功能

1. **显示我的排名**
   ```tsx
   const [myRanking, setMyRanking] = useState(null)

   // 加载我的排名
   const loadMyRanking = async () => {
     try {
       const data = await flyingFlowerService.getMyRanking(period)
       setMyRanking(data)
     } catch (error) {
       console.error("加载我的排名失败:", error)
     }
   }
   ```

2. **实时更新**
   - 使用 WebSocket
   - 游戏结束时自动刷新排行榜
   - 无需手动刷新页面

3. **排行榜分页**
   - 支持查看更多排名
   - 每页10条
   - 底部加载更多

4. **排名变化提示**
   - 显示排名上升/下降
   - 用箭头图标表示
   - 高亮显示变化

## 相关文件

### 前端
- ✅ `components/forum.tsx` - 排行榜UI
- ✅ `services/flying-flower.service.ts` - API调用
- ✅ `types/api.ts` - 类型定义

### 后端
- ✅ `FlyingFlowerGameController.java` - 控制器
- ✅ `FlyingFlowerLeaderboardService.java` - 服务层
- ✅ `FlyingFlowerLeaderboardServiceImpl.java` - 实现

## 总结

### 修改内容
- ✅ 添加时间段切换（本周/本月/总榜）
- ✅ 优化排名显示（前三名特殊样式）
- ✅ 显示更多详细信息（积分、胜场/总场次）
- ✅ 添加加载日志和错误处理
- ✅ 优化空状态提示

### 效果
- 🎨 界面更美观
- 📊 信息更丰富
- 🔄 交互更友好
- 💡 提示更清晰

---

**完成时间**: 2026-01-06
**版本**: v8.0 (排行榜优化)
**状态**: ✅ 已完成，请刷新页面测试
