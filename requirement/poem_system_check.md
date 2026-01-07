# 雅韵诗社系统功能测试用例

## 1. 认证模块测试

### 1.1 手机号登录流程
#### 测试用例 TC_AUTH_001：发送验证码成功
**前置条件**：无
**测试步骤**：
1. POST /api/auth/sms/send
2. 请求体：`{"phone": "13800138000"}`

**预期结果**：
- HTTP状态码：200
- 返回数据包含 `expiresIn: 300`
- 数据库sms_code表新增记录，status=0
- 实际收到短信验证码

**验证SQL**：
```sql
SELECT * FROM sms_code 
WHERE phone = '13800138000' 
AND type = 'login' 
AND status = 0
ORDER BY created_at DESC LIMIT 1;
```

---

#### 测试用例 TC_AUTH_002：60秒内重复发送验证码
**前置条件**：已发送一次验证码（未满60秒）
**测试步骤**：
1. POST /api/auth/sms/send
2. 请求体：`{"phone": "13800138000"}`

**预期结果**：
- HTTP状态码：400
- 返回错误信息："请60秒后再试"

---

#### 测试用例 TC_AUTH_003：验证码登录成功（新用户）
**前置条件**：
1. 已发送验证码
2. 手机号未注册

**测试步骤**：
1. POST /api/auth/phone/login
2. 请求体：`{"phone": "13800138000", "code": "123456"}`

**预期结果**：
- HTTP状态码：200
- 返回JWT token和用户信息
- user表新增记录
- user_stats表新增记录
- login_streak表新增记录
- sms_code表对应记录status=1

**验证SQL**：
```sql
-- 检查用户创建
SELECT * FROM user WHERE phone = '13800138000';

-- 检查统计初始化
SELECT * FROM user_stats WHERE user_id = (
  SELECT id FROM user WHERE phone = '13800138000'
);

-- 检查验证码已使用
SELECT status FROM sms_code 
WHERE phone = '13800138000' AND code = '123456';
```

---

#### 测试用例 TC_AUTH_004：验证码错误
**前置条件**：已发送验证码
**测试步骤**：
1. POST /api/auth/phone/login
2. 请求体：`{"phone": "13800138000", "code": "000000"}`

**预期结果**：
- HTTP状态码：400
- 返回错误信息："验证码错误"

---

#### 测试用例 TC_AUTH_005：验证码过期
**前置条件**：验证码发送超过5分钟
**测试步骤**：
1. POST /api/auth/phone/login
2. 使用过期的验证码

**预期结果**：
- HTTP状态码：400
- 返回错误信息："验证码已过期"

---

## 2. 诗词库模块测试

### 2.1 诗词列表与筛选
#### 测试用例 TC_POEM_001：获取诗词列表（无筛选）
**前置条件**：数据库至少有20条诗词数据
**测试步骤**：
1. GET /api/poems?page=1&pageSize=20

**预期结果**：
- HTTP状态码：200
- 返回20条诗词数据
- 包含total、page、pageSize字段
- 按created_at倒序排列

**验证逻辑**：
```javascript
assert(response.data.poems.length === 20);
assert(response.data.total >= 20);
assert(response.data.poems[0].createdAt >= response.data.poems[1].createdAt);
```

---

#### 测试用例 TC_POEM_002：按朝代筛选
**前置条件**：数据库有唐朝诗词
**测试步骤**：
1. GET /api/poems?dynasty=唐&pageSize=10

**预期结果**：
- 所有返回的诗词dynasty字段均为"唐"

**验证SQL**：
```sql
SELECT COUNT(*) FROM poem 
WHERE dynasty = '唐' AND id IN (/* 返回的ID列表 */);
-- 应该等于返回的数量
```

---

#### 测试用例 TC_POEM_003：多条件组合筛选
**前置条件**：数据库有符合条件的数据
**测试步骤**：
1. GET /api/poems?dynasty=唐&category=五言绝句&theme=写景

