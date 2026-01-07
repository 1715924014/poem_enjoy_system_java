# 雅韵诗社 - 后端开发完整方案


## 二、接口详细实现逻辑

现在开始详细说明每个接口的实现逻辑：

### 2.1 认证模块

#### 1. 微信小程序登录

```
POST /api/auth/wechat/login
```

**入参：**
```json
{
  "code": "023xxx" // 微信授权码
}
```

**业务逻辑：**
1. 接收前端传来的 `code`
2. 调用微信接口获取 `openid` 和 `session_key`：
   - GET https://api.weixin.qq.com/sns/jscode2session
   - 参数：
     - appid: 小程序AppID
     - secret: 小程序AppSecret
     - js_code: code
     - grant_type: authorization_code
3. 根据 openid 查询 user 表：
   - 如果存在：返回用户信息，生成 JWT token
   - 如果不存在：创建新用户记录
     - 生成默认昵称：诗友_ + 随机6位数字
     - 设置默认头像
     - 初始等级为1，经验值为0
     - 同时在 user_stats 表插入初始统计数据
4. 生成 JWT token（有效期24小时）
5. 更新用户登录日志

**返回：**
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "user": {
      "id": "123",
      "username": "诗友_123456",
      "avatar": "https://...",
      "level": 1,
      "exp": 0,
      "joinDate": "2025-12-26T10:00:00Z",
      "stats": {
        "worksCount": 0,
        "followersCount": 0,
        "followingCount": 0
      }
    }
  }
}
```

#### 2. 手机号登录

```
POST /api/auth/phone/login
```

**入参：**
```json
{
  "phone": "13800138000",
  "code": "123456"
}
```

**业务逻辑：**
1. 校验手机号格式（正则表达式）
2. 查询 sms_code 表验证验证码：
   - 检查验证码是否存在
   - 检查是否已使用（status=1）
   - 检查是否过期（expired_at < now）
   - 验证码错误超过3次，需要重新发送
3. 验证通过后，将验证码状态更新为已使用（status=1）
4. 根据手机号查询 user 表：
   - 存在：直接登录
   - 不存在：创建新用户（同微信登录逻辑）
5. 生成 JWT token
6. 记录登录日志

**返回：** 同微信登录

#### 3. 发送验证码

```
POST /api/auth/sms/send
```

**入参：**
```json
{
  "phone": "13800138000"
}
```

**业务逻辑：**
1. 校验手机号格式
2. 检查发送频率限制：
   - 同一手机号60秒内只能发送一次
   - 查询 sms_code 表最近一条记录的 created_at
3. 生成6位随机验证码
4. 调用阿里云短信服务发送验证码：
   ```java
   // 使用阿里云SDK
   SendSmsRequest request = new SendSmsRequest();
   request.setPhoneNumbers(phone);
   request.setSignName("雅韵诗社");
   request.setTemplateCode("SMS_xxx");
   request.setTemplateParam("{\"code\":\"" + code + "\"}");
   ```
5. 发送成功后，插入 sms_code 表：
   - code: 验证码
   - phone: 手机号
   - type: "login"
   - status: 0（未使用）
   - expired_at: 当前时间 + 5分钟
6. 定时任务清理过期验证码（每小时执行一次）

**返回：**
```json
{
  "code": 200,
  "message": "验证码已发送",
  "data": {
    "expiresIn": 300 // 过期时间（秒）
  }
}
```

#### 4. 退出登录

```
POST /api/auth/logout
```

**请求头：**
```
Authorization: Bearer {token}
```

**业务逻辑：**
1. 解析 JWT token 获取用户ID
2. 可选：将 token 加入黑名单（Redis存储）
3. 记录退出日志

**返回：**
```json
{
  "code": 200,
  "message": "退出成功"
}
```

---

### 2.2 诗词库模块

#### 1. 获取诗词列表

```
GET /api/poems?page=1&pageSize=20&dynasty=唐&category=五言绝句&theme=写景&search=春
```

**入参**（Query参数）：
- page: 1 (默认)
- pageSize: 20 (默认，最大100)
- dynasty: 唐/宋/元/明/清 (可选)
- category: 五言绝句/七言律诗/词/曲 (可选)
- theme: 思乡/写景/抒情/送别 (可选)
- search: 搜索关键词 (可选)

**业务逻辑：**
1. 构建动态SQL查询：
```sql
SELECT * FROM poem
WHERE 1=1
AND (dynasty = ? OR ? IS NULL)
AND (category = ? OR ? IS NULL)
AND (theme = ? OR ? IS NULL)
AND (
  (title LIKE CONCAT('%', ?, '%') OR ? IS NULL)
  OR (content LIKE CONCAT('%', ?, '%') OR ? IS NULL)
  OR (author LIKE CONCAT('%', ?, '%') OR ? IS NULL)
)
ORDER BY created_at DESC
LIMIT ?, ?
```
2. 执行分页查询
3. 查询总数（COUNT）
4. 组装返回数据

**返回：**
```json
{
  "code": 200,
  "data": {
    "poems": [
      {
        "id": 1,
        "title": "春晓",
        "author": "孟浩然",
        "dynasty": "唐",
        "content": "春眠不觉晓，处处闻啼鸟...",
        "category": "五言绝句",
        "theme": "写景",
        "tags": ["春天", "写景"],
        "collectCount": 1234,
        "viewCount": 5678
      }
    ],
    "total": 500,
    "page": 1,
    "pageSize": 20
  }
}
```

#### 2. 获取诗词详情

```
GET /api/poems/{id}
```

**业务逻辑：**
1. 根据ID查询 poem 表，获取完整信息（包括 translation, annotations）
2. 浏览数 +1（异步更新，避免阻塞）：
```sql
UPDATE poem SET view_count = view_count + 1 WHERE id = ?
```
3. 如果用户已登录，查询是否已收藏：
```sql
SELECT COUNT(*) FROM collection
WHERE user_id = ? AND target_type = 'poem' AND target_id = ?
```
4. 记录浏览日志（operation_log表）

**返回：**
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "title": "春晓",
    "author": "孟浩然",
    "dynasty": "唐",
    "content": "春眠不觉晓，处处闻啼鸟。\n夜来风雨声，花落知多少。",
    "category": "五言绝句",
    "theme": "写景",
    "translation": "春天睡醒不觉天已破晓...",
    "annotations": [
      {
        "word": "晓",
        "meaning": "天刚亮的时候"
      }
    ],
    "tags": ["春天", "写景"],
    "collectCount": 1234,
    "viewCount": 5679,
    "isCollected": true // 当前用户是否已收藏
  }
}
```

#### 3. 每日一诗

```
GET /api/poems/daily
```

**业务逻辑：**
1. 查询 daily_poem 表，获取今天的推荐：
```sql
SELECT poem_id, reason FROM daily_poem
WHERE display_date = CURDATE()
```
2. 如果不存在，随机选择一首：
```sql
SELECT * FROM poem ORDER BY RAND() LIMIT 1
```
并插入 daily_poem 表
3. 根据 poem_id 查询诗词完整信息

**返回：**
```json
{
  "code": 200,
  "data": {
    "poem": { /* 诗词对象 */ },
    "reason": "这是一首描写春天美景的经典之作..."
  }
}
```

