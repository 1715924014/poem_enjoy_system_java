# 第7天：飞花令游戏模块（下）- 排行榜与游戏管理

## 📋 今日目标

完成飞花令游戏结束、排行榜、超时处理等功能。

## 🎯 核心任务

### 1. 游戏结束处理（2小时）
- [ ] FlyingFlowerGameService - 扩展服务
  - finishGame(Long gameId, String reason, Long winnerId) - 结束游戏
  - surrender(Long userId, Long gameId) - 认输
  - timeout(Long gameId) - 超时结束

- [ ] 实现游戏结束逻辑
  - 游戏状态改为finished
  - 设置winner_id
  - 设置finish_reason（surrender/timeout/normal）
  - 设置finished_at时间
  - 更新玩家表is_winner字段
  - 更新排行榜数据
  - 通过WebSocket通知双方玩家
  - 检查成就解锁（如"飞花初胜"、"飞花宗师"）

- [ ] FlyingFlowerGameController - 扩展接口
  - POST /api/flying-flower/games/{id}/finish - 结束游戏（认输）
  - GET /api/flying-flower/games/{id}/rounds - 获取游戏历史回合

### 2. 排行榜服务（3小时）
- [ ] FlyingFlowerLeaderboardService.java - 排行榜服务
  - getLeaderboard(String period, int limit) - 获取排行榜
  - updateLeaderboard(Long userId, String period) - 更新用户排行榜数据
  - calculateRank(String period, String periodKey) - 计算排名

- [ ] 实现日榜
  - period=daily
  - period_key=YYYY-MM-DD
  - 统计当天游戏数据
  - 按wins倒序排序
  - wins相同按max_rounds倒序
  - 每天凌晨0点重置

- [ ] 实现周榜
  - period=weekly
  - period_key=YYYY-Www（如2025-W52）
  - 统计本周游戏数据
  - 每周一凌晨0点重置

- [ ] 实现月榜
  - period=monthly
  - period_key=YYYY-MM
  - 统计当月游戏数据
  - 每月1号凌晨0点重置

- [ ] 实现总榜
  - period=all
  - period_key=all
  - 统计所有历史数据
  - 不重置

- [ ] 实现排行榜更新逻辑
  - 游戏结束后调用updateLeaderboard
  - 查询或创建leaderboard记录
  - 更新wins、losses、max_rounds、total_rounds
  - 重新计算排名（使用窗口函数或应用层计算）
  - 缓存到Redis（1小时）

- [ ] FlyingFlowerLeaderboardController.java - 排行榜接口
  - GET /api/flying-flower/leaderboard?period=daily&limit=10 - 获取排行榜

### 3. 超时处理（2小时）
- [ ] TimeoutService.java - 超时服务
  - scheduleTimeoutCheck(Long gameId, Long playerId) - 设置超时检查
  - cancelTimeoutCheck(Long gameId) - 取消超时检查

- [ ] 实现超时逻辑
  - 用户提交诗句后，给对手设置30秒思考时间
  - 使用Redis过期机制或定时任务
  - 30秒内未提交，判定超时
  - 游戏结束，对手获胜
  - finish_reason=timeout
  - 通过WebSocket通知双方

- [ ] 技术实现
  - 方案1：使用Redis Key过期通知
  - 方案2：使用Spring @Scheduled定时任务
  - 方案3：使用延迟消息队列（RabbitMQ）

### 4. 游戏列表与查询（1.5小时）
- [ ] FlyingFlowerGameService - 扩展查询
  - getWaitingGames(int page, int pageSize) - 获取等待中的PVP游戏
  - getUserGames(Long userId, String status, int page, int pageSize) - 获取用户游戏列表
  - getGameHistory(Long gameId) - 获取游戏完整历史

- [ ] 实现功能
  - PVP游戏大厅（显示等待中的房间）
  - 我的游戏（进行中、已结束）
  - 游戏回放（所有回合记录）