**预期结果**：
- 所有返回诗词同时满足：
  - dynasty = "唐"
  - category = "五言绝句"
  - theme = "写景"

---

### 2.2 诗词详情与互动
#### 测试用例 TC_POEM_004：查看诗词详情
**前置条件**：
1. 已登录用户
2. 诗词ID=1存在

**测试步骤**：
1. GET /api/poems/1
2. 请求头携带Token

**预期结果**：
- HTTP状态码：200
- 返回完整诗词信息（包含translation、annotations）
- isCollected字段正确反映收藏状态
- view_count +1

**验证SQL**：
```sql
-- 查看浏览数是否增加
SELECT view_count FROM poem WHERE id = 1;

-- 检查浏览日志
SELECT * FROM operation_log 
WHERE target_type = 'poem' AND target_id = 1
ORDER BY created_at DESC LIMIT 1;
```

---

#### 测试用例 TC_POEM_005：收藏诗词
**前置条件**：
1. 已登录用户
2. 诗词ID=1存在且未收藏

**测试步骤**：
1. POST /api/poems/1/collect
2. 请求头携带Token

**预期结果**：
- HTTP状态码：200
- isCollected: true
- collect_count增加1
- collection表新增记录

**验证SQL**：
```sql
-- 检查收藏记录
SELECT * FROM collection 
WHERE user_id = ? AND target_type = 'poem' AND target_id = 1;

-- 检查收藏数
SELECT collect_count FROM poem WHERE id = 1;
```

---

#### 测试用例 TC_POEM_006：重复收藏同一诗词
**前置条件**：已收藏诗词ID=1
**测试步骤**：
1. POST /api/poems/1/collect

**预期结果**：
- HTTP状态码：400
- 返回错误信息："已收藏该诗词"

---

#### 测试用例 TC_POEM_007：取消收藏
**前置条件**：已收藏诗词ID=1
**测试步骤**：
1. DELETE /api/poems/1/collect

**预期结果**：
- HTTP状态码：200
- isCollected: false
- collect_count减少1
- collection表对应记录删除

---

### 2.3 每日一诗
#### 测试用例 TC_POEM_008：获取每日一诗（有缓存）
**前置条件**：
1. daily_poem表有今天的记录
2. Redis缓存未过期

**测试步骤**：
1. GET /api/poems/daily

**预期结果**：
- HTTP状态码：200
- 返回今日推荐诗词
- 包含推荐理由（reason字段）
- 响应时间 < 100ms（命中缓存）

---

#### 测试用例 TC_POEM_009：获取每日一诗（无缓存）
**前置条件**：
1. daily_poem表无今天的记录
2. Redis缓存已清空

**测试步骤**：
1. GET /api/poems/daily

**预期结果**：
- HTTP状态码：200
- 返回随机诗词
- daily_poem表新增今日记录
- Redis缓存已设置（24小时）

**验证SQL**：
```sql
SELECT * FROM daily_poem WHERE display_date = CURDATE();
```

---

## 3. 论坛模块测试

### 3.1 帖子发布
#### 测试用例 TC_POST_001：发布普通帖子
**前置条件**：已登录用户
**测试步骤**：
1. POST /api/posts
2. 请求体：
```json
{
  "title": "如何理解春江潮水连海平",
  "content": "今天读到张若虚的《春江花月夜》，对这句特别有感触...",
  "type": "discussion",
  "tags": ["讨论", "张若虚"]
}
```

**预期结果**：
- HTTP状态码：200
- post表新增记录
- user_stats.posts_count +1
- user.exp +5
- 返回完整帖子对象（含ID）

**验证SQL**：
```sql
-- 检查帖子
SELECT * FROM post WHERE id = ?;

-- 检查统计
SELECT posts_count FROM user_stats WHERE user_id = ?;

-- 检查经验值
SELECT exp FROM user WHERE id = ?;
```

---

