# 第6天：飞花令游戏模块（上）- 游戏基础功能

## 📋 今日目标

完成飞花令游戏的基础功能，包括游戏创建、玩家匹配、回合管理、诗句验证。

## 🎯 核心任务

### 1. 实体类和Mapper（1.5小时）
- [ ] 创建实体类
  - FlyingFlowerGame.java（游戏表）
  - FlyingFlowerPlayer.java（玩家表）
  - FlyingFlowerRound.java（回合表）

- [ ] 创建Mapper接口
  - FlyingFlowerGameMapper.java
  - FlyingFlowerPlayerMapper.java
  - FlyingFlowerRoundMapper.java

- [ ] 创建DTO和VO类
  - CreateGameRequest.java（创建游戏请求）
  - GameDetailVO.java（游戏详情返回）
  - GameListVO.java（游戏列表返回）
  - SubmitPoemRequest.java（提交诗句请求）
  - RoundVO.java（回合返回）

### 2. WebSocket配置（1.5小时）
- [ ] WebSocketConfig.java - WebSocket配置
  - 注册WebSocket端点
  - 配置跨域
  - 配置拦截器

- [ ] GameWebSocketHandler.java - 游戏WebSocket处理器
  - handleOpen() - 连接建立
  - handleClose() - 连接关闭
  - handleMessage() - 接收消息
  - sendMessage() - 发送消息
  - broadcastToGame() - 广播给游戏所有玩家

- [ ] WebSocketSessionManager.java - 会话管理
  - 存储用户sessionId映射
  - 根据userId获取session
  - 根据gameId获取所有玩家session

### 3. 游戏创建（2.5小时）
- [ ] FlyingFlowerGameService.java - 飞花令游戏服务
  - createAIGame(Long userId, String keyword) - 创建AI模式游戏
  - createPVPGame(Long userId, String keyword) - 创建PVP模式游戏
  - joinGameByCode(Long userId, String roomCode) - 通过房间号加入游戏

- [ ] 实现AI模式创建
  - 生成游戏记录（mode=ai）
  - 创建人类玩家记录
  - 创建AI玩家记录（user_id=NULL）
  - 随机决定谁先手
  - 游戏状态设为playing
  - started_at设为当前时间
  - room_code为NULL

- [ ] 实现PVP模式创建
  - 生成6位房间号（使用UUID或随机数）
  - 创建房主玩家记录
  - 游戏状态设为waiting
  - room_code设置为生成的房间号

- [ ] 实现加入PVP房间
  - 根据room_code查找游戏
  - 验证游戏状态为waiting
  - 创建第二个玩家记录
  - 游戏状态改为playing
  - started_at设为当前时间
  - 通过WebSocket通知房主

- [ ] FlyingFlowerGameController.java - 游戏接口
  - POST /api/flying-flower/games - 创建游戏
  - POST /api/flying-flower/games/join-by-code - 加入游戏
  - GET /api/flying-flower/games/{id} - 获取游戏详情

### 4. 诗句验证服务（3小时）
- [ ] PoemValidationService.java - 诗句验证服务
  - validatePoem(String content, String keyword, Long gameId) - 验证诗句
  - containsKeyword(String content, String keyword) - 检查是否包含关键字
  - isPoemExists(String content) - 检查诗句是否存在于诗词库
  - isPoemUsed(String content, Long gameId) - 检查诗句是否已被使用

- [ ] 实现关键字检查
  - 从content中提取关键字
  - 大小写不敏感
  - 支持简繁体转换

- [ ] 实现诗词库查询
  - 查询poem表
  - 支持完全匹配
  - 支持模糊匹配（允许个别字差异）

- [ ] 实现重复检查
  - 查询flying_flower_round表
  - 检查本局游戏是否已使用该诗句
  - 返回错误信息："该诗句已被使用"

- [ ] 返回验证结果
  ```json
  {
    "valid": true/false,
    "message": "验证成功/失败原因",
    "poemSource": "春晓·孟浩然",
    "isAi": false
  }
  ```

### 5. 回合提交（2.5小时）
- [ ] FlyingFlowerRoundService.java - 回合服务
  - submitPoem(Long userId, Long gameId, String content) - 提交诗句
  - getCurrentRoundInfo(Long gameId) - 获取当前回合信息

- [ ] 实现提交逻辑
  - 验证游戏状态为playing
  - 验证当前轮到该玩家（current_player_id）
  - 验证诗句有效性
  - 创建回合记录
  - 更新游戏current_round+1
  - 切换current_player_id到对手
  - 通过WebSocket通知双方玩家