- [ ] FlyingFlowerGameController - 扩展接口
  - GET /api/flying-flower/games/waiting - 获取等待中的游戏
  - GET /api/flying-flower/games/my - 获取我的游戏
  - GET /api/flying-flower/games/{id}/history - 获取游戏回放

### 5. 飞花令统计（1.5小时）
- [ ] FlyingFlowerStatsService.java - 统计服务
  - getUserStats(Long userId) - 获取用户飞花令统计
  - getGlobalStats() - 获取全局统计

- [ ] 实现用户统计
  - 总场次、胜场、败场
  - 胜率
  - 最高回合数
  - 当前排名
  - 历史最高排名

- [ ] 实现全局统计
  - 今日游戏场次
  - 历史总游戏场次
  - 最受欢迎关键字

- [ ] FlyingFlowerStatsController.java - 统计接口
  - GET /api/flying-flower/stats/me - 获取我的统计
  - GET /api/flying-flower/stats/global - 获取全局统计

### 6. WebSocket消息封装（1小时）
- [ ] WebSocketMessage.java - 消息封装类
  - type: 消息类型（game_start/round_submit/game_end/error）
  - data: 消息数据
  - timestamp: 时间戳

- [ ] 消息类型定义
  - GAME_START: 游戏开始
  - PLAYER_JOIN: 玩家加入
  - ROUND_SUBMIT: 提交诗句
  - ROUND_TIMEOUT: 回合超时
  - GAME_END: 游戏结束
  - ERROR: 错误消息

### 1. 游戏结束处理优化

**时间：** 1.5小时

> 注：基础`endGame`逻辑已在第6天的`GameStateManager`完成，这里补充完善

#### 扩展`GameStateManager.java` - 游戏状态管理器

**`endGame()`方法增强** 🔄

- 记录详细的结束原因（`invalid_poem`/`surrender`/`timeout`/`normal`）
- 保存游戏耗时（`finished_at - started_at`）
- 保存总回合数
- 更新玩家表的`is_winner`字段
- 异步更新排行榜数据
- 异步检查成就解锁
- 通过WebSocket推送游戏结算详情

**`getGameResult(Long gameId)` - 获取游戏结果** 🆕

```java
{
  "winner": PlayerVO,
  "loser": PlayerVO,
  "totalRounds": 15,
  "duration": 300, // 秒
  "finishReason": "invalid_poem",
  "winnerRewards": {
    "exp": 15,
    "achievementsUnlocked": ["first_win"]
  }
}
```

#### `FlyingFlowerGameService.java` - 扩展服务

**`surrender(Long userId, Long gameId)` - 主动认输** 🆕

- 验证玩家在游戏中
- 验证游戏状态为`playing`
- 调用`GameStateManager.endGame()`
- `winner_id`设为对手
- `finish_reason="surrender"`
- 返回游戏结果

#### `FlyingFlowerGameController.java` - 扩展接口

- `POST /api/flying-flower/games/{id}/surrender` - 认输

---

### 2. 排行榜核心服务

**时间：** 3.5小时 ⬆️

#### `FlyingFlowerLeaderboardService.java` - 排行榜服务

**`updatePlayerRanking(Long userId, Long gameId)` - 更新玩家排名**

- 查询游戏结果
- 判断是否计入排行榜 🆕
  - AI模式游戏不计入排行榜
  - PVP模式游戏才计入
  - 防止刷AI分
- 更新4个榜单（日/周/月/总）
- 调用`calculateAllRanks`重新计算排名

**`getOrCreateRanking(Long userId, String period, String periodKey)` - 获取或创建排名记录**

```java
// 如果不存在则创建初始记录
if (ranking == null) {
  ranking = new FlyingFlowerLeaderboard();
  ranking.setUserId(userId);
  ranking.setPeriod(period);
  ranking.setPeriodKey(periodKey);
  ranking.setWins(0);
  ranking.setLosses(0);
  ranking.setMaxRounds(0);
  ranking.setTotalRounds(0);
  leaderboardMapper.insert(ranking);
}
```

