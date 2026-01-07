# 雅韵诗社 - 前端功能梳理文档

> 本文档详细梳理了诗词论坛前端的所有功能模块、数据模型和接口需求，供后端开发参考。

---

## 目录

1. [项目概述](#项目概述)
2. [核心模块](#核心模块)
3. [数据模型](#数据模型)
4. [API 接口规范](#api-接口规范)
5. [功能详细说明](#功能详细说明)

---

## 项目概述

**项目名称**: 雅韵诗社 - 诗词论坛
**技术栈**: Next.js 16 + React 19 + TypeScript + Tailwind CSS + Radix UI
**项目定位**: 古典诗词交流社区，融合诗词欣赏、创作、讨论、游戏等功能

### 核心功能模块

1. **藏经阁** - 诗词库浏览与检索
2. **兰亭** - 论坛讨论区（含飞花令游戏）
3. **笔架山** - 诗词创作工具
4. **我的** - 个人中心

---

## 数据模型

### 1. 用户模块 (User)

```typescript
interface User {
  id: string                    // 用户唯一标识
  name: string                  // 用户昵称
  avatar: string               // 头像URL
  level: string                // 等级（如：初级诗人、中级诗人）
  joinDate: Date               // 加入时间
  stats: {
    worksCount: number         // 作品数量
    followersCount: number     // 粉丝数量
    followingCount: number     // 关注数量
  }
  location?: string            // 地理位置（可选）
}
```

### 2. 诗词模块 (Poem)

```typescript
interface Poem {
  id: number                   // 诗词ID
  title: string               // 标题
  author: string              // 作者
  dynasty: string             // 朝代（唐、宋、元等）
  content: string             // 正文内容
  category: string            // 分类（五言绝句、七言律诗、词等）
  theme: string               // 主题（思乡、写景、抒情等）
  translation?: string        // 译文
  annotations: Array<{         // 注释
    word: string              // 词语
    meaning: string           // 释义
  }>
  tags: string[]              // 标签
}
```

### 3. 帖子模块 (Post)

```typescript
interface Post {
  id: number                  // 帖子ID
  type: 'discussion' | 'appreciation' | 'creation'  // 帖子类型
  title: string              // 标题
  content: string            // 内容
  author: {
    id: string
    name: string
    avatar: string
  }
  tags: string[]             // 标签
  isPinned: boolean          // 是否精华帖
  stats: {
    likes: number            // 点赞数
    comments: number         // 评论数
    views: number            // 浏览数
  }
  createdAt: Date            // 发布时间
  updatedAt: Date            // 更新时间
}
```

### 4. 评论模块 (Comment)

```typescript
interface Comment {
  id: number                  // 评论ID
  postId: number             // 所属帖子ID
  content: string            // 评论内容
  author: {
    id: string
    name: string
    avatar: string
    location?: string        // 地理位置
  }
  replyTo?: {                // 回复信息（可选）
    commentId: number
    authorName: string
  }
  likes: number              // 点赞数
  createdAt: Date            // 评论时间
}
```

### 5. 作品模块 (Work/Creation)

```typescript
interface Work {
  id: number                 // 作品ID
  authorId: string           // 作者ID
  title: string              // 标题
  content: string            // 内容
  cipai?: string             // 词牌名（可选）
  status: 'draft' | 'published'  // 状态
  stats: {
    likes: number
    comments: number
    collects: number
  }
  createdAt: Date
  updatedAt: Date
  publishedAt?: Date
}
```

### 6. 飞花令游戏模块 (FlyingFlowerGame)

```typescript
interface FlyingFlowerGame {
  id: number                 // 游戏ID
  keyword: string            // 关键字
  mode: 'ai' | 'pvp'        // 游戏模式
  players: Array<{           // 玩家
    userId: string
    userName: string
    avatar: string
  }>
  rounds: Array<{            // 回合记录
    roundNumber: number
    playerId: string
    content: string          // 诗句内容
    timestamp: Date
  }>
  status: 'waiting' | 'playing' | 'finished'
  winner?: string            // 获胜者ID
  createdAt: Date
  finishedAt?: Date
}
```

### 7. 关注关系模块 (Follow)

```typescript
interface Follow {
  followerId: string         // 关注者ID
  followingId: string        // 被关注者ID
  createdAt: Date
}
```

### 8. 收藏模块 (Collection)

```typescript
interface Collection {
  id: number
  userId: string             // 用户ID
  targetType: 'poem' | 'post' | 'work'  // 收藏类型
  targetId: number           // 目标ID
  createdAt: Date
}
```

### 9. 成就模块 (Achievement)

```typescript
interface Achievement {
  id: number
  userId: string
  type: string               // 成就类型
  title: string              // 成就标题
  description: string        // 描述
  icon: string               // 图标
  unlockedAt: Date
}
```

---

## API 接口规范

### 认证模块

#### 1. 微信登录
```
POST /api/auth/wechat/login
Request:
{
  code: string              // 微信授权码
}
Response:
{
  token: string             // JWT token
  user: User
}
```

#### 2. 手机号登录
```
POST /api/auth/phone/login
Request:
{
  phone: string             // 手机号
  code: string              // 验证码
}
Response:
{
  token: string
  user: User
}
```

#### 3. 发送验证码
```
POST /api/auth/sms/send
Request:
{
  phone: string
}
Response:
{
  expiresIn: number         // 过期时间（秒）
}
```

#### 4. 退出登录
```
POST /api/auth/logout
Headers: Authorization: Bearer {token}
Response: 200 OK
```

---

### 诗词库模块 (藏经阁)

#### 1. 获取诗词列表
```
GET /api/poems
Query Params:
- page: number (default: 1)
- pageSize: number (default: 20)
- dynasty: string (optional)        // 朝代筛选
- category: string (optional)       // 分类筛选
- theme: string (optional)          // 主题筛选
- search: string (optional)         // 搜索关键词

Response:
{
  poems: Poem[]
  total: number
  page: number
  pageSize: number
}
```

#### 2. 获取诗词详情
```
GET /api/poems/:id
Response: Poem (含 translation, annotations)
```

#### 3. 每日一诗
```
GET /api/poems/daily
Response: Poem
```

#### 4. 搜索诗词
```
GET /api/poems/search
Query Params:
- q: string                       // 搜索关键词
- page: number
- pageSize: number

Response: 同获取列表
```

#### 5. 收藏诗词
```
POST /api/poems/:id/collect
Headers: Authorization: Bearer {token}
Response: 200 OK
```

#### 6. 取消收藏诗词
```
DELETE /api/poems/:id/collect
Headers: Authorization: Bearer {token}
Response: 200 OK
```

#### 7. 朗诵诗词（TTS）
```
GET /api/poems/:id/audio
Response: Audio File
```

---

### 论坛模块 (兰亭)

#### 1. 获取帖子列表
```
GET /api/posts
Query Params:
- page: number
- pageSize: number
- type: string (optional)         // discussion, appreciation, creation
- sort: string (latest, hot, pinned)  // 排序方式
- search: string (optional)

Response:
{
  posts: Post[]
  total: number
  page: number
  pageSize: number
}
```

#### 2. 获取帖子详情
```
GET /api/posts/:id
Response: Post
```

#### 3. 创建帖子
```
POST /api/posts
Headers: Authorization: Bearer {token}
Request:
{
  title: string
  content: string
  type: string
  tags: string[]
}
Response: Post
```

#### 4. 更新帖子
```
PUT /api/posts/:id
Headers: Authorization: Bearer {token}
Request: (同创建)
Response: Post
```

#### 5. 删除帖子
```
DELETE /api/posts/:id
Headers: Authorization: Bearer {token}
Response: 200 OK
```

#### 6. 点赞帖子
```
POST /api/posts/:id/like
Headers: Authorization: Bearer {token}
Response:
{
  liked: boolean
  likesCount: number
}
```

#### 7. 取消点赞帖子
```
DELETE /api/posts/:id/like
Headers: Authorization: Bearer {token}
Response:
{
  liked: boolean
  likesCount: number
}
```

#### 8. 加精/取消加精
```
POST /api/posts/:id/pin
DELETE /api/posts/:id/pin
Headers: Authorization: Bearer {token} (需要管理员权限)
Response: Post
```

#### 9. 分享帖子
```
POST /api/posts/:id/share
Response:
{
  shareUrl: string
  shareImage: string
}
```

---

### 评论模块

#### 1. 获取评论列表
```
GET /api/posts/:postId/comments
Query Params:
- page: number
- pageSize: number

Response:
{
  comments: Comment[]  // 包含 replies
  total: number
}
```

#### 2. 创建评论
```
POST /api/posts/:postId/comments
Headers: Authorization: Bearer {token}
Request:
{
  content: string
  replyTo?: number          // 回复的评论ID（可选）
}
Response: Comment
```

#### 3. 删除评论
```
DELETE /api/comments/:id
Headers: Authorization: Bearer {token}
Response: 200 OK
```

#### 4. 点赞评论
```
POST /api/comments/:id/like
DELETE /api/comments/:id/like
Headers: Authorization: Bearer {token}
Response:
{
  liked: boolean
  likesCount: number
}
```

---

### 创作模块 (笔架山)

#### 1. 获取词牌列表
```
GET /api/cipai
Response:
{
  cipai: Array<{
    name: string
    pattern: string          // 格律模式
    description?: string
  }>
}
```

#### 2. 获取用户作品列表
```
GET /api/works
Headers: Authorization: Bearer {token}
Query Params:
- status: string (draft, published, all)
- page: number
- pageSize: number

Response:
{
  works: Work[]
  total: number
}
```

#### 3. 创建/保存作品
```
POST /api/works
Headers: Authorization: Bearer {token}
Request:
{
  title: string
  content: string
  cipai?: string
  status: 'draft' | 'published'
}
Response: Work
```

#### 4. 更新作品
```
PUT /api/works/:id
Headers: Authorization: Bearer {token}
Request: (同创建)
Response: Work
```

#### 5. 发布作品（从草稿）
```
POST /api/works/:id/publish
Headers: Authorization: Bearer {token}
Response: Work
```

#### 6. 删除作品
```
DELETE /api/works/:id
Headers: Authorization: Bearer {token}
Response: 200 OK
```

#### 7. 获取作品详情
```
GET /api/works/:id
Response: Work
```

#### 8. AI 格律检查
```
POST /api/works/check-meter
Request:
{
  content: string
  cipai?: string
}
Response:
{
  passed: boolean
  suggestions: Array<{
    line: number
    issue: string
    suggestion: string
  }>
}
```

---

### 飞花令游戏模块

#### 1. 创建游戏
```
POST /api/flying-flower/games
Headers: Authorization: Bearer {token}
Request:
{
  keyword: string
  mode: 'ai' | 'pvp'
}
Response: FlyingFlowerGame
```

#### 2. 加入游戏（PVP）
```
POST /api/flying-flower/games/:id/join
Headers: Authorization: Bearer {token}
Response: FlyingFlowerGame
```

#### 3. 提交诗句
```
POST /api/flying-flower/games/:id/submit
Headers: Authorization: Bearer {token}
Request:
{
  content: string
}
Response:
{
  valid: boolean
  game: FlyingFlowerGame
  message?: string
}
```

#### 4. 获取游戏状态
```
GET /api/flying-flower/games/:id
Response: FlyingFlowerGame
```

#### 5. 结束游戏
```
POST /api/flying-flower/games/:id/finish
Headers: Authorization: Bearer {token}
Response: FlyingFlowerGame
```

#### 6. 获取排行榜
```
GET /api/flying-flower/leaderboard
Query Params:
- period: daily, weekly, monthly, all
- limit: number (default: 10)

Response:
{
  rankings: Array<{
    rank: number
    user: {
      id: string
      name: string
      avatar: string
    }
    rounds: number           // 连胜回合数
    wins: number
  }>
}
```

---

### 用户关系模块

#### 1. 关注用户
```
POST /api/users/:userId/follow
Headers: Authorization: Bearer {token}
Response: 200 OK
```

#### 2. 取消关注
```
DELETE /api/users/:userId/follow
Headers: Authorization: Bearer {token}
Response: 200 OK
```

#### 3. 获取关注列表
```
GET /api/users/:userId/following
Query Params:
- page: number
- pageSize: number

Response:
{
  users: User[]
  total: number
}
```

#### 4. 获取粉丝列表
```
GET /api/users/:userId/followers
Query Params:
- page: number
- pageSize: number

Response:
{
  users: User[]
  total: number
}
```

#### 5. 获取推荐诗友
```
GET /api/users/recommendations
Headers: Authorization: Bearer {token}
Response: User[]
```

---

### 个人中心模块

#### 1. 获取个人信息
```
GET /api/users/me
Headers: Authorization: Bearer {token}
Response: User
```

#### 2. 更新个人信息
```
PUT /api/users/me
Headers: Authorization: Bearer {token}
Request:
{
  name?: string
  avatar?: string
  location?: string
  bio?: string
}
Response: User
```

#### 3. 获取我的收藏
```
GET /api/users/me/collections
Headers: Authorization: Bearer {token}
Query Params:
- type: string (poem, post, work)
- page: number
- pageSize: number

Response:
{
  collections: Array<{
    id: number
    targetType: string
    targetId: number
    target: Poem | Post | Work  // 根据类型返回对应对象
    createdAt: Date
  }>
  total: number
}
```

#### 4. 获取我的帖子
```
GET /api/users/me/posts
Headers: Authorization: Bearer {token}
Query Params:
- page: number
- pageSize: number

Response: Post[] (同论坛列表)
```

#### 5. 获取我的成就
```
GET /api/users/me/achievements
Headers: Authorization: Bearer {token}
Response:
{
  achievements: Achievement[]
  total: number
  unlockedCount: number
}
```

---

### AI 助手模块

#### 1. 诗词伴读
```
POST /api/ai/poem-companion
Request:
{
  poemId: number
  question?: string          // 用户问题（可选）
}
Response:
{
  analysis: string           // AI 分析内容
  suggestions?: string[]     // 学习建议
}
```

#### 2. 创作建议
```
POST /api/ai/creative-suggestions
Request:
{
  content: string
  cipai?: string
}
Response:
{
  meter: {                    // 格律检查
    passed: boolean
    issues: Array<{
      line: number
      issue: string
      suggestion: string
    }>
  }
  rhyme?: {                   // 押韵检查
    passed: boolean
    suggestions: string[]
  }
  improvement?: string        // 改进建议
}
```

---

## 功能详细说明

### 1. 藏经阁（诗词库）

**页面路径**: `/` (默认首页)
**组件**: [library.tsx](components/library.tsx)

**核心功能**:
- ✅ 每日一诗展示
- ✅ 诗词列表展示（分页）
- ✅ 多维度筛选：朝代、分类、主题
- ✅ 搜索功能（标题、作者、内容）
- ✅ 诗词详情弹窗
  - 原文展示
  - 译文
  - 注释
  - AI 伴读分析
  - 朗诵功能（TTS）
  - 收藏、分享

**数据需求**:
- 诗词库需要预置大量经典诗词数据
- 建议包含唐诗、宋词、元曲等各朝代作品
- 每首诗需要包含：译文、注释、主题标签

---

### 2. 兰亭（论坛）

**页面路径**: `/` (切换 tab)
**组件**: [forum.tsx](components/forum.tsx)

**核心功能**:
#### 2.1 主题讨论区
- ✅ 帖子列表（支持分页）
- ✅ 帖子类型：
  - **讨论帖**: 诗词相关话题讨论
  - **赏析帖**: 诗词赏析分享
  - **创作帖**: 原创作品展示
- ✅ 精华帖置顶
- ✅ 搜索功能
- ✅ 发布新帖（需登录）
- ✅ 帖子详情
  - 查看全文
  - 评论/回复
  - 点赞
  - 分享
  - 收藏

#### 2.2 飞花令广场
- ✅ 游戏介绍
- ✅ 今日排行榜
- ✅ 开始游戏入口

**游戏流程**:
1. 选择关键字（月、春、花、风等）
2. 选择模式：
   - **人机对战**: 与 AI 对诗
   - **匹配诗友**: 在线多人对战
3. 轮流出句（诗句需含关键字）
4. 系统验证诗句有效性
5. 分出胜负，记录回合数

#### 2.3 诗友会
- ✅ 推荐诗友列表
- ✅ 关注功能

---

### 3. 笔架山（创作）

**页面路径**: `/` (切换 tab)
**组件**: [creation.tsx](components/creation.tsx)

**核心功能**:
- ✅ 创作表单
  - 标题输入
  - 正文编辑器（带格律线辅助）
  - 词牌名选择（可选）
  - 格律参考提示
- ✅ AI 格律助手
  - 平仄检查
  - 押韵检查
  - 改进建议
- ✅ 保存草稿
- ✅ 发布作品
- ✅ 我的作品列表
  - 查看、编辑草稿
  - 查看已发布作品数据

**创作辅助**:
- 常见词牌名格律参考：
  - 水调歌头
  - 念奴娇
  - 满江红
  - 等...

---

### 4. 我的（个人中心）

**页面路径**: `/` (切换 tab)
**组件**: [profile.tsx](components/profile.tsx)

**核心功能**:
#### 4.1 个人信息卡
- ✅ 头像、昵称
- ✅ 等级徽章
- ✅ 加入时长
- ✅ 统计数据：
  - 作品数
  - 关注数
  - 粉丝数

#### 4.2 功能菜单
- ✅ 我的作品
- ✅ 我的收藏
- ✅ 我的帖子
- ✅ 我的关注
- ✅ 我的成就

---

### 5. 全局搜索

**组件**: [header.tsx](components/header.tsx)

**核心功能**:
- ✅ 搜索诗词（跳转藏经阁）
- ✅ 搜索帖子（跳转兰亭）
- ✅ 热门搜索推荐
- ✅ 搜索历史（建议功能）

---

### 6. 认证登录

**组件**: [login-dialog.tsx](components/login-dialog.tsx)

**登录方式**:
1. **微信一键登录**
   - 微信授权
   - 自动创建/绑定账号

2. **手机号登录**
   - 短信验证码
   - 支持注册/登录

**权限控制**:
- 未登录用户可浏览内容
- 以下功能需要登录：
  - 发布帖/评论
  - 点赞/收藏
  - 创作作品
  - 关注用户
  - 参与飞花令

---

## 技术要点

### 前端状态管理

当前使用 React Hooks 进行状态管理：
- `useState`: 组件本地状态
- `useEffect`: 副作用处理
- `useMemo`: 性能优化

**待补充**: 当需要全局状态时，建议使用：
- Context API
- Zustand
- React Query

### API 请求

**建议使用**:
```typescript
// 使用 fetch 或 axios 封装
const apiClient = {
  get: (url: string, params?: object) => Promise<T>,
  post: (url: string, data?: object) => Promise<T>,
  put: (url: string, data?: object) => Promise<T>,
  delete: (url: string) => Promise<T>,
}
```

### 认证机制

- JWT Token 存储在 localStorage
- 每次 API 请求携带 Token: `Authorization: Bearer {token}`
- Token 过期自动跳转登录

### 图片上传

**需要支持**:
- 用户头像上传
- 评论图片上传
- 建议限制大小和格式

---

## 后端开发建议

### 1. 数据库设计

**建议使用**:
- PostgreSQL / MySQL（关系型）
- MongoDB（文档型，适合诗词内容）

**核心表**:
- users
- poems
- posts
- comments
- works
- flying_flower_games
- follows
- collections
- achievements

### 2. 认证服务

- JWT 认证
- 微信 OAuth 2.0
- 短信验证码（阿里云/腾讯云）

### 3. 搜索服务

**建议**:
- Elasticsearch（全文搜索）
- 或使用数据库模糊搜索（初期）

### 4. AI 功能

**可接入**:
- OpenAI API
- 百度文心一言
- 阿里通义千问

**应用场景**:
- 诗词伴读分析
- 格律检查
- 飞花令 AI 对战
- 创作建议

### 5. 实时功能（可选）

**飞花令 PVP 模式**:
- WebSocket（Socket.io）
- 房间管理
- 实时对诗

### 6. 缓存策略

- Redis 缓存热点数据
- 每日一诗
- 排行榜
- 用户会话

---

## 开发优先级

### P0（核心功能）
1. ✅ 用户认证登录
2. ✅ 诗词库 CRUD
3. ✅ 论坛帖子 CRUD
4. ✅ 评论系统
5. ✅ 创作保存/发布

### P1（增强功能）
1. ✅ 飞花令游戏
2. ✅ 关注/粉丝系统
3. ✅ 收藏功能
4. ✅ 排行榜
5. ✅ AI 格律检查

### P2（优化功能）
1. ⏳ 全文搜索
2. ⏳ AI 伴读
3. ⏳ 成就系统
4. ⏳ 消息通知
5. ⏳ 数据统计

---

## 附录

### 前端组件清单

| 组件 | 路径 | 功能说明 |
|------|------|----------|
| Library | [components/library.tsx](components/library.tsx) | 藏经阁主页 |
| Forum | [components/forum.tsx](components/forum.tsx) | 论坛主页 |
| Creation | [components/creation.tsx](components/creation.tsx) | 创作页 |
| Profile | [components/profile.tsx](components/profile.tsx) | 个人中心 |
| Header | [components/header.tsx](components/header.tsx) | 顶部导航 |
| Navigation | [components/navigation.tsx](components/navigation.tsx) | 底部/侧边导航 |
| LoginDialog | [components/login-dialog.tsx](components/login-dialog.tsx) | 登录弹窗 |
| PoemDetail | [components/poem-detail.tsx](components/poem-detail.tsx) | 诗词详情弹窗 |
| PostDetail | [components/post-detail.tsx](components/post-detail.tsx) | 帖子详情弹窗 |
| FlyingFlowerGame | [components/flying-flower-game.tsx](components/flying-flower-game.tsx) | 飞花令游戏弹窗 |

### Mock 数据位置

- 诗词数据: [components/library.tsx:11-39](components/library.tsx#L11-L39)
- 帖子数据: [components/forum.tsx:12-35](components/forum.tsx#L12-L35)
- 评论数据: [components/post-detail.tsx:25-71](components/post-detail.tsx#L25-L71)

---

## 联系方式

如有疑问或需要进一步说明，请随时沟通。

**文档生成时间**: 2025-12-26
**文档版本**: v1.0