#### 测试用例 TC_POST_002：发布帖子（包含图片）
**前置条件**：
1. 已登录用户
2. 已上传图片到OSS

**测试步骤**：
1. 上传图片到OSS获取URL
2. POST /api/posts
3. images字段包含图片URL

**预期结果**：
- 帖子创建成功
- images字段保存图片URL数组

---

#### 测试用例 TC_POST_003：发布帖子（标题为空）
**前置条件**：已登录用户
**测试步骤**：
1. POST /api/posts
2. title字段为空字符串

**预期结果**：
- HTTP状态码：400
- 返回错误信息："标题不能为空"

---

#### 测试用例 TC_POST_004：发布帖子（内容超长）
**前置条件**：已登录用户
**测试步骤**：
1. POST /api/posts
2. content字段超过10000字符

**预期结果**：
- HTTP状态码：400
- 返回错误信息："内容长度超出限制"

---

#### 测试用例 TC_POST_005：发布帖子（标签过多）
**前置条件**：已登录用户
**测试步骤**：
1. POST /api/posts
2. tags数组包含6个标签

**预期结果**：
- HTTP状态码：400
- 返回错误信息："标签最多5个"

---

### 3.2 帖子互动
#### 测试用例 TC_POST_006：点赞帖子
**前置条件**：
1. 已登录用户
2. 帖子ID=1存在且未点赞

**测试步骤**：
1. POST /api/posts/1/like

**预期结果**：
- HTTP状态码：200
- liked: true
- like_count增加1
- like_record表新增记录
- 作者收到点赞通知（异步）

**验证SQL**：
```sql
-- 检查点赞记录
SELECT * FROM like_record 
WHERE user_id = ? AND target_type = 'post' AND target_id = 1;

-- 检查点赞数
SELECT like_count FROM post WHERE id = 1;

-- 检查通知
SELECT * FROM notification 
WHERE user_id = (SELECT user_id FROM post WHERE id = 1)
AND type = 'like'
ORDER BY created_at DESC LIMIT 1;
```

---

#### 测试用例 TC_POST_007：重复点赞
**前置条件**：已点赞帖子ID=1
**测试步骤**：
1. POST /api/posts/1/like

**预期结果**：
- HTTP状态码：400
- 返回错误信息："已点赞该帖子"

---

#### 测试用例 TC_POST_008：取消点赞
**前置条件**：已点赞帖子ID=1
**测试步骤**：
1. DELETE /api/posts/1/like

**预期结果**：
- HTTP状态码：200
- liked: false
- like_count减少1
- like_record表记录删除

---

### 3.3 评论功能
#### 测试用例 TC_COMMENT_001：发表一级评论
**前置条件**：
1. 已登录用户
2. 帖子ID=1存在

**测试步骤**：
1. POST /api/posts/1/comments
2. 请求体：
```json
{
  "content": "写得真好！",
  "replyTo": null
}
```

**预期结果**：
- HTTP状态码：200
- comment表新增记录（parent_id=NULL）
- post.comment_count +1
- user_stats.comments_count +1
- user.exp +2
- 帖子作者收到评论通知

**验证SQL**：
```sql
-- 检查评论
SELECT * FROM comment WHERE id = ?;

-- 检查帖子评论数
SELECT comment_count FROM post WHERE id = 1;

-- 检查用户统计
SELECT comments_count FROM user_stats WHERE user_id = ?;
```

---

#### 测试用例 TC_COMMENT_002：回复一级评论
**前置条件**：
1. 已登录用户
2. 一级评论ID=5存在

**测试步骤**：
1. POST /api/posts/1/comments
2. 请求体：
```json
{
  "content": "确实很有见地",
  "replyTo": 5
}
```

**预期结果**：
- HTTP状态码：200
- 新评论的parent_id = 5
- 新评论的reply_to_id = 5
- 被回复用户收到通知