#### 4. 搜索诗词

```
GET /api/poems/search?q=春&page=1&pageSize=20
```

**业务逻辑：**
1. 使用全文索引搜索（MySQL FULLTEXT）：
```sql
SELECT * FROM poem
WHERE MATCH(title, content, author) AGAINST(? IN NATURAL LANGUAGE MODE)
ORDER BY MATCH(title, content, author) AGAINST(? IN NATURAL LANGUAGE MODE) DESC
LIMIT ?, ?
```
2. 如果结果少于5条，降级为 LIKE 查询：
```sql
SELECT * FROM poem
WHERE title LIKE CONCAT('%', ?, '%')
OR content LIKE CONCAT('%', ?, '%')
OR author LIKE CONCAT('%', ?, '%')
```

**返回：** 同获取列表

#### 5. 收藏诗词

```
POST /api/poems/{id}/collect
Authorization: Bearer {token}
```

**业务逻辑：**
1. 验证用户登录状态（JWT token）
2. 检查诗词是否存在
3. 检查是否已收藏：
```sql
SELECT COUNT(*) FROM collection
WHERE user_id = ? AND target_type = 'poem' AND target_id = ?
```
4. 如果未收藏，插入记录：
```sql
INSERT INTO collection (user_id, target_type, target_id)
VALUES (?, 'poem', ?)
```
5. 更新诗词收藏数：
```sql
UPDATE poem SET collect_count = collect_count + 1 WHERE id = ?
```
6. 异步触发成就检查（如"收藏100首诗"）

**返回：**
```json
{
  "code": 200,
  "message": "收藏成功",
  "data": {
    "isCollected": true,
    "collectCount": 1235
  }
}
```

#### 6. 取消收藏诗词

```
DELETE /api/poems/{id}/collect
Authorization: Bearer {token}
```

**业务逻辑：**
1. 验证用户登录状态
2. 删除收藏记录：
```sql
DELETE FROM collection
WHERE user_id = ? AND target_type = 'poem' AND target_id = ?
```
3. 更新诗词收藏数：
```sql
UPDATE poem SET collect_count = collect_count - 1 WHERE id = ?
```

**返回：**
```json
{
  "code": 200,
  "message": "取消收藏成功",
  "data": {
    "isCollected": false,
    "collectCount": 1234
  }
}
```

#### 7. 朗诵诗词（TTS）

```
GET /api/poems/{id}/audio
```

**业务逻辑：**
1. 查询诗词内容
2. 调用已有的 AI TTS 服务生成音频：
   - 将诗词内容传给 AI 接口
   - AI 返回音频流或音频URL
3. 实时生成模式：
   - 直接返回音频流（StreamingResponseBody）
   - 设置响应头：`Content-Type: audio/mpeg`
4. 可选优化：缓存生成的音频到 OSS

**返回：** 音频文件流

---

### 2.3 论坛模块

#### 1. 获取帖子列表

```
GET /api/posts?page=1&pageSize=20&type=discussion&sort=latest&search=春天
```

**入参：**
- page: 1
- pageSize: 20
- type: discussion/appreciation/creation (可选)
- sort: latest(最新)/hot(热门)/pinned(精华) (默认latest)
- search: 搜索关键词 (可选)

**业务逻辑：**
1. 构建动态SQL：
```sql
SELECT p.*, u.username, u.avatar
FROM post p
LEFT JOIN user u ON p.user_id = u.id
WHERE p.status = 1
AND (p.type = ? OR ? IS NULL)
AND (
  (p.title LIKE CONCAT('%', ?, '%') OR ? IS NULL)
  OR (p.content LIKE CONCAT('%', ?, '%') OR ? IS NULL)
)
ORDER BY
  CASE WHEN ? = 'pinned' THEN p.is_pinned END DESC,
  CASE WHEN ? = 'hot' THEN (p.like_count * 2 + p.comment_count * 3 + p.view_count) END DESC,
  CASE WHEN ? = 'latest' THEN p.created_at END DESC
LIMIT ?, ?
```
2. 精华帖始终置顶（is_pinned=1）
3. 热门排序算法：热度 = 点赞数*2 + 评论数*3 + 浏览数*0.1

**返回：**
```json
{
  "code": 200,
  "data": {
    "posts": [
      {
        "id": 1,
        "type": "discussion",
        "title": "如何理解'春江潮水连海平'",
        "content": "...",
        "author": {
          "id": "123",
          "name": "诗友_123",
          "avatar": "https://..."
        },
        "tags": ["讨论", "张若虚"],
        "isPinned": false,
        "stats": {
          "likes": 100,
          "comments": 50,
          "views": 1000
        },
        "createdAt": "2025-12-26T10:00:00Z"
      }
    ],
    "total": 500,
    "page": 1,
    "pageSize": 20
  }
}
```

#### 2. 获取帖子详情

```
GET /api/posts/{id}
```

**业务逻辑：**
1. 查询帖子信息（JOIN user表获取作者信息）
2. 浏览数 +1（异步）
3. 如果用户已登录，查询是否已点赞、已收藏
4. 记录浏览日志