**`calculateAllRanks(String period, String periodKey)` - 计算所有玩家排名** 🆕

```sql
-- 使用MySQL窗口函数
UPDATE flying_flower_leaderboard t1
JOIN (
  SELECT
    user_id,
    ROW_NUMBER() OVER (
      ORDER BY
        wins DESC,           -- 胜场数优先
        max_rounds DESC,     -- 最高回合数次之
        total_rounds DESC,   -- 总回合数再次
        (wins * 1.0 / (wins + losses)) DESC  -- 胜率最后
    ) as new_rank
  FROM flying_flower_leaderboard
  WHERE period = ? AND period_key = ?
) t2 ON t1.user_id = t2.user_id
SET t1.rank = t2.new_rank
WHERE t1.period = ? AND t1.period_key = ?
```

**`getLeaderboard(String period, int limit)` - 获取排行榜**

- 计算`periodKey`（当前日期/周/月/all）
- 尝试从Redis缓存获取（key: `leaderboard:{period}:{periodKey}`）
- 缓存未命中，查询数据库
- JOIN user表获取用户信息
- 缓存结果到Redis（1小时）
- 返回排行榜数据

**`getUserRanking(Long userId, String period)` - 获取用户排名** 🆕

- 返回用户在指定榜单的排名和数据
- 用于"我的排名"展示

#### 定时任务：榜单重置 🆕

**`@Scheduled(cron = "0 0 0 * * ?")` - 每天0点**

- 清空昨天的daily榜单数据
- 创建今天的daily榜单

**`@Scheduled(cron = "0 0 0 ? * MON")` - 每周一0点**

- 归档上周weekly榜单
- 创建本周weekly榜单

**`@Scheduled(cron = "0 0 0 1 * ?")` - 每月1号0点**

- 归档上月monthly榜单
- 创建本月monthly榜单

#### `FlyingFlowerLeaderboardController.java` - 排行榜接口

- `GET /api/flying-flower/leaderboard?period=daily&limit=50` - 获取排行榜
- `GET /api/flying-flower/leaderboard/my?period=daily` - 获取我的排名

---

### 3. 游戏历史与回放

**时间：** 2小时

#### `FlyingFlowerGameService.java` - 扩展查询

**`getUserGames(Long userId, String status, int page, int pageSize)` - 获取用户游戏列表**

```sql
SELECT g.*, p.is_winner
FROM flying_flower_game g
JOIN flying_flower_player p ON g.id = p.game_id
WHERE p.user_id = ?
AND (g.status = ? OR ? IS NULL)
ORDER BY g.created_at DESC
LIMIT ?, ?
```

返回：游戏ID、关键字、模式、状态、是否胜利、创建时间

**`getGameHistory(Long gameId)` - 获取游戏完整回放** 🆕

- 查询游戏基本信息
- 查询玩家信息
- 查询所有回合记录（按`round_number`排序）
- 对每条回合记录，JOIN poem表获取诗词详情
- 返回完整游戏回放数据

```java
{
  "game": GameVO,
  "players": [PlayerVO],
  "rounds": [
    {
      "roundNumber": 1,
      "player": PlayerVO,
      "content": "春眠不觉晓,处处闻啼鸟",
      "isValid": true,
      "poem": {
        "title": "春晓",
        "author": "孟浩然",
        "dynasty": "唐"
      },
      "responseTime": 5.2,  // 秒
      "createdAt": "2025-12-26T10:00:00Z"
    }
  ],
  "result": {
    "winner": PlayerVO,
    "reason": "invalid_poem"
  }
}
```

#### `FlyingFlowerGameController.java` - 扩展接口

- `GET /api/flying-flower/games/my?status=finished&page=1&pageSize=20` - 我的游戏
- `GET /api/flying-flower/games/{id}/replay` - 获取游戏回放

---

### 4. PVP游戏大厅

**时间：** 2小时