**验证SQL**：
```sql
SELECT parent_id, reply_to_id, reply_to_user_id 
FROM comment WHERE id = ?;
```

---

#### 测试用例 TC_COMMENT_003：回复二级评论
**前置条件**：
1. 已登录用户
2. 二级评论ID=10存在（parent_id=5）

**测试步骤**：
1. POST /api/posts/1/comments
2. replyTo: 10

**预期结果**：
- 新评论的parent_id = 5（一级评论ID）
- 新评论的reply_to_id = 10
- 保持评论最多两层结构

---

#### 测试用例 TC_COMMENT_004：删除自己的评论
**前置条件**：
1. 已登录用户
2. 用户发表的评论ID=15存在

**测试步骤**：
1. DELETE /api/comments/15

**预期结果**：
- HTTP状态码：200
- comment.status = 0（软删除）
- post.comment_count -1
- user_stats.comments_count -1

---

#### 测试用例 TC_COMMENT_005：删除他人评论（非管理员）
**前置条件**：
1. 已登录普通用户
2. 尝试删除别人的评论

**测试步骤**：
1. DELETE /api/comments/20

**预期结果**：
- HTTP状态码：403
- 返回错误信息："无权删除该评论"

---

## 4. 创作模块测试

### 4.1 作品创建
#### 测试用例 TC_WORK_001：保存草稿
**前置条件**：已登录用户
**测试步骤**：
1. POST /api/works
2. 请求体：
```json
{
  "title": "忆江南",
  "content": "江南好，风景旧曾谙。\n日出江花红胜火，春来江水绿如蓝。\n能不忆江南？",
  "cipai": "忆江南",
  "status": "draft"
}
```

**预期结果**：
- HTTP状态码：200
- work表新增记录（status=draft）
- published_at为NULL
- user_stats.works_count不变
- user.exp不变

**验证SQL**：
```sql
SELECT status, published_at FROM work WHERE id = ?;
```

---

#### 测试用例 TC_WORK_002：直接发布作品
**前置条件**：已登录用户
**测试步骤**：
1. POST /api/works
2. status: "published"

**预期结果**：
- HTTP状态码：200
- work表新增记录（status=published）
- published_at有值
- user_stats.works_count +1
- user.exp +10
- 检查成就解锁（如"发布第一篇作品"）

**验证SQL**：
```sql
-- 检查作品
SELECT * FROM work WHERE id = ?;

-- 检查统计
SELECT works_count FROM user_stats WHERE user_id = ?;

-- 检查经验
SELECT exp FROM user WHERE id = ?;

-- 检查成就
SELECT * FROM user_achievement 
WHERE user_id = ? AND achievement_id = (
  SELECT id FROM achievement_config WHERE code = 'first_work'
);
```

---

#### 测试用例 TC_WORK_003：发布草稿
**前置条件**：
1. 已登录用户
2. 草稿作品ID=100存在

**测试步骤**：
1. POST /api/works/100/publish

**预期结果**：
- status变为published
- published_at设置为当前时间
- user_stats.works_count +1
- user.exp +10

---

#### 测试用例 TC_WORK_004：编辑已发布作品
**前置条件**：
1. 已登录用户
2. 已发布作品ID=100存在

**测试步骤**：
1. PUT /api/works/100
2. 修改content字段

**预期结果**：
- 作品内容更新
- updated_at更新
- published_at不变
- 统计和经验不变

---

#### 测试用例 TC_WORK_005：删除已发布作品
**前置条件**：
1. 已登录用户
2. 已发布作品ID=100存在

**测试步骤**：
1. DELETE /api/works/100

**预期结果**：
- 作品被物理删除
- user_stats.works_count -1

---

### 4.2 AI格律检查
#### 测试用例 TC_WORK_006：AI格律检查（通过）
**前置条件**：无需登录
**测试步骤**：
1. POST /api/works/check-meter
2. 请求体：
```json
{
  "content": "江南好，风景旧曾谙。\n日出江花红胜火，春来江水绿如蓝。\n能不忆江南？",
  "cipai": "忆江南"
}
```