**返回：**
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "type": "discussion",
    "title": "...",
    "content": "...",
    "images": ["https://..."],
    "author": {
      "id": "123",
      "name": "诗友_123",
      "avatar": "https://...",
      "level": 3
    },
    "tags": ["讨论"],
    "isPinned": false,
    "stats": {
      "likes": 100,
      "comments": 50,
      "views": 1001
    },
    "isLiked": true,
    "isCollected": false,
    "createdAt": "2025-12-26T10:00:00Z",
    "updatedAt": "2025-12-26T11:00:00Z"
  }
}
```

#### 3. 创建帖子

```
POST /api/posts
Authorization: Bearer {token}
```

**入参：**
```json
{
  "title": "如何理解'春江潮水连海平'",
  "content": "今天读到张若虚的《春江花月夜》...",
  "type": "discussion",
  "tags": ["讨论", "张若虚"],
  "images": ["https://oss.../image1.jpg"]
}
```

**业务逻辑：**
1. 验证用户登录状态
2. 校验参数：
   - title 不能为空，长度1-200字符
   - content 不能为空，长度1-10000字符
   - type 必须是 discussion/appreciation/creation
   - tags 最多5个
3. 插入 post 表：
```sql
INSERT INTO post (user_id, type, title, content, images, tags, status)
VALUES (?, ?, ?, ?, ?, ?, 1)
```
4. 更新用户统计：
```sql
UPDATE user_stats SET posts_count = posts_count + 1 WHERE user_id = ?
```
5. 增加用户经验值：+5 exp
6. 异步检查成就解锁（如"发布10个帖子"）
7. 记录操作日志

**返回：**
```json
{
  "code": 200,
  "message": "发布成功",
  "data": {
    "id": 123,
    "title": "...",
    // ... 完整帖子对象
  }
}
```

#### 4. 更新帖子

```
PUT /api/posts/{id}
Authorization: Bearer {token}
```

**入参：** 同创建帖子

**业务逻辑：**
1. 验证用户登录状态
2. 检查帖子是否存在
3. 验证权限：只能编辑自己的帖子
```sql
SELECT user_id FROM post WHERE id = ?
```
4. 更新帖子：
```sql
UPDATE post
SET title = ?, content = ?, tags = ?, images = ?, updated_at = NOW()
WHERE id = ? AND user_id = ?
```

**返回：** 更新后的帖子对象

#### 5. 删除帖子

```
DELETE /api/posts/{id}
Authorization: Bearer {token}
```

**业务逻辑：**
1. 验证用户登录状态
2. 验证权限（只能删除自己的帖子）
3. 软删除（更新status=0）：
```sql
UPDATE post SET status = 0 WHERE id = ? AND user_id = ?
```
4. 更新用户统计：
```sql
UPDATE user_stats SET posts_count = posts_count - 1 WHERE user_id = ?
```
5. 级联删除评论（可选，或保留评论但标记帖子已删除）

**返回：**
```json
{
  "code": 200,
  "message": "删除成功"
}
```

#### 6. 点赞帖子

```
POST /api/posts/{id}/like
Authorization: Bearer {token}
```

**业务逻辑：**
1. 验证用户登录
2. 检查帖子是否存在
3. 检查是否已点赞：
```sql
SELECT COUNT(*) FROM like_record
WHERE user_id = ? AND target_type = 'post' AND target_id = ?
```
4. 如果未点赞，插入记录：
```sql
INSERT INTO like_record (user_id, target_type, target_id)
VALUES (?, 'post', ?)
```
5. 更新帖子点赞数：
```sql
UPDATE post SET like_count = like_count + 1 WHERE id = ?
```
6. 更新作者的 likes_received 统计
7. 异步通知作者（可选）

**返回：**
```json
{
  "code": 200,
  "message": "点赞成功",
  "data": {
    "liked": true,
    "likesCount": 101
  }
}
```

#### 7. 取消点赞帖子

```
DELETE /api/posts/{id}/like
Authorization: Bearer {token}
```

**业务逻辑：**
1. 删除点赞记录
2. 更新帖子点赞数（-1）
3. 更新作者统计

**返回：**
```json
{
  "code": 200,
  "data": {
    "liked": false,
    "likesCount": 100
  }
}
```

#### 8. 加精/取消加精

```
POST /api/posts/{id}/pin
DELETE /api/posts/{id}/pin
Authorization: Bearer {token}
```

**业务逻辑：**
1. 验证用户是否为管理员（user表添加role字段：admin/user）
2. 更新帖子：
```sql
UPDATE post SET is_pinned = ? WHERE id = ?
```
3. 记录操作日志

**返回：** 更新后的帖子对象

#### 9. 分享帖子

```
POST /api/posts/{id}/share
```

**业务逻辑：**
1. 生成分享链接：https://your-domain.com/posts/{id}
2. 生成分享图片（可选）：
   - 使用工具生成带有帖子标题、作者、二维码的分享卡片
   - 上传到OSS
3. 更新分享数：
```sql
UPDATE post SET share_count = share_count + 1 WHERE id = ?
```

**返回：**
```json
{
  "code": 200,
  "data": {
    "shareUrl": "https://your-domain.com/posts/123",
    "shareImage": "https://oss.../share-123.jpg"
  }
}
```

---

### 2.4 评论模块

#### 1. 获取评论列表

```
GET /api/posts/{postId}/comments?page=1&pageSize=20
```

**业务逻辑：**
1. 查询一级评论（parent_id IS NULL）：
```sql
SELECT c.*, u.username, u.avatar, u.location
FROM comment c
LEFT JOIN user u ON c.user_id = u.id
WHERE c.post_id = ? AND c.parent_id IS NULL AND c.status = 1
ORDER BY c.created_at DESC
LIMIT ?, ?
```
2. 对每条一级评论，查询其回复（二级评论）：
```sql
SELECT c.*, u.username, u.avatar,
       ru.username as reply_to_username
FROM comment c
LEFT JOIN user u ON c.user_id = u.id
LEFT JOIN user ru ON c.reply_to_user_id = ru.id
WHERE c.parent_id = ? AND c.status = 1
ORDER BY c.created_at ASC
LIMIT 3  -- 只加载前3条回复，更多需要点击"查看更多"
```
3. 如果用户已登录，查询每条评论的点赞状态

**返回：**
```json
{
  "code": 200,
  "data": {
    "comments": [
      {
        "id": 1,
        "content": "写得真好！",
        "author": {
          "id": "123",
          "name": "诗友_123",
          "avatar": "https://...",
          "location": "杭州"
        },
        "likes": 10,
        "isLiked": false,
        "createdAt": "2025-12-26T10:00:00Z",
        "replies": [
          {
            "id": 2,
            "content": "确实很有见地",
            "author": { /* ... */ },
            "replyTo": {
              "commentId": 1,
              "authorName": "诗友_123"
            },
            "likes": 5,
            "createdAt": "2025-12-26T10:30:00Z"
          }
        ],
        "replyCount": 10,
        "showMoreReplies": true
      }
    ],
    "total": 50
  }
}
```

#### 2. 创建评论

```
POST /api/posts/{postId}/comments
Authorization: Bearer {token}
```

**入参：**
```json
{
  "content": "写得真好！",
  "replyTo": 5,
  "images": ["https://..."]
}
```

**业务逻辑：**
1. 验证用户登录
2. 验证帖子是否存在
3. 如果是回复评论（replyTo存在）：
   - 验证被回复的评论是否存在
   - 获取被回复评论的parent_id：
     - 如果parent_id为NULL，说明回复的是一级评论，则新评论的parent_id=replyTo
     - 如果parent_id不为NULL，说明回复的是二级评论，则新评论的parent_id=该评论的parent_id
4. 插入评论：
```sql
INSERT INTO comment
(post_id, user_id, parent_id, reply_to_id, reply_to_user_id, content, images)
VALUES (?, ?, ?, ?, ?, ?, ?)
```
5. 更新帖子评论数：
```sql
UPDATE post SET comment_count = comment_count + 1 WHERE id = ?
```
6. 更新用户统计：
```sql
UPDATE user_stats SET comments_count = comments_count + 1 WHERE user_id = ?
```
7. 增加经验值：+2 exp
8. 异步通知被回复的用户（可选）
9. 异步检查成就

**返回：**
```json
{
  "code": 200,
  "message": "评论成功",
  "data": {
    "id": 123,
    "content": "...",
    // ... 完整评论对象
  }
}
```

#### 3. 删除评论

```
DELETE /api/comments/{id}
Authorization: Bearer {token}
```

**业务逻辑：**
1. 验证用户登录
2. 验证权限（只能删除自己的评论）
3. 软删除：
```sql
UPDATE comment SET status = 0 WHERE id = ? AND user_id = ?
```
4. 更新帖子评论数（-1）
5. 更新用户统计

**返回：**
```json
{
  "code": 200,
  "message": "删除成功"
}
```

#### 4. 点赞评论 / 取消点赞

```
POST /api/comments/{id}/like
DELETE /api/comments/{id}/like
Authorization: Bearer {token}
```

**业务逻辑：** 同帖子点赞，target_type='comment'

---

### 2.5 创作模块

#### 1. 获取词牌列表

```
GET /api/cipai
```

**业务逻辑：**
1. 查询 cipai 表所有词牌
2. 按热度或拼音排序

**返回：**
```json
{
  "code": 200,
  "data": {
    "cipai": [
      {
        "id": 1,
        "name": "水调歌头",
        "wordCount": 95,
        "description": "宋词常用词牌...",
        "pattern": "... 格律模式 ..."
      }
    ]
  }
}
```

#### 2. 获取用户作品列表

```
GET /api/works?status=all&page=1&pageSize=20
Authorization: Bearer {token}
```

**入参：**
- status: draft/published/all (默认all)
- page: 1
- pageSize: 20

**业务逻辑：**
1. 验证用户登录
2. 查询当前用户的作品：
```sql
SELECT * FROM work
WHERE user_id = ?
AND (status = ? OR ? = 'all')
ORDER BY updated_at DESC
LIMIT ?, ?
```

**返回：**
```json
{
  "code": 200,
  "data": {
    "works": [
      {
        "id": 1,
        "title": "忆江南",
        "content": "...",
        "cipai": "忆江南",
        "status": "published",
        "stats": {
          "likes": 50,
          "comments": 20,
          "collects": 10
        },
        "createdAt": "2025-12-20T10:00:00Z",
        "publishedAt": "2025-12-21T10:00:00Z"
      }
    ],
    "total": 15
  }
}
```

#### 3. 创建/保存作品

```
POST /api/works
Authorization: Bearer {token}
```

**入参：**
```json
{
  "title": "忆江南",
  "content": "江南好，风景旧曾谙。\n日出江花红胜火，春来江水绿如蓝。\n能不忆江南？",
  "cipai": "忆江南",
  "status": "draft"
}
```

**业务逻辑：**
1. 验证用户登录
2. 校验参数（title、content不能为空）
3. 插入作品：
```sql
INSERT INTO work (user_id, title, content, cipai, status, published_at)
VALUES (?, ?, ?, ?, ?,
  CASE WHEN ? = 'published' THEN NOW() ELSE NULL END
)
```
4. 如果是发布状态（published）：
   - 更新用户统计：works_count +1
   - 增加经验值：+10 exp
   - 检查成就（如"发布第一篇作品"）

**返回：**
```json
{
  "code": 200,
  "message": "保存成功",
  "data": {
    "id": 123,
    // ... 完整作品对象
  }
}
```

#### 4. 更新作品

```
PUT /api/works/{id}
Authorization: Bearer {token}
```

**业务逻辑：**
1. 验证权限（只能编辑自己的作品）
2. 更新作品：
```sql
UPDATE work
SET title = ?, content = ?, cipai = ?, status = ?,
    published_at = CASE
      WHEN ? = 'published' AND published_at IS NULL THEN NOW()
      ELSE published_at
    END,
    updated_at = NOW()