#### `FlyingFlowerRoomService.java` - 房间管理服务 🆕

**`getWaitingRooms(int page, int pageSize)` - 获取等待中的房间**

```sql
SELECT g.*, u.username, u.avatar, u.level
FROM flying_flower_game g
JOIN flying_flower_player p ON g.id = p.game_id
JOIN user u ON p.user_id = u.id
WHERE g.status = 'waiting'
AND g.mode = 'pvp'
AND g.created_at > DATE_SUB(NOW(), INTERVAL 10 MINUTE)  -- 10分钟内创建的房间
ORDER BY g.created_at DESC
LIMIT ?, ?
```

**`quickMatch(Long userId, String keyword)` - 快速匹配** 🆕

- 查找keyword相同的waiting房间
- 如果找到，直接加入
- 如果没找到，自动创建新房间
- 返回游戏信息

**`closeExpiredRooms()` - 关闭过期房间** 🆕

- 定时任务：每5分钟执行一次
- 关闭创建超过10分钟仍然waiting的房间
- `status`改为`canceled`
- 通过WebSocket通知房主："房间已过期"

#### `FlyingFlowerRoomController.java` - 房间接口

- `GET /api/flying-flower/rooms?page=1&pageSize=20` - 游戏大厅
- `POST /api/flying-flower/rooms/quick-match` - 快速匹配

---

### 5. 飞花令个人统计

**时间：** 1.5小时

#### `FlyingFlowerStatsService.java` - 统计服务

**`getUserStats(Long userId)` - 获取用户统计**

```sql
SELECT
  COUNT(*) as total_games,
  SUM(CASE WHEN is_winner = 1 THEN 1 ELSE 0 END) as wins,
  SUM(CASE WHEN is_winner = 0 THEN 1 ELSE 0 END) as losses,
  MAX(CASE WHEN is_winner = 1 THEN
    (SELECT MAX(round_number) FROM flying_flower_round WHERE game_id = fp.game_id)
  END) as max_rounds
FROM flying_flower_player fp
JOIN flying_flower_game g ON fp.game_id = g.id
WHERE fp.user_id = ? AND g.status = 'finished'
```

返回：

```java
{
  "totalGames": 50,
  "wins": 30,
  "losses": 20,
  "winRate": 0.60,
  "maxRounds": 25,
  "currentRank": {
    "daily": 5,
    "weekly": 3,
    "monthly": 10,
    "all": 28
  },
  "bestRank": {  // 历史最高排名
    "daily": 1,
    "weekly": 1,
    "monthly": 2,
    "all": 15
  }
}
```

**`getGlobalStats()` - 获取全局统计** 🆕

```sql
-- 今日游戏场次
SELECT COUNT(*) FROM flying_flower_game
WHERE DATE(created_at) = CURDATE() AND status = 'finished'

-- 历史总场次
SELECT COUNT(*) FROM flying_flower_game WHERE status = 'finished'

-- 最受欢迎关键字（Top 10）
SELECT keyword, COUNT(*) as count
FROM flying_flower_game
WHERE status = 'finished'
GROUP BY keyword
ORDER BY count DESC
LIMIT 10
```

#### `FlyingFlowerStatsController.java` - 统计接口

- `GET /api/flying-flower/stats/me` - 我的统计
- `GET /api/flying-flower/stats/global` - 全局统计

---

### 6. 成就检查与奖励

**时间：** 1.5小时

#### `FlyingFlowerAchievementService.java` - 飞花令成就服务 🆕

**`checkAndUnlockAchievements(Long userId, Long gameId)` - 检查并解锁成就**

**触发时机：** 游戏结束后调用

**检查的成就：**