**预期结果**：
- HTTP状态码：200
- passed: true
- suggestions为空数组

---

#### 测试用例 TC_WORK_007：AI格律检查（有问题）
**前置条件**：无需登录
**测试步骤**：
1. POST /api/works/check-meter
2. 提交格律错误的内容

**预期结果**：
- HTTP状态码：200
- passed: false
- suggestions数组包含具体建议

---

## 5. 飞花令模块测试

### 5.1 游戏创建
#### 测试用例 TC_GAME_001：创建AI模式游戏
**前置条件**：已登录用户
**测试步骤**：
1. POST /api/flying-flower/games
2. 请求体：
```json
{
  "keyword": "春",
  "mode": "ai"
}
```

**预期结果**：
- HTTP状态码：200
- flying_flower_game表新增记录（status=playing）
- flying_flower_player表新增2条记录（human+ai）
- 返回游戏ID和玩家信息
- room_code为NULL

**验证SQL**：
```sql
-- 检查游戏
SELECT * FROM flying_flower_game WHERE id = ?;

-- 检查玩家
SELECT * FROM flying_flower_player WHERE game_id = ?;
```

---

#### 测试用例 TC_GAME_002：创建PVP模式游戏
**前置条件**：已登录用户
**测试步骤**：
1. POST /api/flying-flower/games
2. mode: "pvp"

**预期结果**：
- 游戏状态为waiting
- 生成6位房间号（room_code）
- 只有1个玩家记录

---

#### 测试用例 TC_GAME_003：加入PVP房间
**前置条件**：
1. 已登录用户B
2. 用户A创建的PVP房间存在

**测试步骤**：
1. POST /api/flying-flower/games/join-by-code?roomCode=ABC123

**预期结果**：
- flying_flower_player表新增玩家B记录
- 游戏状态变为playing
- started_at设置为当前时间
- 通过WebSocket通知用户A

---

### 5.2 游戏进行
#### 测试用例 TC_GAME_004：提交有效诗句
**前置条件**：
1. 已登录用户
2. 游戏ID=1存在且status=playing
3. 轮到当前用户

**测试步骤**：
1. POST /api/flying-flower/games/1/submit
2. 请求体：
```json
{
  "content": "春眠不觉晓，处处闻啼鸟"
}
```

**预期结果**：
- HTTP状态码：200
- valid: true
- flying_flower_round表新增记录（is_valid=1）
- game.current_round +1
- game.current_player_id切换到对手
- 如果是AI模式，AI自动出招

**验证SQL**：
```sql
-- 检查回合记录
SELECT * FROM flying_flower_round 
WHERE game_id = ? AND round_number = ?;

-- 检查游戏状态
SELECT current_round, current_player_id 
FROM flying_flower_game WHERE id = ?;
```

---

#### 测试用例 TC_GAME_005：提交无效诗句（不含关键字）
**前置条件**：同上
**测试步骤**：
1. POST /api/flying-flower/games/1/submit
2. content不包含关键字"春"

**预期结果**：
- HTTP状态码：200
- valid: false
- message: "诗句不包含关键字'春'"
- 游戏状态变为finished
- winner_id设为对手
- finish_reason: "invalid_poem"

---

#### 测试用例 TC_GAME_006：提交重复诗句
**前置条件**：诗句已在本局游戏中使用
**测试步骤**：
1. 提交已使用过的诗句

**预期结果**：
- valid: false
- message: "该诗句已被使用"
- 游戏结束

---

#### 测试用例 TC_GAME_007：非轮次玩家提交
**前置条件**：不是当前玩家的回合
**测试步骤**：
1. POST /api/flying-flower/games/1/submit

**预期结果**：
- HTTP状态码：400
- 返回错误信息："现在不是你的回合"

---