WHERE id = ? AND user_id = ?
```
3. 如果从草稿改为发布，增加经验值和统计

**返回：** 更新后的作品对象

#### 5. 发布作品（从草稿）

```
POST /api/works/{id}/publish
Authorization: Bearer {token}
```

**业务逻辑：**
1. 验证权限
2. 检查作品当前状态是否为draft
3. 更新状态和发布时间：
```sql
UPDATE work
SET status = 'published', published_at = NOW()
WHERE id = ? AND user_id = ? AND status = 'draft'
```
4. 更新统计和经验值

**返回：** 更新后的作品对象

#### 6. 删除作品

```
DELETE /api/works/{id}
Authorization: Bearer {token}
```

**业务逻辑：**
1. 验证权限
2. 物理删除：
```sql
DELETE FROM work WHERE id = ? AND user_id = ?
```
3. 如果是已发布作品，更新统计（-1）

**返回：** 成功信息

#### 7. 获取作品详情

```
GET /api/works/{id}
```

**业务逻辑：**
1. 查询作品详情（JOIN user表获取作者信息）
2. 浏览数 +1
3. 如果用户已登录，查询点赞、收藏状态

**返回：**
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "title": "忆江南",
    "content": "...",
    "cipai": "忆江南",
    "author": {
      "id": "123",
      "name": "诗友_123",
      "avatar": "https://...",
      "level": 3
    },
    "stats": {
      "likes": 50,
      "comments": 20,
      "collects": 10,
      "views": 500
    },
    "isLiked": false,
    "isCollected": false,
    "publishedAt": "2025-12-21T10:00:00Z"
  }
}
```

#### 8. AI 格律检查

```
POST /api/works/check-meter
```

**入参：**
```json
{
  "content": "江南好，风景旧曾谙...",
  "cipai": "忆江南"
}
```

**业务逻辑：**
1. 调用已有的 AI 格律检查接口：
   - 传入诗词内容和词牌名
   - AI 返回格律检查结果
2. 解析 AI 返回的数据，格式化为前端需要的格式

**返回：**
```json
{
  "code": 200,
  "data": {
    "passed": false,
    "suggestions": [
      {
        "line": 2,
        "issue": "第三字应为仄声",
        "suggestion": "可将'旧'改为仄声字"
      }
    ]
  }
}
```

---

### 2.6 飞花令游戏模块

#### 1. 创建游戏

```
POST /api/flying-flower/games
Authorization: Bearer {token}
```

**入参：**
```json
{
  "keyword": "春",
  "mode": "ai"
}
```

**业务逻辑：**
1. 验证用户登录
2. 验证关键字（必须是单个汉字）
3. 插入游戏记录：
```sql
INSERT INTO flying_flower_game
(keyword, mode, status, room_code, created_at)
VALUES (?, ?, 'waiting', ?, NOW())
```
   - 如果是PVP模式，生成6位房间号（room_code）
   - 如果是AI模式，status直接设为'playing'
4. 插入玩家记录：
```sql
-- 人类玩家
INSERT INTO flying_flower_player
(game_id, user_id, player_type, player_name, avatar, turn_order)
VALUES (?, ?, 'human', ?, ?, 0)
```
5. 如果是AI模式，同时插入AI玩家：
```sql
INSERT INTO flying_flower_player
(game_id, user_id, player_type, player_name, avatar, turn_order)
VALUES (?, NULL, 'ai', 'AI诗仙', 'https://.../ai-avatar.png', 1)
```
6. 如果是AI模式且AI先手，调用AI接口出第一句

**返回：**
```json
{
  "code": 200,
  "data": {
    "id": 123,
    "keyword": "春",
    "mode": "ai",
    "roomCode": null,
    "status": "playing",
    "currentRound": 1,
    "players": [
      {
        "id": 1,
        "userId": "123",
        "playerType": "human",
        "playerName": "诗友_123",
        "avatar": "https://...",
        "turnOrder": 0
      },
      {
        "id": 2,
        "playerType": "ai",
        "playerName": "AI诗仙",
        "avatar": "https://...",
        "turnOrder": 1
      }
    ],
    "rounds": []
  }
}
```

#### 2. 加入游戏（PVP）

```
POST /api/flying-flower/games/{id}/join
或
POST /api/flying-flower/games/join-by-code?roomCode=ABC123
Authorization: Bearer {token}
```