- [ ] 处理验证失败
  - valid=false
  - 游戏状态改为finished
  - winner_id设为对手
  - finish_reason="invalid_poem"
  - 通过WebSocket通知游戏结束

- [ ] FlyingFlowerGameController.java - 提交接口
  - POST /api/flying-flower/games/{id}/submit - 提交诗句

### 6. AI自动出招（2小时）
- [ ] AIPoemService.java - AI诗句服务
  - generateAIPoem(String keyword, Long gameId) - AI生成诗句

- [ ] 实现AI逻辑
  - 方案1：随机从诗词库查询
    - 查询包含keyword的诗词
    - 随机选择一句
    - 排除已使用的诗句
    - 模拟思考时间（2-5秒）

  - 方案2：调用AI API生成
    - 集成大语言模型
    - 构造prompt生成诗句
    - 验证生成的诗句

- [ ] 异步处理
  - 使用@Async异步方法
  - 用户提交后，AI延迟2-5秒自动出招
  - 通过WebSocket推送AI诗句

### 1. 实体类和Mapper

**时间：** 1.5小时

#### 创建实体类

- `FlyingFlowerGame.java`（游戏表）
- `FlyingFlowerPlayer.java`（玩家表）
- `FlyingFlowerRound.java`（回合表）
- `GameStateEnum.java`（游戏状态枚举）
- `FinishReasonEnum.java`（结束原因枚举）

#### 创建Mapper接口

- `FlyingFlowerGameMapper.java`
- `FlyingFlowerPlayerMapper.java`
- `FlyingFlowerRoundMapper.java`

#### 创建DTO和VO类

- `CreateGameRequest.java`（创建游戏请求）
  ```java
  String keyword;
  String mode; // "ai" 或 "pvp"
  ```

- `GameDetailVO.java`（游戏详情返回）
- `GameListVO.java`（游戏列表返回）
- `SubmitPoemRequest.java`（提交诗句请求）
  ```java
  String content;
  ```

- `RoundVO.java`（回合返回）
- `ValidationResultVO.java`（验证结果）

---

### 2. WebSocket配置与管理

**时间：** 2小时 ⬆️

#### `WebSocketConfig.java` - WebSocket配置

- 注册WebSocket端点：`/ws/flying-flower`
- 配置跨域：允许小程序域名
- 配置握手拦截器：验证token

#### `GameWebSocketHandler.java` - 游戏WebSocket处理器

**`handleOpen(Session session, String userId)` - 连接建立**

- 解析token获取userId
- 保存session映射关系
- 返回连接成功消息

**`handleClose(Session session)` - 连接关闭**

- 清理session映射
- 如果在游戏中，通知对手"对方已离线"

**`handleMessage(Session session, String message)` - 接收消息**

- 解析消息类型（`JOIN_GAME`/`SUBMIT_POEM`/`HEARTBEAT`）
- 路由到对应处理方法

**`sendMessage(String userId, Object message)` - 发送消息**

**`broadcastToGame(Long gameId, Object message)` - 广播给游戏所有玩家**

#### `WebSocketSessionManager.java` - 会话管理

- 使用`ConcurrentHashMap`存储 `userId -> Session`
- 使用`ConcurrentHashMap`存储 `gameId -> Set<userId>`
- `addSession(String userId, Session session)`
- `removeSession(String userId)`
- `getSession(String userId)`
- `getGamePlayers(Long gameId)`

#### 心跳保活机制 🆕

- 前端每30秒发送心跳：`{type: "HEARTBEAT"}`
- 后端记录最后心跳时间
- 定时任务检测超过60秒无心跳的连接
- 关闭僵尸连接

---

### 3. 房间号生成服务

**时间：** 0.5小时 🆕

#### `RoomCodeGenerator.java` - 房间号生成器

**`generateRoomCode()` - 生成6位随机房间号**

- 使用大写字母+数字组合（排除易混淆字符：`0O1I`）
- 示例：`ABC123`, `XYZ789`

**`isRoomCodeExists(String roomCode)` - 检查房间号是否已存在**

**`generateUniqueRoomCode()` - 生成唯一房间号**

- 最多重试10次
- 如果10次都冲突，抛出异常

---

### 4. 游戏状态管理服务

**时间：** 1小时 🆕

#### `GameStateManager.java` - 游戏状态管理器

**`canJoinGame(Long gameId)` - 是否可加入游戏**

- 检查状态是否为`waiting`
- 检查玩家数量是否<2

**`startGame(Long gameId)` - 开始游戏**