| 成就代码 | 成就名称 | 解锁条件 | 奖励经验 |
|---------|---------|---------|---------|
| `flying_first_win` | 飞花初胜 | 赢得第1场PVP游戏 | 10 |
| `flying_win_10` | 飞花能手 | 赢得10场PVP游戏 | 30 |
| `flying_win_50` | 飞花宗师 | 赢得50场PVP游戏 | 100 |
| `flying_round_20` | 长诗对决 | 单局对诗超过20回合 | 20 |
| `flying_round_50` | 诗词巅峰 | 单局对诗超过50回合 | 50 |
| `flying_rank_1` | 榜首荣耀 | 登顶任意榜单第一 | 100 |
| `flying_streak_5` | 五连胜 | 连续赢得5场 | 50 |

**实现逻辑：**

- 查询用户当前游戏统计
- 遍历成就配置表
- 检查是否满足解锁条件
- 如果满足且未解锁，插入`user_achievement`
- 奖励经验值
- 通过WebSocket推送成就解锁通知

---

### 7. WebSocket消息标准化

**时间：** 1小时

#### `WebSocketMessage.java` - 消息封装类 🆕

```java
@Data
public class WebSocketMessage<T> {
    private String type;        // 消息类型
    private T data;            // 消息数据
    private Long timestamp;    // 时间戳
    private String gameId;     // 游戏ID（可选）
}
```

#### 消息类型枚举 🆕

```java
public enum WsMessageType {
    // 游戏流程
    GAME_CREATED,      // 游戏创建
    PLAYER_JOINED,     // 玩家加入
    GAME_STARTED,      // 游戏开始
    ROUND_SUBMITTED,   // 提交诗句
    ROUND_VALIDATED,   // 诗句验证结果
    GAME_ENDED,        // 游戏结束

    // 异常情况
    PLAYER_OFFLINE,    // 玩家离线
    PLAYER_ONLINE,     // 玩家上线
    ROUND_TIMEOUT,     // 回合超时
    GAME_CANCELED,     // 游戏取消（房间过期）

    // 系统消息
    ERROR,             // 错误消息
    HEARTBEAT_ACK,     // 心跳响应
    ACHIEVEMENT_UNLOCKED  // 成就解锁
}
```

#### 统一WebSocket推送方法 🔄

```java
// GameWebSocketHandler.java

public void sendGameMessage(Long gameId, WsMessageType type, Object data) {
    WebSocketMessage message = new WebSocketMessage();
    message.setType(type.name());
    message.setData(data);
    message.setTimestamp(System.currentTimeMillis());
    message.setGameId(gameId);

    broadcastToGame(gameId, message);
}

public void sendUserMessage(Long userId, WsMessageType type, Object data) {
    WebSocketMessage message = new WebSocketMessage();
    message.setType(type.name());
    message.setData(data);
    message.setTimestamp(System.currentTimeMillis());

    sendMessage(userId, message);
}
```

---

### 8. 游戏状态恢复机制

**时间：** 1.5小时 🆕

#### `GameStateRecoveryService.java` - 游戏状态恢复服务

**`saveGameStateToRedis(Long gameId)` - 保存游戏状态到Redis**

```java
String key = "game:state:" + gameId;
GameStateSnapshot snapshot = new GameStateSnapshot();
snapshot.setGameId(gameId);
snapshot.setStatus(game.getStatus());
snapshot.setCurrentPlayerId(game.getCurrentPlayerId());
snapshot.setCurrentRound(game.getCurrentRound());
snapshot.setLastActionTime(game.getLastActionTime());

redisTemplate.opsForValue().set(key, snapshot, 2, TimeUnit.HOURS);
```

**`recoverGameState(Long gameId)` - 从Redis恢复游戏状态**

- 查询Redis缓存
- 如果存在且游戏状态为`playing`
- 恢复游戏上下文
- 重新建立WebSocket连接

**`@PostConstruct recoverAllPlayingGames()` - 服务启动时恢复所有进行中的游戏**

```sql
SELECT * FROM flying_flower_game
WHERE status = 'playing'
AND started_at > DATE_SUB(NOW(), INTERVAL 2 HOUR)
```

- 遍历所有playing游戏
- 检查是否超时，超时则判负
- 未超时则恢复状态