**业务逻辑：**
1. 验证用户登录
2. 查询游戏是否存在且状态为'waiting'
3. 检查游戏是否已满（2个玩家）
4. 插入玩家记录（turn_order=1）
5. 更新游戏状态为'playing'：
```sql
UPDATE flying_flower_game
SET status = 'playing', started_at = NOW()
WHERE id = ?
```
6. 通过WebSocket通知房间内其他玩家

**返回：** 完整的游戏对象

#### 3. 提交诗句

```
POST /api/flying-flower/games/{id}/submit
Authorization: Bearer {token}
```

**入参：**
```json
{
  "content": "春眠不觉晓，处处闻啼鸟"
}
```

**业务逻辑：**
1. 验证用户登录
2. 检查游戏状态（必须是'playing'）
3. 检查是否轮到当前玩家出招：
```sql
SELECT current_player_id FROM flying_flower_game WHERE id = ?
```
4. 调用 AI 接口验证诗句：
   - 验证是否包含关键字
   - 验证是否是真实诗句
   - 验证是否已被使用过（查询round表）
5. 插入回合记录：
```sql
INSERT INTO flying_flower_round
(game_id, round_number, player_id, user_id, content,
 is_valid, validation_msg, response_time)
VALUES (?, ?, ?, ?, ?, ?, ?, ?)
```
6. 如果验证失败：
   - 游戏结束
   - 更新游戏状态和获胜者
   - 返回失败信息
7. 如果验证成功：
   - 更新游戏回合数和当前玩家：
```sql
UPDATE flying_flower_game
SET current_round = current_round + 1,
    current_player_id = ? -- 下一个玩家ID
WHERE id = ?
```
   - 如果是AI模式，触发AI出招
   - 通过WebSocket通知对手
8. 更新排行榜数据（异步）

**返回：**
```json
{
  "code": 200,
  "data": {
    "valid": true,
    "message": "对句成功！",
    "game": {
      "id": 123,
      "currentRound": 2,
      "status": "playing",
      "rounds": [
        {
          "roundNumber": 1,
          "playerId": 1,
          "playerName": "诗友_123",
          "content": "春眠不觉晓，处处闻啼鸟",
          "poemSource": "孟浩然《春晓》",
          "isValid": true,
          "createdAt": "2025-12-26T10:00:00Z"
        }
      ]
    }
  }
}
```

#### 4. 获取游戏状态

```
GET /api/flying-flower/games/{id}
```

**业务逻辑：**
1. 查询游戏信息
2. 查询玩家列表
3. 查询所有回合记录
4. 组装返回数据

**返回：** 完整的游戏对象

#### 5. 结束游戏

```
POST /api/flying-flower/games/{id}/finish
Authorization: Bearer {token}
```

**入参：**
```json
{
  "reason": "surrender"
}
```

**业务逻辑：**
1. 验证用户是游戏参与者
2. 更新游戏状态：
```sql
UPDATE flying_flower_game
SET status = 'finished',
    winner_id = ?, -- 对手ID
    finish_reason = ?,
    finished_at = NOW()
WHERE id = ?
```
3. 更新玩家胜负记录
4. 更新排行榜
5. 更新用户经验值和成就
6. 通过WebSocket通知对手

**返回：** 完整的游戏结果

#### 6. 获取排行榜

```
GET /api/flying-flower/leaderboard?period=weekly&limit=10
```

**入参：**
- period: daily/weekly/monthly/all
- limit: 10 (默认，最大100)

**业务逻辑：**
1. 计算period_key：
   - daily: "2025-12-26"
   - weekly: "2025-W52"（ISO周）
   - monthly: "2025-12"
   - all: "all"
2. 查询排行榜：
```sql
SELECT l.*, u.username, u.avatar
FROM flying_flower_leaderboard l
LEFT JOIN user u ON l.user_id = u.id
WHERE l.period = ? AND l.period_key = ?
ORDER BY l.rank ASC
LIMIT ?
```
3. 如果当前时间段数据不存在，实时计算：
```sql
SELECT
  fp.user_id,
  COUNT(CASE WHEN fp.is_winner = 1 THEN 1 END) as wins,
  COUNT(CASE WHEN fp.is_winner = 0 THEN 1 END) as losses,
  MAX(g.current_round) as max_rounds,
  SUM(g.current_round) as total_rounds
FROM flying_flower_player fp
JOIN flying_flower_game g ON fp.game_id = g.id
WHERE g.status = 'finished'
AND g.finished_at >= ? AND g.finished_at < ?
GROUP BY fp.user_id
ORDER BY wins DESC, max_rounds DESC
LIMIT ?
```
4. 缓存结果到 leaderboard 表

**返回：**
```json
{
  "code": 200,
  "data": {
    "rankings": [
      {
        "rank": 1,
        "user": {
          "id": "123",
          "name": "诗友_123",
          "avatar": "https://..."
        },
        "wins": 15,
        "losses": 3,
        "maxRounds": 25,
        "totalRounds": 180
      }
    ]
  }
}
```

---

### 2.7 用户关系模块

#### 1. 关注用户

```
POST /api/users/{userId}/follow
Authorization: Bearer {token}
```

**业务逻辑：**
1. 验证用户登录
2. 检查不能关注自己
3. 检查目标用户是否存在
4. 检查是否已关注：
```sql
SELECT COUNT(*) FROM user_follow
WHERE follower_id = ? AND following_id = ?
```
5. 如果未关注，插入记录：
```sql
INSERT INTO user_follow (follower_id, following_id)
VALUES (?, ?)
```
6. 更新双方统计：
```sql
UPDATE user_stats SET following_count = following_count + 1
WHERE user_id = ?

UPDATE user_stats SET followers_count = followers_count + 1
WHERE user_id = ?
```
7. 异步检查成就（如"关注第一位诗友"）
8. 异步通知被关注用户（可选）

**返回：**
```json
{
  "code": 200,
  "message": "关注成功",
  "data": {
    "isFollowing": true
  }
}
```

#### 2. 取消关注

```
DELETE /api/users/{userId}/follow
Authorization: Bearer {token}
```

**业务逻辑：**
1. 删除关注记录
2. 更新双方统计（-1）

**返回：**
```json
{
  "code": 200,
  "message": "取消关注成功",
  "data": {
    "isFollowing": false
  }
}
```

#### 3. 获取关注列表

```
GET /api/users/{userId}/following?page=1&pageSize=20
```

**业务逻辑：**
1. 查询关注列表：
```sql
SELECT u.*, us.*
FROM user_follow f
JOIN user u ON f.following_id = u.id
JOIN user_stats us ON u.id = us.user_id
WHERE f.follower_id = ?
ORDER BY f.created_at DESC
LIMIT ?, ?
```
2. 如果是当前登录用户查看，标记每个用户的关注状态

**返回：**
```json
{
  "code": 200,
  "data": {
    "users": [
      {
        "id": "456",
        "username": "诗友_456",
        "avatar": "https://...",
        "level": 5,
        "stats": {
          "worksCount": 20,
          "followersCount": 100,
          "followingCount": 50
        },
        "isFollowing": true
      }
    ],
    "total": 50
  }
}
```

#### 4. 获取粉丝列表

```
GET /api/users/{userId}/followers?page=1&pageSize=20
```