- 状态改为`playing`
- 设置`started_at`
- 随机决定谁先手
- 如果AI先手，触发AI出招

**`endGame(Long gameId, Long winnerId, String reason)` - 结束游戏**

- 状态改为`finished`
- 设置`winner_id`和`finish_reason`
- 设置`finished_at`
- 更新玩家胜负记录

**`getCurrentPlayer(Long gameId)` - 获取当前出招玩家**

**`switchPlayer(Long gameId)` - 切换到下一个玩家**

---

### 5. 游戏创建与加入

**时间：** 2小时

#### `FlyingFlowerGameService.java` - 飞花令游戏服务

**`createAIGame(Long userId, String keyword)`**

- 验证keyword是单个汉字
- 生成游戏记录（`mode=ai`, `status=playing`）
- 创建人类玩家记录（`turn_order=0`或`1`）
- 创建AI玩家记录（`user_id=NULL`, `turn_order=1`或`0`）
- 随机决定谁先手
- 如果AI先手，调用AI出招
- 返回游戏详情

**`createPVPGame(Long userId, String keyword)`**

- 验证keyword是单个汉字
- 生成唯一房间号
- 生成游戏记录（`mode=pvp`, `status=waiting`, `room_code`）
- 创建房主玩家记录（`turn_order=0`）
- 返回游戏详情（包含`room_code`）

**`joinGameByCode(Long userId, String roomCode)`**

- 根据`room_code`查找游戏
- 验证游戏存在且状态为`waiting`
- 验证玩家数<2
- 创建第二个玩家记录（`turn_order=1`）
- 调用`GameStateManager.startGame()`开始游戏
- 通过WebSocket通知房主："玩家已加入"
- 返回游戏详情

#### `FlyingFlowerGameController.java` - 游戏接口

- `POST /api/flying-flower/games` - 创建游戏
- `POST /api/flying-flower/games/join-by-code` - 加入游戏
- `GET /api/flying-flower/games/{id}` - 获取游戏详情

---

### 6. 诗句验证服务

**时间：** 2.5小时

#### `PoemValidationService.java` - 诗句验证服务

**`validatePoem(String content, String keyword, Long gameId)`**

- 去除空格和标点符号
- 检查是否包含关键字
- 检查诗句是否存在于诗词库
- 检查诗句是否已被使用
- 返回验证结果

**`containsKeyword(String content, String keyword)`**

- 简繁体统一转换为简体
- 不区分大小写
- 使用opencc4j库处理简繁转换 🆕

**`isPoemExists(String content)`**

- **方案1：完全匹配**

  ```sql
  SELECT * FROM poem
  WHERE REPLACE(REPLACE(content, ' ', ''), '。', '') = ?
  ```

- **方案2：模糊匹配（容错1-2个字）** 🆕
  - 使用编辑距离算法（Levenshtein Distance）
  - 如果距离≤2，认为是有效诗句
  - 返回匹配到的原诗信息

**`isPoemUsed(String content, Long gameId)`**

- 查询`flying_flower_round`表
- 标准化诗句内容后比较

**返回`ValidationResultVO`**

```java
boolean valid;
String message;
String poemSource; // "春晓·孟浩然"
String poemTitle;
String poemAuthor;
String poemDynasty;
```

---

### 7. 回合提交与并发控制

**时间：** 2.5小时

#### `FlyingFlowerRoundService.java` - 回合服务

**`submitPoem(Long userId, Long gameId, String content)`**

1. **加分布式锁** 🆕

   ```java
   String lockKey = "game:submit:" + gameId;
   if (!redisLock.tryLock(lockKey, 5)) {
       throw new BusinessException("请勿重复提交");
   }
   ```

2. 验证游戏状态为`playing`
3. 验证当前轮到该玩家

   ```sql
   SELECT current_player_id FROM flying_flower_game
   WHERE id = ? FOR UPDATE
   ```

4. 验证诗句有效性（调用`PoemValidationService`）

5. **如果验证成功**
   - 创建回合记录（`valid=true`）
   - 更新游戏`current_round+1`
   - 调用`GameStateManager.switchPlayer()`
   - 如果对手是AI，触发AI出招
   - 通过WebSocket通知双方
   - 释放锁

6. **如果验证失败**
   - 创建回合记录（`valid=false`）
   - 调用`GameStateManager.endGame()`
   - `winner_id`设为对手
   - `finish_reason="invalid_poem"`
   - 通过WebSocket通知游戏结束
   - 释放锁

**`getCurrentRoundInfo(Long gameId)`**

- 返回当前回合数
- 返回当前出招玩家
- 返回最近3轮记录