#### 测试用例 TC_GAME_008：主动认输
**前置条件**：
1. 已登录用户
2. 参与游戏ID=1

**测试步骤**：
1. POST /api/flying-flower/games/1/finish
2. 请求体：`{"reason": "surrender"}`

**预期结果**：
- 游戏状态变为finished
- winner_id设为对手
- finish_reason: "surrender"
- finished_at设置
- 更新排行榜数据

---

### 5.3 排行榜
#### 测试用例 TC_GAME_009：获取日排行榜
**前置条件**：有当天的游戏记录
**测试步骤**：
1. GET /api/flying-flower/leaderboard?period=daily&limit=10

**预期结果**：
- HTTP状态码：200
- 返回最多10条排名
- 按wins倒序，wins相同按max_rounds倒序
- 包含用户信息（username、avatar）

---

#### 测试用例 TC_GAME_010：获取周排行榜（无缓存）
**前置条件**：
1. 本周有游戏记录
2. leaderboard表无本周数据

**测试步骤**：
1. GET /api/flying-flower/leaderboard?period=weekly

**预期结果**：
- 实时计算本周数据
- 计算结果写入leaderboard表
- 返回排行榜数据

**验证SQL**：
```sql
SELECT * FROM flying_flower_leaderboard 
WHERE period = 'weekly' AND period_key = '2025-W52';
```

---

## 6. 用户关系模块测试

### 6.1 关注功能
#### 测试用例 TC_FOLLOW_001：关注用户
**前置条件**：
1. 已登录用户A
2. 用户B存在
3. A未关注B

**测试步骤**：
1. POST /api/users/{B的ID}/follow

**预期结果**：
- HTTP状态码：200
- user_follow表新增记录
- A的following_count +1
- B的followers_count +1
- B收到关注通知
- 检查成就（如"关注第一位诗友"）

**验证SQL**：
```sql
-- 检查关注记录
SELECT * FROM user_follow 
WHERE follower_id = ? AND following_id = ?;

-- 检查A的统计
SELECT following_count FROM user_stats WHERE user_id = ?;

-- 检查B的统计
SELECT followers_count FROM user_stats WHERE user_id = ?;

-- 检查通知
SELECT * FROM notification 
WHERE user_id = ? AND type = 'follow'
ORDER BY created_at DESC LIMIT 1;
```

---

#### 测试用例 TC_FOLLOW_002：关注自己
**前置条件**：已登录用户
**测试步骤**：
1. POST /api/users/{自己的ID}/follow

**预期结果**：
- HTTP状态码：400
- 返回错误信息："不能关注自己"

---

#### 测试用例 TC_FOLLOW_003：重复关注
**前置条件**：
1. 已登录用户A
2. A已关注B

**测试步骤**：
1. POST /api/users/{B的ID}/follow

**预期结果**：
- HTTP状态码：400
- 返回错误信息："已关注该用户"

---

#### 测试用例 TC_FOLLOW_004：取消关注
**前置条件**：A已关注B
**测试步骤**：
1. DELETE /api/users/{B的ID}/follow

**预期结果**：
- user_follow表记录删除
- A的following_count -1
- B的followers_count -1

---

### 6.2 推荐功能
#### 测试用例 TC_FOLLOW_005：获取推荐诗友
**前置条件**：
1. 已登录用户
2. 数据库有其他用户

**测试步骤**：
1. GET /api/users/recommendations

**预期结果**：
- 最多返回10个用户
- 排除自己
- 排除已关注的用户
- 按推荐权重排序（等级、作品数、粉丝数）

---

## 7. 个人中心模块测试

### 7.1 个人信息
#### 测试用例 TC_PROFILE_001：获取个人信息
**前置条件**：已登录用户
**测试步骤**：
1. GET /api/users/me

**预期结果**：
- HTTP状态码：200
- 返回完整用户信息
- 包含统计数据
- 包含等级信息和升级进度

---