**业务逻辑：** 同关注列表，查询条件改为 `following_id = ?`

#### 5. 获取推荐诗友

```
GET /api/users/recommendations
Authorization: Bearer {token}
```

**业务逻辑：**
1. 推荐算法：
   - 等级较高的用户
   - 作品数较多的用户
   - 粉丝数较多的用户
   - 排除已关注的用户
   - 排除自己
2. SQL查询：
```sql
SELECT u.*, us.*
FROM user u
JOIN user_stats us ON u.id = us.user_id
WHERE u.id != ?
AND u.id NOT IN (
  SELECT following_id FROM user_follow WHERE follower_id = ?
)
ORDER BY
  (u.level * 10 + us.works_count + us.followers_count / 10) DESC
LIMIT 10
```

**返回：**
```json
{
  "code": 200,
  "data": {
    "users": [
      {
        "id": "789",
        "username": "诗词大师",
        "avatar": "https://...",
        "level": 8,
        "bio": "钟情于宋词...",
        "stats": {
          "worksCount": 100,
          "followersCount": 5000
        }
      }
    ]
  }
}
```

---

### 2.8 个人中心模块

#### 1. 获取个人信息

```
GET /api/users/me
Authorization: Bearer {token}
```

**业务逻辑：**
1. 解析JWT获取用户ID
2. 查询用户信息和统计：
```sql
SELECT u.*, us.*, lc.name as level_name
FROM user u
JOIN user_stats us ON u.id = us.user_id
JOIN user_level_config lc ON u.level = lc.level
WHERE u.id = ?
```
3. 计算距离下一等级的经验值

**返回：**
```json
{
  "code": 200,
  "data": {
    "id": "123",
    "username": "诗友_123",
    "avatar": "https://...",
    "phone": "138****8000",
    "gender": 1,
    "location": "杭州",
    "bio": "热爱古典诗词...",
    "level": 3,
    "levelName": "文采斐然",
    "exp": 450,
    "nextLevelExp": 600,
    "expProgress": 75,
    "joinDate": "2025-01-01T00:00:00Z",
    "stats": {
      "worksCount": 15,
      "postsCount": 30,
      "commentsCount": 100,
      "followersCount": 50,
      "followingCount": 80,
      "likesReceived": 200,
      "totalViews": 5000
    }
  }
}
```

#### 2. 更新个人信息

```
PUT /api/users/me
Authorization: Bearer {token}
```

**入参：**
```json
{
  "username": "诗词爱好者",
  "avatar": "https://oss.../new-avatar.jpg",
  "gender": 1,
  "location": "杭州",
  "bio": "热爱古典诗词，尤其钟情宋词"
}
```

**业务逻辑：**
1. 验证用户登录
2. 校验参数：
   - username: 2-20字符，不能包含特殊字符
   - avatar: 必须是有效的URL
   - bio: 最多200字符
3. 检查昵称是否重复（可选）
4. 更新用户信息：
```sql
UPDATE user
SET username = ?, avatar = ?, gender = ?, location = ?, bio = ?
WHERE id = ?
```

**返回：** 更新后的用户信息

#### 3. 获取我的收藏

```
GET /api/users/me/collections?type=poem&page=1&pageSize=20
Authorization: Bearer {token}
```

**入参：**
- type: poem/post/work (可选，不传返回所有)
- page: 1
- pageSize: 20

**业务逻辑：**
1. 验证用户登录
2. 查询收藏记录：
```sql
SELECT c.*,
  CASE c.target_type
    WHEN 'poem' THEN (SELECT title FROM poem WHERE id = c.target_id)
    WHEN 'post' THEN (SELECT title FROM post WHERE id = c.target_id)
    WHEN 'work' THEN (SELECT title FROM work WHERE id = c.target_id)
  END as target_title
FROM collection c
WHERE c.user_id = ?
AND (c.target_type = ? OR ? IS NULL)
ORDER BY c.created_at DESC
LIMIT ?, ?
```
3. 根据target_type分别JOIN对应的表获取详细信息

**返回：**
```json
{
  "code": 200,
  "data": {
    "collections": [
      {
        "id": 1,
        "targetType": "poem",
        "targetId": 123,
        "target": {
          "id": 123,
          "title": "春晓",
          "author": "孟浩然",
          "dynasty": "唐",
          "content": "...",
          "collectCount": 1000
        },
        "createdAt": "2025-12-20T10:00:00Z"
      }
    ],
    "total": 50
  }
}
```

#### 4. 获取我的帖子

```
GET /api/users/me/posts?page=1&pageSize=20
Authorization: Bearer {token}
```

**业务逻辑：**
1. 查询当前用户发布的所有帖子
2. 按创建时间倒序排列

**返回：** 同论坛帖子列表

#### 5. 获取我的成就

```
GET /api/users/me/achievements
Authorization: Bearer {token}
```

**业务逻辑：**
1. 查询所有成就配置
2. LEFT JOIN 用户成就表，标记已解锁的成就：
```sql
SELECT ac.*, ua.unlocked_at
FROM achievement_config ac
LEFT JOIN user_achievement ua
  ON ac.id = ua.achievement_id AND ua.user_id = ?
ORDER BY ac.type, ac.level
```
3. 统计已解锁数量

**返回：**
```json
{
  "code": 200,
  "data": {
    "achievements": [
      {
        "id": 1,
        "code": "first_work",
        "title": "初试笔锋",
        "description": "发布第一篇作品",
        "icon": "https://...",
        "type": "creation",
        "level": 1,
        "expReward": 10,
        "isUnlocked": true,
        "unlockedAt": "2025-12-15T10:00:00Z"
      },
      {
        "id": 2,
        "code": "work_master_10",
        "title": "笔耕不辍",
        "description": "发布10篇作品",
        "icon": "https://...",
        "type": "creation",
        "level": 2,
        "expReward": 50,
        "isUnlocked": false,
        "progress": 7,
        "target": 10
      }
    ],
    "total": 15,
    "unlockedCount": 8
  }
}
```

---

## 三、核心技术实现方案

### 3.1 诗词数据爬取方案

由于您需要约5000首诗词，推荐以下数据源和爬取方案：

#### 推荐数据源

1. **古诗文网** (gushiwen.cn)
   - 数据完整，包含译文和注释
   - 分类清晰

2. **诗词名句网** (shicimingju.com)
   - 数据量大
   - 格式规范