---

## ✅ 优化后的验收标准

### 游戏结束

- ✅ 可以主动认输结束游戏
- ✅ 游戏结束时正确判定胜负
- ✅ 游戏结束时推送完整结算信息
- ✅ 胜利者正确获得经验奖励

### 排行榜

- ✅ 游戏结束后排行榜自动更新（仅PVP模式）
- ✅ AI模式游戏不计入排行榜
- ✅ 可以查看日榜、周榜、月榜、总榜
- ✅ 排名计算正确（胜场→最高回合→总回合→胜率）
- ✅ 每日/周/月自动重置榜单
- ✅ 可以查看自己的排名

### 游戏历史

- ✅ 可以查看我的游戏列表（进行中/已结束）
- ✅ 可以查看游戏完整回放（包含诗词详情）
- ✅ 回放按回合顺序展示

### 游戏大厅

- ✅ 可以查看PVP游戏大厅（等待中的房间）
- ✅ 可以使用快速匹配功能
- ✅ 超过10分钟的waiting房间自动关闭

### 统计与成就

- ✅ 可以查看个人飞花令统计（总场次、胜率、最高回合等）
- ✅ 可以查看全局统计（今日场次、历史场次、热门关键字）
- ✅ 游戏结束时自动检查成就解锁
- ✅ 成就解锁时推送WebSocket通知

### WebSocket与异常恢复

- ✅ WebSocket消息格式统一规范
- ✅ 服务重启后可恢复进行中的游戏
- ✅ 游戏状态实时同步到Redis

---

## 📝 补充注意事项

### 性能优化

**排行榜缓存策略：**

- Redis缓存1小时
- 游戏结束时异步更新，不阻塞主流程
- 使用Lua脚本保证原子性更新

**数据库索引：**

```sql
-- 排行榜查询优化
CREATE INDEX idx_leaderboard_rank
ON flying_flower_leaderboard(period, period_key, rank);

-- 游戏列表查询优化
CREATE INDEX idx_game_user_status
ON flying_flower_player(user_id, game_id);

-- 房间大厅查询优化
CREATE INDEX idx_game_status_time
ON flying_flower_game(status, created_at);
```

**回放分页：**

- 如果回合数超过100，考虑分页加载
- 避免一次返回过多数据

### 防刷机制

- AI模式不计入排行榜：防止刷分
- 快速匹配冷却：同一用户5秒内只能匹配一次
- 房间创建限制：同一用户同时只能有1个waiting房间

### 异常处理

**服务重启恢复：**

- 进行中的游戏从Redis恢复状态
- 超过2小时的游戏直接结束
- 通知双方玩家

**数据一致性：**

- 使用事务保证游戏结束+排行榜更新的原子性
- 排行榜更新失败时重试3次

### 测试要点

- 创建1000场游戏，验证排行榜排名正确
- 模拟服务重启，验证游戏状态恢复
- 并发100场游戏结束，验证排行榜无并发问题
- 验证AI模式不出现在排行榜
- 验证快速匹配能正确匹配到相同关键字的房间

---

## ✅ 验收标准

1. 可以主动认输结束游戏
2. 超时30秒自动判负
3. 游戏结束后排行榜数据自动更新
4. 可以查看日榜、周榜、月榜、总榜
5. 排名正确计算
6. 可以查看游戏回放
7. 可以查看PVP游戏大厅
8. 可以查看个人飞花令统计
9. WebSocket消息推送正常

---

## 📝 注意事项

- 排行榜更新需要加锁，避免并发问题
- 超时处理需要准确可靠
- 游戏回放要返回完整的诗句信息
- WebSocket断线需要重连机制
- 排行榜数据建议缓存到Redis
- 定时任务处理榜单重置（每天/每周/每月）

---

## 🔗 参考文档

- [poem_design.md](./poem_design.md) - 飞花令模块（2.5节）
- [poem_system_check.md](./poem_system_check.md) - 飞花令模块测试用例（第5节）