#### 测试用例 TC_PROFILE_002：更新个人信息
**前置条件**：已登录用户
**测试步骤**：
1. PUT /api/users/me
2. 请求体：
```json
{
  "username": "诗词爱好者",
  "bio": "热爱古典诗词",
  "location": "杭州"
}
```

**预期结果**：
- 用户信息更新成功
- updated_at更新

---

#### 测试用例 TC_PROFILE_003：更新昵称（重复）
**前置条件**：昵称"诗词大师"已被占用
**测试步骤**：
1. PUT /api/users/me
2. username: "诗词大师"

**预期结果**：
- HTTP状态码：400
- 返回错误信息："昵称已被占用"

---

### 7.2 收藏管理
#### 测试用例 TC_PROFILE_004：获取诗词收藏
**前置条件**：
1. 已登录用户
2. 有收藏的诗词

**测试步骤**：
1. GET /api/users/me/collections?type=poem

**预期结果**：
- 只返回type=poem的收藏
- 包含诗词完整信息
- 按收藏时间倒序

---

### 7.3 成就系统
#### 测试用例 TC_PROFILE_005：获取成就列表
**前置条件**：已登录用户
**测试步骤**：
1. GET /api/users/me/achievements

**预期结果**：
- 返回所有成就配置
- 标记已解锁的成就
- 显示未解锁成就的进度（如7/10）
- 统计已解锁数量

---

## 8. 通知系统测试

#### 测试用例 TC_NOTIFY_001：接收评论通知
**前置条件**：
1. 用户A发布了帖子
2. 用户B评论该帖子

**测试步骤**：
1. B评论后，A调用 GET /api/notifications?is_read=0

**预期结果**：
- A收到1条未读通知
- type: "comment"
- 包含评论内容和评论者信息

---

#### 测试用例 TC_NOTIFY_002：标记通知已读
**前置条件**：有未读通知ID=1
**测试步骤**：
1. PATCH /api/notifications/1/read

**预期结果**：
- is_read变为1
- read_at设置为当前时间
- Redis未读计数-1

---

#### 测试用例 TC_NOTIFY_003：成就解锁通知
**前置条件**：用户发布了第10篇作品
**测试步骤**：
1. POST /api/works（第10篇）
2. GET /api/notifications

**预期结果**：
- 收到成就解锁通知
- type: "achievement"
- 包含成就信息和经验奖励

---

## 9. 管理功能测试

### 9.1 举报处理
#### 测试用例 TC_ADMIN_001：提交举报
**前置条件**：
1. 已登录用户
2. 帖子ID=1存在

**测试步骤**：
1. POST /api/reports
2. 请求体：
```json
{
  "targetType": "post",
  "targetId": 1,
  "reason": "spam",
  "description": "这是广告内容"
}
```

**预期结果**：
- report表新增记录
- 管理员收到系统通知

---

#### 测试用例 TC_ADMIN_002：管理员处理举报（删除内容）
**前置条件**：
1. 已登录管理员
2. 有待处理举报ID=1

**测试步骤**：
1. POST /api/admin/reports/1/handle
2. 请求体：
```json
{
  "action": "delete",
  "note": "确认违规"
}
```

**预期结果**：
- report.status变为resolved
- 被举报内容status=0（删除）
- operation_log记录操作
- 举报者和被举报者收到通知

---

#### 测试用例 TC_ADMIN_003：非管理员访问管理接口
**前置条件**：已登录普通用户
**测试步骤**：
1. GET /api/admin/reports

**预期结果**：
- HTTP状态码：403
- 返回错误信息："权限不足"

---

## 10. 边界和异常测试

### 10.1 并发测试
#### 测试用例 TC_CONCURRENT_001：并发点赞同一帖子
**测试步骤**：
1. 100个用户同时点赞帖子ID=1

**预期结果**：
- like_count准确增加100
- like_record表有100条记录
- 无数据不一致

---