3. **GitHub开源数据集**
   - chinese-poetry (https://github.com/chinese-poetry/chinese-poetry)
   - 包含唐诗、宋词、元曲等约30万首
   - JSON格式，可直接导入

#### 爬取策略（以古诗文网为例）

```python
import requests
from bs4 import BeautifulSoup
import json
import time

def crawl_poems():
    poems = []
    base_url = "https://www.gushiwen.cn"

    # 爬取分类页
    categories = ['tangshi', 'songci', 'yuanqu']

    for category in categories:
        url = f"{base_url}/{category}/"
        response = requests.get(url, headers={'User-Agent': 'Mozilla/5.0'})
        soup = BeautifulSoup(response.text, 'html.parser')

        # 解析诗词列表
        poem_links = soup.select('.poem-item a')

        for link in poem_links[:100]:  # 每个分类爬100首
            poem_url = base_url + link['href']
            poem_data = parse_poem_detail(poem_url)
            poems.append(poem_data)
            time.sleep(1)  # 避免请求过快

    # 保存为JSON
    with open('poems.json', 'w', encoding='utf-8') as f:
        json.dump(poems, f, ensure_ascii=False, indent=2)

def parse_poem_detail(url):
    response = requests.get(url, headers={'User-Agent': 'Mozilla/5.0'})
    soup = BeautifulSoup(response.text, 'html.parser')

    return {
        'title': soup.select_one('.poem-title').text.strip(),
        'author': soup.select_one('.poem-author').text.strip(),
        'dynasty': extract_dynasty(soup),
        'content': soup.select_one('.poem-content').text.strip(),
        'translation': soup.select_one('.translation').text.strip() if soup.select_one('.translation') else None,
        'annotations': parse_annotations(soup)
    }

# 执行爬取
crawl_poems()
```

#### 数据导入SQL

```sql
-- 从JSON批量导入
LOAD DATA LOCAL INFILE 'poems.json'
INTO TABLE poem
FIELDS TERMINATED BY ','
LINES TERMINATED BY '\n'
(title, author, dynasty, content, category, theme, translation, annotations);
```

或使用Python脚本导入：

```python
import mysql.connector
import json

conn = mysql.connector.connect(
    host='localhost',
    user='root',
    password='password',
    database='poetry_db'
)

with open('poems.json', 'r', encoding='utf-8') as f:
    poems = json.load(f)

cursor = conn.cursor()
for poem in poems:
    cursor.execute("""
        INSERT INTO poem (title, author, dynasty, content, category, theme, translation, annotations)
        VALUES (%s, %s, %s, %s, %s, %s, %s, %s)
    """, (
        poem['title'],
        poem['author'],
        poem['dynasty'],
        poem['content'],
        poem.get('category'),
        poem.get('theme'),
        poem.get('translation'),
        json.dumps(poem.get('annotations'))
    ))

conn.commit()
conn.close()
```

---

### 3.2 WebSocket 实时对战方案

#### Spring Boot + WebSocket 配置

```java
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // 启用简单消息代理
        config.enableSimpleBroker("/topic", "/queue");
        // 设置应用目标前缀
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws")
                .setAllowedOrigins("*")
                .withSockJS();
    }
}
```

#### WebSocket 消息处理

```java
@Controller
public class FlyingFlowerWebSocketController {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    // 玩家加入游戏
    @MessageMapping("/flying-flower/join/{gameId}")
    public void playerJoin(@DestinationVariable Long gameId, Principal principal) {
        // 处理玩家加入逻辑
        String userId = principal.getName();

        // 通知房间内所有人
        messagingTemplate.convertAndSend(
            "/topic/game/" + gameId,
            new GameMessage("PLAYER_JOINED", userId)
        );
    }

    // 玩家出招
    @MessageMapping("/flying-flower/submit/{gameId}")
    public void submitPoem(@DestinationVariable Long gameId,
                          @Payload PoemSubmission submission,
                          Principal principal) {
        // 验证诗句
        ValidationResult result = validatePoem(submission);

        // 广播给房间内所有玩家
        messagingTemplate.convertAndSend(
            "/topic/game/" + gameId,
            new GameMessage("POEM_SUBMITTED", result)
        );
    }
}
```

#### 前端连接示例

```javascript
// 小程序端使用 socket.io 或原生 WebSocket
const socket = new WebSocket('wss://your-domain.com/ws');

socket.onopen = () => {
  // 订阅游戏频道
  socket.send(JSON.stringify({
    action: 'subscribe',
    gameId: 123
  }));
};

socket.onmessage = (event) => {
  const message = JSON.parse(event.data);
  if (message.type === 'POEM_SUBMITTED') {
    // 更新界面显示对手的诗句
    updateGameUI(message.data);
  }
};
```

---

### 3.3 图片上传（阿里云OSS）

#### Spring Boot 集成

```java
@Service
public class OssService {

    @Value("${aliyun.oss.endpoint}")
    private String endpoint;

    @Value("${aliyun.oss.accessKeyId}")
    private String accessKeyId;

    @Value("${aliyun.oss.accessKeySecret}")
    private String accessKeySecret;

    @Value("${aliyun.oss.bucketName}")
    private String bucketName;

    public String uploadImage(MultipartFile file, String folder) throws IOException {
        // 创建OSS客户端
        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);

        try {
            // 生成唯一文件名
            String fileName = folder + "/" + UUID.randomUUID() +
                            getFileExtension(file.getOriginalFilename());

            // 上传文件
            ossClient.putObject(bucketName, fileName, file.getInputStream());

            // 返回文件URL
            return "https://" + bucketName + "." + endpoint + "/" + fileName;

        } finally {
            ossClient.shutdown();
        }
    }

    private String getFileExtension(String filename) {
        return filename.substring(filename.lastIndexOf("."));
    }
}
```

#### 上传接口

```java
@RestController
@RequestMapping("/api/upload")
public class UploadController {

    @Autowired
    private OssService ossService;

    @PostMapping("/image")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        // 验证文件类型
        String contentType = file.getContentType();
        if (!contentType.startsWith("image/")) {
            return Result.error("只能上传图片文件");
        }

        // 验证文件大小（5MB）
        if (file.getSize() > 5 * 1024 * 1024) {
            return Result.error("图片大小不能超过5MB");
        }

        try {
            String url = ossService.uploadImage(file, "images");
            return Result.success(url);
        } catch (IOException e) {
            return Result.error("上传失败：" + e.getMessage());
        }
    }
}
```

---

### 3.4 经验值与等级系统

#### 经验值计算规则

| 操作 | 经验值 |
|------|--------|
| 发布作品 | +10 |
| 发布帖子 | +5 |
| 发表评论 | +2 |
| 获得点赞 | +1 |
| 赢得飞花令 | +15 |
| 每日登录 | +3 |
| 解锁成就 | 根据成就配置 |

#### 自动升级逻辑

```java
@Service
public class LevelService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserLevelConfigMapper levelConfigMapper;

    /**
     * 增加经验值并检查升级
     */
    @Transactional
    public void addExp(Long userId, int exp, String reason) {
        // 1. 更新经验值
        User user = userMapper.selectById(userId);
        int newExp = user.getExp() + exp;

        // 2. 检查是否升级
        UserLevelConfig nextLevel = levelConfigMapper.selectOne(
            new QueryWrapper<UserLevelConfig>()
                .eq("level", user.getLevel() + 1)
        );

        if (nextLevel != null && newExp >= nextLevel.getExpRequired()) {
            // 升级
            user.setLevel(user.getLevel() + 1);
            user.setExp(newExp);
            userMapper.updateById(user);

            // 触发升级事件（通知、成就等）
            eventPublisher.publishEvent(new LevelUpEvent(userId, user.getLevel()));
        } else {
            // 只更新经验值
            user.setExp(newExp);
            userMapper.updateById(user);
        }

        // 3. 记录经验日志
        logExpChange(userId, exp, newExp, reason);
    }
}
```

---

### 3.5 成就系统自动检查

#### 成就检查服务

```java
@Service
public class AchievementService {

    @Autowired
    private UserAchievementMapper achievementMapper;

    @Autowired
    private AchievementConfigMapper configMapper;

    @Autowired
    private LevelService levelService;

    /**
     * 检查并解锁成就
     */
    public void checkAndUnlock(Long userId, String conditionType, int currentValue) {
        // 查询该类型的所有未解锁成就
        List<AchievementConfig> configs = configMapper.selectList(
            new QueryWrapper<AchievementConfig>()
                .eq("condition_type", conditionType)
        );

        for (AchievementConfig config : configs) {
            // 检查是否已解锁
            boolean isUnlocked = achievementMapper.exists(
                new QueryWrapper<UserAchievement>()
                    .eq("user_id", userId)
                    .eq("achievement_id", config.getId())
            );

            if (!isUnlocked && currentValue >= config.getConditionValue()) {
                // 解锁成就
                UserAchievement achievement = new UserAchievement();
                achievement.setUserId(userId);
                achievement.setAchievementId(config.getId());
                achievementMapper.insert(achievement);

                // 奖励经验值
                levelService.addExp(userId, config.getExpReward(),
                    "解锁成就：" + config.getTitle());

                // 推送通知（可选）
                pushAchievementNotification(userId, config);
            }
        }
    }
}
```

#### 在业务操作中触发检查

```java
// 发布作品后
@Transactional
public void publishWork(Work work) {
    // 1. 保存作品
    workMapper.insert(work);

    // 2. 更新统计
    userStatsMapper.incrementWorksCount(work.getUserId());

    // 3. 增加经验值
    levelService.addExp(work.getUserId(), 10, "发布作品");

    // 4. 检查成就
    int worksCount = userStatsMapper.getWorksCount(work.getUserId());
    achievementService.checkAndUnlock(work.getUserId(), "work_count", worksCount);
}
```

---

## 四、Spring Boot 项目结构建议

```
poetry-forum/
├── src/main/java/com/poetry/forum/
│   ├── PoetryForumApplication.java
│   ├── config/                    # 配置类
│   │   ├── WebSocketConfig.java
│   │   ├── SecurityConfig.java
│   │   ├── OssConfig.java
│   │   └── RedisConfig.java
│   ├── controller/               # 控制器
│   │   ├── AuthController.java
│   │   ├── PoemController.java
│   │   ├── PostController.java
│   │   ├── CommentController.java
│   │   ├── WorkController.java
│   │   ├── FlyingFlowerController.java
│   │   ├── UserController.java
│   │   └── UploadController.java
│   ├── service/                  # 服务层
│   │   ├── AuthService.java
│   │   ├── PoemService.java
│   │   ├── PostService.java
│   │   ├── FlyingFlowerService.java
│   │   ├── LevelService.java
│   │   ├── AchievementService.java
│   │   └── OssService.java
│   ├── mapper/                   # MyBatis Mapper
│   │   ├── UserMapper.java
│   │   ├── PoemMapper.java
│   │   └── ...
│   ├── entity/                   # 实体类
│   │   ├── User.java
│   │   ├── Poem.java
│   │   └── ...
│   ├── dto/                      # 数据传输对象
│   │   ├── request/
│   │   └── response/
│   ├── common/                   # 公共类
│   │   ├── Result.java          # 统一返回结果
│   │   ├── PageResult.java      # 分页结果
│   │   └── Constants.java       # 常量
│   ├── security/                 # 安全相关
│   │   ├── JwtUtil.java
│   │   └── JwtAuthenticationFilter.java
│   ├── exception/                # 异常处理
│   │   ├── GlobalExceptionHandler.java
│   │   └── BusinessException.java
│   └── websocket/                # WebSocket
│       └── FlyingFlowerWebSocketController.java
├── src/main/resources/
│   ├── application.yml
│   ├── application-dev.yml
│   ├── application-prod.yml
│   └── mapper/                   # MyBatis XML
└── pom.xml
```

---

## 五、统一返回格式

```java
@Data
public class Result<T> {
    private Integer code;
    private String message;
    private T data;
    private Long timestamp;

    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("success");
        result.setData(data);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }

    public static <T> Result<T> error(String message) {
        Result<T> result = new Result<>();
        result.setCode(500);
        result.setMessage(message);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }
}
```

---

## 六、关键依赖（pom.xml）

```xml
<dependencies>
    <!-- Spring Boot -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>

    <!-- WebSocket -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-websocket</artifactId>
    </dependency>

    <!-- MyBatis Plus -->
    <dependency>
        <groupId>com.baomidou</groupId>
        <artifactId>mybatis-plus-boot-starter</artifactId>
        <version>3.5.3.1</version>
    </dependency>

    <!-- MySQL -->
    <dependency>
        <groupId>mysql</groupId>
        <artifactId>mysql-connector-java</artifactId>
    </dependency>

    <!-- Redis -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-redis</artifactId>
    </dependency>

    <!-- JWT -->
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt</artifactId>
        <version>0.9.1</version>
    </dependency>

    <!-- 阿里云OSS -->
    <dependency>
        <groupId>com.aliyun.oss</groupId>
        <artifactId>aliyun-sdk-oss</artifactId>
        <version>3.15.1</version>
    </dependency>

    <!-- 阿里云短信 -->
    <dependency>
        <groupId>com.aliyun</groupId>
        <artifactId>dysmsapi20170525</artifactId>
        <version>2.0.24</version>
    </dependency>

    <!-- Lombok -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
    </dependency>
</dependencies>
```

---

## 七、配置文件示例（application.yml）

```yaml
spring:
  application:
    name: poetry-forum
  datasource:
    url: jdbc:mysql://localhost:3306/poetry_db?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
    driver-class-name: com.mysql.cj.jdbc.Driver
  redis:
    host: localhost
    port: 6379
    password:
    database: 0

mybatis-plus:
  mapper-locations: classpath:mapper/*.xml
  type-aliases-package: com.poetry.forum.entity
  configuration:
    map-underscore-to-camel-case: true
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl

# JWT配置
jwt:
  secret: your-secret-key-min-256-bits
  expiration: 86400000  # 24小时

# 阿里云OSS配置
aliyun:
  oss:
    endpoint: oss-cn-hangzhou.aliyuncs.com
    accessKeyId: your-access-key-id
    accessKeySecret: your-access-key-secret
    bucketName: poetry-forum
  sms:
    accessKeyId: your-access-key-id
    accessKeySecret: your-access-key-secret
    signName: 雅韵诗社
    templateCode: SMS_123456789

# 微信小程序配置
wechat:
  appId: your-app-id
  appSecret: your-app-secret
```

---

## 八、补充说明

这份完整方案已经涵盖了：

1. ✅ **完整的数据库表结构**（19张表，包含索引和外键）
2. ✅ **所有接口的详细实现逻辑**（入参、业务处理、返回格式）
3. ✅ **诗词数据爬取方案**（含Python代码示例）
4. ✅ **WebSocket实时对战实现**
5. ✅ **阿里云OSS图片上传**
6. ✅ **经验值与等级系统**
7. ✅ **成就系统自动检查**
8. ✅ **项目结构建议**
9. ✅ **核心依赖和配置**