---

### 8. AI自动出招

**时间：** 2小时

#### `AIPoemService.java` - AI诗句服务

**`generateAIPoem(String keyword, Long gameId)`**

**方案1：诗词库随机查询（优先使用）**

1. 查询包含keyword的诗句

   ```sql
   SELECT * FROM poem
   WHERE content LIKE CONCAT('%', ?, '%')
   AND id NOT IN (
     SELECT poem_id FROM flying_flower_round
     WHERE game_id = ?
   )
   ORDER BY RAND()
   LIMIT 1
   ```

2. 模拟思考时间：`Random(2000, 5000)`毫秒
3. 调用`submitPoem`提交诗句

**方案2：AI生成（备选）**

- 调用大语言模型API
- Prompt示例：

  ```
  请生成一句包含"{keyword}"字的古诗词诗句。
  要求：
  1. 必须是真实存在的古诗词
  2. 完整的一句诗
  3. 只返回诗句内容
  ```

- 验证生成结果

**`triggerAITurn(Long gameId)` - 触发AI回合** 🆕

- 使用`@Async`异步执行
- 检查游戏状态
- 调用`generateAIPoem`
- 异常处理：如果AI失败，视为AI认输

---

### 9. 超时判定机制

**时间：** 1小时 🆕

#### `GameTimeoutService.java` - 超时判定服务

**`@Scheduled`定时任务**

- 每10秒扫描一次`playing`状态的游戏
- 检查`last_action_time`距今是否>60秒
- 如果超时：
  - 当前出招玩家判负
  - 调用`GameStateManager.endGame()`
  - `finish_reason="timeout"`
  - 通过WebSocket通知

**`updateActionTime(Long gameId)` - 更新最后操作时间**

- 每次提交诗句后调用
- 更新`flying_flower_game.last_action_time`

---

## ✅ 优化后的验收标准

### 基础功能

- ✅ 可以创建AI模式游戏
- ✅ 可以创建PVP模式游戏并生成唯一房间号
- ✅ 可以通过房间号加入PVP游戏
- ✅ 加入游戏时房主收到WebSocket通知

### WebSocket通信

- ✅ WebSocket连接正常，握手验证token
- ✅ 心跳保活机制正常
- ✅ 断线重连后可恢复游戏状态
- ✅ 玩家离线时对手收到通知

### 游戏逻辑

- ✅ 可以提交诗句
- ✅ 验证诗句包含关键字（支持简繁体）
- ✅ 验证诗句存在于诗词库（支持2字容错）
- ✅ 检测重复诗句
- ✅ 验证失败游戏自动结束并判负

### AI功能

- ✅ AI可以自动出招（2-5秒延迟）
- ✅ AI先手时自动出招
- ✅ AI出招失败时判AI认输

### 并发与异常

- ✅ 并发提交时不会重复扣款
- ✅ 60秒未出招自动判负
- ✅ 异常情况有友好提示

---

## 📝 补充注意事项

### 技术细节

**分布式锁：** 使用Redis的SETNX实现，设置5秒超时

**简繁转换：** 引入opencc4j依赖

```xml
<dependency>
    <groupId>com.github.houbb</groupId>
    <artifactId>opencc4j</artifactId>
    <version>1.7.2</version>
</dependency>
```

**编辑距离：** 使用Apache Commons Text的`LevenshteinDistance`

**异步执行：** 使用`@Async`，配置线程池防止线程耗尽

### 测试要点

- 房间号生成1000次，确保无重复
- 两个玩家同时提交诗句，只有一个成功
- AI出招延迟在2-5秒范围内
- 超时判定在60±5秒触发
- 简体"春"和繁体"春"都能识别

---

## ✅ 验收标准

1. 可以创建AI模式游戏
2. 可以创建PVP模式游戏并生成房间号
3. 可以通过房间号加入PVP游戏
4. WebSocket连接正常
5. 可以提交诗句
6. 验证诗句包含关键字
7. 验证诗句存在于诗词库
8. 检测重复诗句
9. 验证失败游戏自动结束
10. AI可以自动出招

---

## 📝 注意事项

- WebSocket需要保持长连接，注意心跳保活
- 房间号生成要保证唯一性
- AI出招要模拟真实用户，添加随机延迟
- 诗句验证要考虑容错性（简繁体、标点符号）
- 游戏结束要保存完整记录到排行榜

---

## 🔗 参考文档

- [poem_design.md](./poem_design.md) - 飞花令模块（2.5节）
- [poem_system_check.md](./poem_system_check.md) - 飞花令模块测试用例（第5节）