#### 测试用例 TC_CONCURRENT_002：并发收藏同一诗词
**测试步骤**：
1. 1000个用户同时收藏诗词ID=1

**预期结果**：
- collect_count准确增加1000
- 无死锁发生

---

### 10.2 Token过期测试
#### 测试用例 TC_AUTH_006：使用过期Token
**前置条件**：Token已过期（超过24小时）
**测试步骤**：
1. GET /api/users/me
2. 携带过期Token

**预期结果**：
- HTTP状态码：401
- 返回错误信息："Token已过期"

---

### 10.3 数据一致性测试
#### 测试用例 TC_CONSISTENCY_001：删除帖子后统计一致性
**前置条件**：
1. 用户发布了5篇帖子
2. posts_count = 5

**测试步骤**：
1. 删除1篇帖子
2. 查询 user_stats.posts_count

**预期结果**：
- posts_count = 4
- 实际帖子数量（status=1）= 4

---

#### 测试用例 TC_CONSISTENCY_002：取消收藏后统计一致性
**前置条件**：
1. 诗词收藏数为100
2. 用户取消收藏

**预期结果**：
- poem.collect_count = 99
- collection表该记录被删除
- 实际收藏数（COUNT）= 99

---

## 11. 性能测试

### 11.1 响应时间
#### 测试用例 TC_PERF_001：列表查询性能
**测试步骤**：
1. GET /api/poems?page=1&pageSize=20
2. 重复100次

**预期结果**：
- 平均响应时间 < 100ms
- P95响应时间 < 200ms

---

#### 测试用例 TC_PERF_002：缓存命中率
**测试步骤**：
1. 连续10次查询每日一诗

**预期结果**：
- 第1次查询数据库
- 后9次命中Redis缓存
- 缓存命中率 = 90%

---

### 11.2 压力测试
#### 测试用例 TC_LOAD_001：高并发发帖
**测试步骤**：
1. 100个并发用户
2. 每个用户发布10篇帖子
3. 持续1分钟

**预期结果**：
- 所有请求成功
- 错误率 < 1%
- 平均响应时间 < 500ms

---

## 12. 数据库完整性测试

#### 测试用例 TC_DB_001：外键约束测试
**测试步骤**：
1. 尝试删除有关联数据的用户

**预期结果**：
- 删除失败
- 返回外键约束错误

---

#### 测试用例 TC_DB_002：触发器测试
**测试步骤**：
1. 插入一条comment记录
2. 查询post.comment_count

**预期结果**：
- comment_count自动+1
- user_stats.comments_count自动+1

---

## 测试工具推荐

### 1. 接口测试
- **Postman**：手动测试，导出测试用例
- **JMeter**：性能测试和压力测试
- **Pytest**：自动化测试脚本

### 2. 数据库验证
```sql
-- 检查数据一致性的SQL模板
-- 检查点赞数
SELECT 
  p.id, 
  p.like_count as recorded_count,
  COUNT(lr.id) as actual_count
FROM post p
LEFT JOIN like_record lr ON lr.target_id = p.id AND lr.target_type = 'post'
GROUP BY p.id
HAVING recorded_count != actual_count;

-- 检查用户统计
SELECT 
  u.id,
  us.posts_count as recorded,
  COUNT(p.id) as actual
FROM user u
LEFT JOIN user_stats us ON u.id = us.user_id
LEFT JOIN post p ON u.id = p.user_id AND p.status = 1
GROUP BY u.id
HAVING recorded != actual;
```

### 3. 缓存验证
```bash
# Redis命令检查缓存
redis-cli
> KEYS daily_poem:*
> TTL daily_poem:2025-12-26
> GET user:123
```

---

## 测试执行流程

1. **单元测试**：先测试单个接口功能
2. **集成测试**：测试接口间的协作
3. **场景测试**：按时序图完整流程测试
4. **性能测试**：验证系统性能指标
5. **安全测试**：Token、权限、注入攻击
6. **回归测试**：每次修改后重跑核心用例