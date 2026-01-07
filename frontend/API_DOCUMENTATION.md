# 诗词赏析平台 REST API 接口文档

## 基础信息

- **基础URL**: `http://localhost:8080/api`
- **接口前缀**: `/api`
- **认证方式**: JWT Token (Header: `Authorization: Bearer {token}`)
- **返回格式**: JSON
- **字符编码**: UTF-8

## 统一响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

- `code`: 状态码 (200-成功, 500-失败, 401-未授权)
- `message`: 响应消息
- `data`: 响应数据

---

## 模块索引

1. [测试模块](#测试模块)
2. [认证模块](#认证模块)
3. [短信模块](#短信模块)
4. [诗词模块](#诗词模块)
5. [搜索模块](#搜索模块)
6. [帖子模块](#帖子模块)
7. [评论模块](#评论模块)
8. [点赞模块](#点赞模块)
9. [作品模块](#作品模块)
10. [词牌模块](#词牌模块)
11. [飞花令游戏模块](#飞花令游戏模块)
12. [用户模块](#用户模块)
13. [连续登录模块](#连续登录模块)
14. [成就模块](#成就模块)
15. [用户关注模块](#用户关注模块)
16. [黑名单模块](#黑名单模块)
17. [用户推荐模块](#用户推荐模块)
18. [通知模块](#通知模块)
19. [管理员模块](#管理员模块)
20. [系统配置模块](#系统配置模块)
21. [举报模块](#举报模块)

---

## 测试模块

### 健康检查
- **路径**: `/test/health`
- **方法**: `GET`
- **描述**: 验证服务是否正常运行
- **认证**: 不需要
- **请求参数**: 无
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "status": "UP",
    "service": "poetry-forum",
    "time": "2025-12-31T16:16:28",
    "message": "诗词赏析平台运行正常"
  }
}
```

### 测试接口
- **路径**: `/test/hello`
- **方法**: `GET`
- **描述**: 测试接口，返回欢迎信息
- **认证**: 不需要
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": "欢迎使用诗词赏析平台!"
}
```

### 系统信息
- **路径**: `/test/info`
- **方法**: `GET`
- **描述**: 获取系统基本信息
- **认证**: 不需要
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "projectName": "诗词赏析平台",
    "version": "1.0.0",
    "author": "Poetry Forum Team",
    "javaVersion": "1.8.0_281",
    "osName": "Windows 10",
    "osVersion": "10.0"
  }
}
```

---

## 认证模块

### 手机号登录
- **路径**: `/auth/phone/login`
- **方法**: `POST`
- **描述**: 使用手机号和验证码登录
- **认证**: 不需要
- **请求参数**:
```json
{
  "phone": "13800138000",
  "code": "123456"
}
```
- **返回示例**:
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "userId": 1,
    "username": "诗友001",
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "isNewUser": false
  }
}
```

### 刷新Token
- **路径**: `/auth/refresh`
- **方法**: `POST`
- **描述**: 使用刷新令牌获取新的访问令牌
- **认证**: 不需要（使用Refresh-Token Header）
- **请求头**: `Refresh-Token: {refreshToken}`
- **返回示例**:
```json
{
  "code": 200,
  "message": "刷新成功",
  "data": {
    "userId": 1,
    "username": "诗友001",
    "token": "新的访问令牌",
    "refreshToken": "新的刷新令牌"
  }
}
```

### 退出登录
- **路径**: `/auth/logout`
- **方法**: `POST`
- **描述**: 退出登录并清除Token
- **认证**: 需要
- **返回示例**:
```json
{
  "code": 200,
  "message": "退出成功",
  "data": null
}
```

---

## 短信模块

### 发送验证码
- **路径**: `/auth/sms/send`
- **方法**: `POST`
- **描述**: 发送短信验证码
- **认证**: 不需要
- **请求参数**:
```json
{
  "phone": "13800138000",
  "type": "login"
}
```
- **type类型**: `login`(登录) | `bind`(绑定手机)
- **返回示例**:
```json
{
  "code": 200,
  "message": "验证码已发送",
  "data": null
}
```

---

## 诗词模块

### 获取诗词列表
- **路径**: `/poems`
- **方法**: `GET`
- **描述**: 分页获取诗词列表，支持按作者、朝代、标题、分类筛选
- **认证**: 不需要
- **请求参数**:
  - `page`: 页码 (默认1)
  - `pageSize`: 每页大小 (默认20)
  - `author`: 作者名 (可选)
  - `dynasty`: 朝代 (可选)
  - `title`: 标题关键词 (可选)
  - `category`: 分类 (可选)
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [
      {
        "id": 1,
        "title": "静夜思",
        "author": "李白",
        "dynasty": "唐代",
        "content": "床前明月光，疑是地上霜。举头望明月，低头思故乡。",
        "category": "五言绝句"
      }
    ],
    "total": 100,
    "current": 1,
    "size": 20
  }
}
```

### 获取诗词详情
- **路径**: `/poems/{id}`
- **方法**: `GET`
- **描述**: 获取指定诗词的详细信息
- **认证**: 不需要
- **路径参数**: `id` - 诗词ID
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "title": "静夜思",
    "author": "李白",
    "dynasty": "唐代",
    "content": "床前明月光，疑是地上霜。举头望明月，低头思故乡。",
    "category": "五言绝句",
    "viewCount": 1523,
    "collected": false
  }
}
```

### 获取每日一诗
- **路径**: `/poems/daily`
- **方法**: `GET`
- **描述**: 获取今日推荐的诗词
- **认证**: 不需要
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "poem": {
      "id": 88,
      "title": "登鹳雀楼",
      "author": "王之涣",
      "dynasty": "唐代",
      "content": "白日依山尽，黄河入海流。欲穷千里目，更上一层楼。"
    },
    "date": "2025-12-31"
  }
}
```

### 收藏诗词
- **路径**: `/poems/{id}/collect`
- **方法**: `POST`
- **描述**: 收藏指定诗词
- **认证**: 需要
- **路径参数**: `id` - 诗词ID
- **返回示例**:
```json
{
  "code": 200,
  "message": "收藏成功",
  "data": null
}
```

### 取消收藏诗词
- **路径**: `/poems/{id}/collect`
- **方法**: `DELETE`
- **描述**: 取消收藏指定诗词
- **认证**: 需要
- **路径参数**: `id` - 诗词ID
- **返回示例**:
```json
{
  "code": 200,
  "message": "取消收藏成功",
  "data": null
}
```

---

## 搜索模块

### 搜索诗词
- **路径**: `/search/poems`
- **方法**: `GET`
- **描述**: 根据关键词搜索诗词
- **认证**: 不需要
- **请求参数**:
  - `q`: 搜索关键词 (必需)
  - `page`: 页码 (默认1)
  - `pageSize`: 每页大小 (默认20)
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [
      {
        "id": 1,
        "title": "静夜思",
        "author": "李白",
        "content": "床前明月光..."
      }
    ],
    "total": 50,
    "current": 1
  }
}
```

---

## 帖子模块

### 创建帖子
- **路径**: `/posts`
- **方法**: `POST`
- **描述**: 创建新帖子
- **认证**: 需要
- **请求参数**:
```json
{
  "type": "discussion",
  "title": "帖子标题",
  "content": "帖子内容",
  "images": ["图片URL1", "图片URL2"],
  "tags": ["标签1", "标签2"],
  "isPublic": true
}
```
- **type类型**: `discussion`(讨论) | `appreciation`(赏析) | `creation`(创作)
- **返回示例**:
```json
{
  "code": 200,
  "message": "发布成功",
  "data": {
    "id": 1,
    "title": "帖子标题",
    "content": "帖子内容",
    "author": {
      "id": 1,
      "username": "诗友001",
      "avatar": "头像URL"
    },
    "createdAt": "2025-12-31T16:20:00"
  }
}
```

### 更新帖子
- **路径**: `/posts/{id}`
- **方法**: `PUT`
- **描述**: 更新帖子内容（仅作者可操作）
- **认证**: 需要
- **路径参数**: `id` - 帖子ID
- **请求参数**: 同创建帖子
- **返回示例**: 同创建帖子

### 删除帖子
- **路径**: `/posts/{id}`
- **方法**: `DELETE`
- **描述**: 删除帖子（仅作者可操作）
- **认证**: 需要
- **路径参数**: `id` - 帖子ID
- **返回示例**:
```json
{
  "code": 200,
  "message": "删除成功",
  "data": null
}
```

### 获取帖子详情
- **路径**: `/posts/{id}`
- **方法**: `GET`
- **描述**: 获取帖子详细信息
- **认证**: 不需要
- **路径参数**: `id` - 帖子ID
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "type": "discussion",
    "title": "帖子标题",
    "content": "帖子内容",
    "author": {
      "id": 1,
      "username": "诗友001",
      "avatar": "头像URL"
    },
    "tags": ["标签1", "标签2"],
    "likeCount": 10,
    "commentCount": 5,
    "viewCount": 100,
    "createdAt": "2025-12-31T16:20:00"
  }
}
```

### 获取帖子列表
- **路径**: `/posts`
- **方法**: `GET`
- **描述**: 分页获取帖子列表，支持筛选
- **认证**: 不需要
- **请求参数**:
  - `page`: 页码 (默认1)
  - `pageSize`: 每页大小 (默认20)
  - `type`: 帖子类型 (可选)
  - `userId`: 作者ID (可选)
  - `tag`: 标签 (可选)
  - `sort`: 排序方式 (latest|hot) (默认latest)
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [帖子对象数组],
    "total": 100,
    "current": 1,
    "size": 20
  }
}
```

---

## 评论模块

### 创建评论
- **路径**: `/posts/{postId}/comments`
- **方法**: `POST`
- **描述**: 对帖子发表评论
- **认证**: 需要
- **路径参数**: `postId` - 帖子ID
- **请求参数**:
```json
{
  "content": "评论内容",
  "parentId": 0
}
```
- **parentId**: 父评论ID（回复评论时使用，为0表示一级评论）
- **返回示例**:
```json
{
  "code": 200,
  "message": "评论成功",
  "data": {
    "id": 1,
    "content": "评论内容",
    "author": {
      "id": 1,
      "username": "诗友001",
      "avatar": "头像URL"
    },
    "likeCount": 0,
    "createdAt": "2025-12-31T16:25:00"
  }
}
```

### 删除评论
- **路径**: `/comments/{id}`
- **方法**: `DELETE`
- **描述**: 删除评论（仅作者可操作）
- **认证**: 需要
- **路径参数**: `id` - 评论ID
- **返回示例**:
```json
{
  "code": 200,
  "message": "删除成功",
  "data": null
}
```

### 获取帖子评论列表
- **路径**: `/posts/{postId}/comments`
- **方法**: `GET`
- **描述**: 获取指定帖子的所有评论
- **认证**: 不需要
- **路径参数**: `postId` - 帖子ID
- **请求参数**:
  - `page`: 页码 (默认1)
  - `pageSize`: 每页大小 (默认20)
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [评论对象数组],
    "total": 50,
    "current": 1
  }
}
```

---

## 点赞模块

### 点赞帖子
- **路径**: `/posts/{id}/like`
- **方法**: `POST`
- **描述**: 点赞指定帖子
- **认证**: 需要
- **路径参数**: `id` - 帖子ID
- **返回示例**:
```json
{
  "code": 200,
  "message": "点赞成功",
  "data": null
}
```

### 取消点赞帖子
- **路径**: `/posts/{id}/like`
- **方法**: `DELETE`
- **描述**: 取消点赞帖子
- **认证**: 需要
- **路径参数**: `id` - 帖子ID
- **返回示例**:
```json
{
  "code": 200,
  "message": "取消点赞成功",
  "data": null
}
```

### 点赞评论
- **路径**: `/comments/{id}/like`
- **方法**: `POST`
- **描述**: 点赞指定评论
- **认证**: 需要
- **路径参数**: `id` - 评论ID
- **返回示例**: 同点赞帖子

### 取消点赞评论
- **路径**: `/comments/{id}/like`
- **方法**: `DELETE`
- **描述**: 取消点赞评论
- **认证**: 需要
- **路径参数**: `id` - 评论ID
- **返回示例**: 同取消点赞帖子

---

## 作品模块

### 创建作品
- **路径**: `/works`
- **方法**: `POST`
- **描述**: 创建新的诗词作品
- **认证**: 需要
- **请求参数**:
```json
{
  "title": "作品标题",
  "content": "作品内容",
  "cipai": "水调歌头",
  "status": "published"
}
```
- **cipai**: 词牌名（可选，字符串）
- **status**: 状态（可选，"draft"草稿/"published"发布，默认"draft"）
- **返回示例**:
```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": 1,
    "title": "作品标题",
    "content": "作品内容",
    "cipai": "水调歌头",
    "category": "词",
    "status": "published",
    "author": {
      "id": 1,
      "username": "诗友001",
      "avatar": null,
      "level": 1
    },
    "likeCount": 0,
    "commentCount": 0,
    "collectCount": 0,
    "viewCount": 0,
    "isLiked": false,
    "isCollected": false,
    "createdAt": "2025-12-31T16:30:00",
    "publishedAt": "2025-12-31T16:30:00",
    "updatedAt": "2025-12-31T16:30:00"
  }
}
```

### 更新作品
- **路径**: `/works/{id}`
- **方法**: `PUT`
- **描述**: 更新作品信息（仅作者可操作）
- **认证**: 需要
- **路径参数**: `id` - 作品ID
- **请求参数**: 同创建作品
- **返回示例**: 同创建作品

### 删除作品
- **路径**: `/works/{id}`
- **方法**: `DELETE`
- **描述**: 删除作品（仅作者可操作）
- **认证**: 需要
- **路径参数**: `id` - 作品ID
- **返回示例**:
```json
{
  "code": 200,
  "message": "删除成功",
  "data": null
}
```

### 发布草稿
- **路径**: `/works/{id}/publish`
- **方法**: `POST`
- **描述**: 将草稿发布为公开作品
- **认证**: 需要
- **路径参数**: `id` - 作品ID
- **返回示例**:
```json
{
  "code": 200,
  "message": "发布成功",
  "data": 作品对象
}
```

### 获取作品详情
- **路径**: `/works/{id}`
- **方法**: `GET`
- **描述**: 获取作品详细信息
- **认证**: 不需要
- **路径参数**: `id` - 作品ID
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "title": "作品标题",
    "content": "作品内容",
    "cipai": "水调歌头",
    "category": "词",
    "status": "published",
    "author": {
      "id": 1,
      "username": "诗友001",
      "avatar": null,
      "level": 1
    },
    "likeCount": 10,
    "commentCount": 5,
    "collectCount": 5,
    "viewCount": 100,
    "isLiked": false,
    "isCollected": false,
    "createdAt": "2025-12-31T16:30:00",
    "publishedAt": "2025-12-31T16:30:00",
    "updatedAt": "2025-12-31T16:30:00"
  }
}
```

### 获取我的作品列表
- **路径**: `/works`
- **方法**: `GET`
- **描述**: 获取当前用户的作品列表
- **认证**: 需要
- **请求参数**:
  - `status`: 状态筛选 (draft|published|all) (默认all)
  - `page`: 页码 (默认1)
  - `pageSize`: 每页大小 (默认20)
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [作品对象数组],
    "total": 30,
    "current": 1
  }
}
```

### 获取指定用户作品列表
- **路径**: `/works/user/{userId}`
- **方法**: `GET`
- **描述**: 获取指定用户的公开作品列表
- **认证**: 不需要
- **路径参数**: `userId` - 用户ID
- **请求参数**:
  - `page`: 页码
  - `pageSize`: 每页大小
- **返回示例**: 同获取我的作品列表

### 获取公开作品列表
- **路径**: `/works/public`
- **方法**: `GET`
- **描述**: 获取所有公开作品列表
- **认证**: 不需要
- **请求参数**:
  - `page`: 页码
  - `pageSize`: 每页大小
- **返回示例**: 同获取我的作品列表

### 点赞作品
- **路径**: `/works/{id}/like`
- **方法**: `POST`
- **描述**: 点赞作品
- **认证**: 需要
- **路径参数**: `id` - 作品ID
- **返回示例**: 同点赞帖子

### 取消点赞作品
- **路径**: `/works/{id}/like`
- **方法**: `DELETE`
- **描述**: 取消点赞作品
- **认证**: 需要
- **路径参数**: `id` - 作品ID
- **返回示例**: 同取消点赞帖子

### 收藏作品
- **路径**: `/works/{id}/collect`
- **方法**: `POST`
- **描述**: 收藏作品
- **认证**: 需要
- **路径参数**: `id` - 作品ID
- **返回示例**: 同收藏诗词

### 取消收藏作品
- **路径**: `/works/{id}/collect`
- **方法**: `DELETE`
- **描述**: 取消收藏作品
- **认证**: 需要
- **路径参数**: `id` - 作品ID
- **返回示例**: 同取消收藏诗词

---

## 词牌模块

### 获取所有词牌
- **路径**: `/cipai/list`
- **方法**: `GET`
- **描述**: 获取所有词牌列表
- **认证**: 不需要
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "name": "水调歌头",
      "description": "词牌名",
      "pattern": "词牌格律"
    }
  ]
}
```

### 获取词牌详情
- **路径**: `/cipai/{id}`
- **方法**: `GET`
- **描述**: 获取指定词牌的详细信息
- **认证**: 不需要
- **路径参数**: `id` - 词牌ID
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "name": "水调歌头",
    "description": "词牌说明",
    "pattern": "格律说明",
    "examples": ["示例作品1", "示例作品2"]
  }
}
```

### 搜索词牌
- **路径**: `/cipai/search`
- **方法**: `GET`
- **描述**: 根据关键词搜索词牌
- **认证**: 不需要
- **请求参数**:
  - `q`: 搜索关键词
- **返回示例**: 同获取所有词牌

---

## 飞花令游戏模块

### 创建游戏
- **路径**: `/flying-flower/games`
- **方法**: `POST`
- **描述**: 创建新的飞花令游戏
- **认证**: 需要
- **请求参数**:
```json
{
  "mode": "ai",
  "keyword": "月"
}
```
- **mode**: `ai`(人机对战) | `pvp`(玩家对战)
- **返回示例**:
```json
{
  "code": 200,
  "message": "游戏创建成功",
  "data": {
    "id": 1,
    "mode": "ai",
    "keyword": "月",
    "roomCode": "AB12",
    "status": "waiting",
    "createdAt": "2025-12-31T16:35:00"
  }
}
```

### 通过房间号加入游戏
- **路径**: `/flying-flower/games/join-by-code`
- **方法**: `POST`
- **描述**: 使用房间号加入游戏
- **认证**: 需要
- **请求参数**:
```json
{
  "roomCode": "AB12"
}
```
- **返回示例**:
```json
{
  "code": 200,
  "message": "加入成功",
  "data": 游戏对象
}
```

### 获取游戏详情
- **路径**: `/flying-flower/games/{id}`
- **方法**: `GET`
- **描述**: 获取游戏详细信息
- **认证**: 需要
- **路径参数**: `id` - 游戏ID
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "mode": "pvp",
    "keyword": "月",
    "status": "playing",
    "players": [
      {
        "id": 1,
        "username": "玩家1",
        "avatar": "头像URL"
      },
      {
        "id": 2,
        "username": "玩家2",
        "avatar": "头像URL"
      }
    ],
    "currentRound": 3,
    "currentPlayerId": 1
  }
}
```

### 提交诗句
- **路径**: `/flying-flower/games/{id}/submit`
- **方法**: `POST`
- **描述**: 在游戏中提交诗句
- **认证**: 需要
- **路径参数**: `id` - 游戏ID
- **请求参数**:
```json
{
  "poem": "床前明月光"
}
```
- **返回示例**:
```json
{
  "code": 200,
  "message": "提交成功",
  "data": {
    "roundNumber": 3,
    "player": {
      "id": 1,
      "username": "玩家1"
    },
    "poem": "床前明月光",
    "isValid": true,
    "submittedAt": "2025-12-31T16:40:00"
  }
}
```

### 获取当前回合信息
- **路径**: `/flying-flower/games/{id}/current-round`
- **方法**: `GET`
- **描述**: 获取游戏当前回合的详细信息
- **认证**: 需要
- **路径参数**: `id` - 游戏ID
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "roundNumber": 3,
    "currentPlayerId": 1,
    "submissions": [
      {
        "player": {
          "id": 1,
          "username": "玩家1"
        },
        "poem": "床前明月光",
        "submittedAt": "2025-12-31T16:40:00"
      }
    ]
  }
}
```

### 获取排行榜
- **路径**: `/flying-flower/games/leaderboard`
- **方法**: `GET`
- **描述**: 获取飞花令游戏排行榜
- **认证**: 不需要
- **请求参数**:
  - `period`: 时间段 (all|week|month) (默认all)
  - `limit`: 限制数量 (默认10)
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "rank": 1,
      "user": {
        "id": 1,
        "username": "诗仙李白",
        "avatar": "头像URL"
      },
      "score": 1500,
      "winCount": 50,
      "gameCount": 60
    }
  ]
}
```

### 获取我的排名
- **路径**: `/flying-flower/games/leaderboard/my-ranking`
- **方法**: `GET`
- **描述**: 获取当前用户在排行榜中的排名
- **认证**: 需要
- **请求参数**:
  - `period`: 时间段 (all|week|month) (默认all)
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "rank": 25,
    "score": 800,
    "winCount": 20,
    "gameCount": 30
  }
}
```

### 获取我的游戏统计
- **路径**: `/flying-flower/games/stats/my`
- **方法**: `GET`
- **描述**: 获取当前用户的游戏统计信息
- **认证**: 需要
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "totalGames": 50,
    "winCount": 30,
    "loseCount": 20,
    "winRate": 0.6,
    "totalScore": 1200,
    "avgScore": 24
  }
}
```

### 获取全局游戏统计
- **路径**: `/flying-flower/games/stats/global`
- **方法**: `GET`
- **描述**: 获取全局游戏统计信息
- **认证**: 不需要
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "totalGames": 10000,
    "totalPlayers": 5000,
    "todayGames": 200,
    "activePlayers": 300
  }
}
```

---

## 用户模块

### 获取当前用户信息
- **路径**: `/users/me`
- **方法**: `GET`
- **描述**: 获取当前登录用户的详细信息
- **认证**: 需要
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "phone": "13800138000",
    "username": "诗友001",
    "nickname": "李白",
    "avatar": "头像URL",
    "bio": "个人简介",
    "gender": "male",
    "birthday": "1990-01-01",
    "level": 5,
    "exp": 2500,
    "followerCount": 100,
    "followingCount": 50,
    "createdAt": "2025-01-01T00:00:00"
  }
}
```

### 更新当前用户信息
- **路径**: `/users/me`
- **方法**: `PUT`
- **描述**: 更新当前用户的信息
- **认证**: 需要
- **请求参数**:
```json
{
  "nickname": "新昵称",
  "avatar": "新头像URL",
  "bio": "新的个人简介",
  "gender": "female",
  "birthday": "1995-05-20"
}
```
- **返回示例**:
```json
{
  "code": 200,
  "message": "更新成功",
  "data": null
}
```

### 获取指定用户信息
- **路径**: `/users/{id}`
- **方法**: `GET`
- **描述**: 获取指定用户的公开信息
- **认证**: 不需要
- **路径参数**: `id` - 用户ID
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "username": "诗友001",
    "nickname": "李白",
    "avatar": "头像URL",
    "bio": "个人简介",
    "level": 5,
    "followerCount": 100,
    "followingCount": 50,
    "isFollowing": false
  }
}
```

### 获取我的收藏列表
- **路径**: `/users/me/collections`
- **方法**: `GET`
- **描述**: 获取当前用户收藏的诗词列表
- **认证**: 需要
- **请求参数**:
  - `page`: 页码 (默认1)
  - `pageSize`: 每页大小 (默认20)
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [诗词对象数组],
    "total": 50,
    "current": 1
  }
}
```

---

## 连续登录模块

### 记录登录
- **路径**: `/login-streak/record`
- **方法**: `POST`
- **描述**: 记录用户登录（通常在登录成功后自动调用）
- **认证**: 需要
- **返回示例**:
```json
{
  "code": 200,
  "message": "登录记录成功",
  "data": {
    "currentStreak": 5,
    "longestStreak": 10,
    "totalLoginDays": 30,
    "lastLoginDate": "2025-12-31",
    "canClaimReward": true
  }
}
```

### 获取连续登录信息
- **路径**: `/login-streak`
- **方法**: `GET`
- **描述**: 获取当前用户的连续登录信息
- **认证**: 需要
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "currentStreak": 5,
    "longestStreak": 10,
    "totalLoginDays": 30,
    "lastLoginDate": "2025-12-31",
    "loginHistory": [
      "2025-12-27",
      "2025-12-28",
      "2025-12-29",
      "2025-12-30",
      "2025-12-31"
    ]
  }
}
```

---

## 成就模块

### 获取我的成就列表
- **路径**: `/achievements/my`
- **方法**: `GET`
- **描述**: 获取当前用户已获得的成就
- **认证**: 需要
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "name": "初入诗坛",
      "description": "完成第一次登录",
      "icon": "图标URL",
      "achievedAt": "2025-12-31T10:00:00"
    }
  ]
}
```

### 获取所有成就配置
- **路径**: `/achievements`
- **方法**: `GET`
- **描述**: 获取系统中所有成就的配置信息
- **认证**: 不需要
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "name": "初入诗坛",
      "description": "完成第一次登录",
      "type": "ACTIVITY",
      "icon": "图标URL",
      "rewardExp": 10
    }
  ]
}
```

### 检查成就
- **路径**: `/achievements/check`
- **方法**: `POST`
- **描述**: 检查并解锁新成就
- **认证**: 需要
- **请求参数**:
```json
{
  "type": "CREATION"
}
```
- **type**: 成就类型 (CREATION|SOCIAL|GAME|ACTIVITY)
- **返回示例**:
```json
{
  "code": 200,
  "message": "检查完成",
  "data": {
    "newlyUnlocked": [
      {
        "id": 5,
        "name": "创作达人",
        "description": "发布10个作品"
      }
    ],
    "totalUnlocked": 15
  }
}
```

---

## 用户关注模块

### 关注用户
- **路径**: `/users/{userId}/follow`
- **方法**: `POST`
- **描述**: 关注指定用户
- **认证**: 需要
- **路径参数**: `userId` - 被关注用户的ID
- **返回示例**:
```json
{
  "code": 200,
  "message": "关注成功",
  "data": null
}
```

### 取消关注用户
- **路径**: `/users/{userId}/follow`
- **方法**: `DELETE`
- **描述**: 取消关注指定用户
- **认证**: 需要
- **路径参数**: `userId` - 被取消关注用户的ID
- **返回示例**:
```json
{
  "code": 200,
  "message": "取消关注成功",
  "data": null
}
```

### 检查关注状态
- **路径**: `/users/{userId}/follow/check`
- **方法**: `GET`
- **描述**: 检查当前用户是否关注了指定用户
- **认证**: 需要
- **路径参数**: `userId` - 用户ID
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": true
}
```

### 获取关注列表
- **路径**: `/users/following`
- **方法**: `GET`
- **描述**: 获取当前用户的关注列表
- **认证**: 需要
- **请求参数**:
  - `page`: 页码
  - `size`: 每页大小
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [用户对象数组],
    "total": 50,
    "current": 1
  }
}
```

### 获取粉丝列表
- **路径**: `/users/followers`
- **方法**: `GET`
- **描述**: 获取当前用户的粉丝列表
- **认证**: 需要
- **请求参数**: 同关注列表
- **返回示例**: 同关注列表

### 获取互关列表
- **路径**: `/users/mutual-follow`
- **方法**: `GET`
- **描述**: 获取与当前用户互相关注的用户列表
- **认证**: 需要
- **请求参数**: 同关注列表
- **返回示例**: 同关注列表

---

## 黑名单模块

### 拉黑用户
- **路径**: `/blacklist/{blockedUserId}`
- **方法**: `POST`
- **描述**: 将指定用户加入黑名单
- **认证**: 需要
- **路径参数**: `blockedUserId` - 被拉黑用户的ID
- **请求参数**:
```json
{
  "reason": "原因（可选）"
}
```
- **返回示例**:
```json
{
  "code": 200,
  "message": "拉黑成功",
  "data": null
}
```

### 取消拉黑用户
- **路径**: `/blacklist/{blockedUserId}`
- **方法**: `DELETE`
- **描述**: 将用户从黑名单中移除
- **认证**: 需要
- **路径参数**: `blockedUserId` - 用户ID
- **返回示例**:
```json
{
  "code": 200,
  "message": "取消拉黑成功",
  "data": null
}
```

### 检查是否在黑名单
- **路径**: `/blacklist/{blockedUserId}/check`
- **方法**: `GET`
- **描述**: 检查指定用户是否在黑名单中
- **认证**: 需要
- **路径参数**: `blockedUserId` - 用户ID
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": false
}
```

### 获取黑名单列表
- **路径**: `/blacklist`
- **方法**: `GET`
- **描述**: 获取当前用户的黑名单列表
- **认证**: 需要
- **请求参数**:
  - `page`: 页码
  - `size`: 每页大小
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [用户对象数组],
    "total": 10,
    "current": 1
  }
}
```

---

## 用户推荐模块

### 推荐用户
- **路径**: `/users/recommendations`
- **方法**: `GET`
- **描述**: 获取系统推荐的用户列表
- **认证**: 不需要
- **请求参数**:
  - `limit`: 限制数量 (默认10)
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "username": "诗友001",
      "nickname": "李白",
      "avatar": "头像URL",
      "bio": "个人简介",
      "reason": "推荐原因"
    }
  ]
}
```

### 获取活跃用户
- **路径**: `/users/active`
- **方法**: `GET`
- **描述**: 获取活跃用户列表
- **认证**: 不需要
- **请求参数**:
  - `limit`: 限制数量 (默认10)
- **返回示例**: 同推荐用户

### 获取热门用户
- **路径**: `/users/popular`
- **方法**: `GET`
- **描述**: 获取热门用户列表
- **认证**: 不需要
- **请求参数**:
  - `limit`: 限制数量 (默认10)
- **返回示例**: 同推荐用户

---

## 通知模块

### 获取通知列表
- **路径**: `/notifications`
- **方法**: `GET`
- **描述**: 获取当前用户的通知列表
- **认证**: 需要
- **请求参数**:
  - `limit`: 限制数量 (默认50)
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "type": "like",
      "title": "收到新点赞",
      "content": "诗友002赞了你的作品",
      "isRead": false,
      "createdAt": "2025-12-31T16:50:00"
    }
  ]
}
```

### 获取未读通知数
- **路径**: `/notifications/unread-count`
- **方法**: `GET`
- **描述**: 获取当前用户的未读通知数量
- **认证**: 需要
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": 5
}
```

### 标记通知为已读
- **路径**: `/notifications/{id}/read`
- **方法**: `PUT`
- **描述**: 将指定通知标记为已读
- **认证**: 需要
- **路径参数**: `id` - 通知ID
- **返回示例**:
```json
{
  "code": 200,
  "message": "标记成功",
  "data": null
}
```

### 标记所有通知为已读
- **路径**: `/notifications/read-all`
- **方法**: `PUT`
- **描述**: 将所有未读通知标记为已读
- **认证**: 需要
- **返回示例**:
```json
{
  "code": 200,
  "message": "标记成功",
  "data": {
    "markedCount": 5
  }
}
```

---

## 管理员模块

### 设置用户角色
- **路径**: `/admin/users/{userId}/role`
- **方法**: `PUT`
- **描述**: 设置用户的角色（需要管理员权限）
- **认证**: 需要（admin）
- **路径参数**: `userId` - 用户ID
- **请求参数**:
```json
{
  "role": "admin"
}
```
- **role类型**: `admin`(管理员) | `moderator`(版主) | `user`(普通用户)
- **返回示例**:
```json
{
  "code": 200,
  "message": "角色设置成功",
  "data": null
}
```

### 设置用户状态
- **路径**: `/admin/users/{userId}/status`
- **方法**: `PUT`
- **描述**: 设置用户的状态（需要管理员权限）
- **认证**: 需要（admin）
- **路径参数**: `userId` - 用户ID
- **请求参数**:
```json
{
  "status": 1
}
```
- **status**: `0`(禁用) | `1`(正常) | `2`(封禁)
- **返回示例**:
```json
{
  "code": 200,
  "message": "状态设置成功",
  "data": null
}
```

### 获取管理员列表
- **路径**: `/admin/users/admins`
- **方法**: `GET`
- **描述**: 获取所有管理员列表（需要管理员权限）
- **认证**: 需要（admin）
- **请求参数**:
  - `page`: 页码
  - `size`: 每页大小
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [用户对象数组],
    "total": 5,
    "current": 1
  }
}
```

### 获取版主列表
- **路径**: `/admin/users/moderators`
- **方法**: `GET`
- **描述**: 获取所有版主列表（需要管理员权限）
- **认证**: 需要（admin）
- **请求参数**: 同管理员列表
- **返回示例**: 同管理员列表

### 检查权限
- **路径**: `/admin/permission/check`
- **方法**: `GET`
- **描述**: 检查当前用户是否拥有指定角色权限
- **认证**: 需要
- **请求参数**:
  - `role`: 角色名
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": true
}
```

---

## 系统配置模块

### 获取公开配置
- **路径**: `/system/config/public`
- **方法**: `GET`
- **描述**: 获取所有公开的系统配置
- **认证**: 不需要
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "site.name": "诗词赏析平台",
    "site.description": "一个专注于诗词文化的交流平台",
    "site.logo": "https://example.com/logo.png",
    "user.default_avatar": "https://example.com/default-avatar.png",
    "post.max_length": "5000",
    "comment.max_length": "500",
    "register.enabled": "true"
  }
}
```

### 获取所有配置
- **路径**: `/system/config/all`
- **方法**: `GET`
- **描述**: 获取所有系统配置（需要管理员权限）
- **认证**: 需要（admin）
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": [配置对象数组]
}
```

### 获取指定分组的配置
- **路径**: `/system/config/group/{groupName}`
- **方法**: `GET`
- **描述**: 获取指定分组的配置（需要管理员权限）
- **认证**: 需要（admin）
- **路径参数**: `groupName` - 分组名称 (site|user|post|comment等)
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": [配置对象数组]
}
```

### 更新配置
- **路径**: `/system/config/{configKey}`
- **方法**: `PUT`
- **描述**: 更新指定配置项（需要管理员权限）
- **认证**: 需要（admin）
- **路径参数**: `configKey` - 配置键
- **请求参数**:
```json
{
  "configValue": "新配置值"
}
```
- **返回示例**:
```json
{
  "code": 200,
  "message": "配置更新成功",
  "data": null
}
```

---

## 举报模块

### 创建举报
- **路径**: `/reports`
- **方法**: `POST`
- **描述**: 举报违规内容
- **认证**: 需要
- **请求参数**:
```json
{
  "targetType": "post",
  "targetId": 1,
  "reason": "spam",
  "description": "举报描述"
}
```
- **targetType**: 目标类型 (post|comment|user|work)
- **reason**: 举报原因 (spam|inappropriate|abuse|violence|other)
- **返回示例**:
```json
{
  "code": 200,
  "message": "举报成功",
  "data": null
}
```

### 获取待处理举报列表
- **路径**: `/reports/pending`
- **方法**: `GET`
- **描述**: 获取待处理的举报列表（需要管理员权限）
- **认证**: 需要（admin）
- **请求参数**:
  - `page`: 页码
  - `size`: 每页大小
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [举报对象数组],
    "total": 20,
    "current": 1
  }
}
```

### 处理举报
- **路径**: `/reports/{id}/handle`
- **方法**: `PUT`
- **描述**: 处理举报（需要管理员权限）
- **认证**: 需要（admin）
- **路径参数**: `id` - 举报ID
- **请求参数**:
```json
{
  "status": "approved",
  "handleResult": "处理结果说明"
}
```
- **status**: `approved`(通过) | `rejected`(拒绝) | `pending`(待处理)
- **返回示例**:
```json
{
  "code": 200,
  "message": "处理成功",
  "data": null
}
```

### 获取我的举报列表
- **路径**: `/reports/my`
- **方法**: `GET`
- **描述**: 获取当前用户提交的举报列表
- **认证**: 需要
- **请求参数**:
  - `page`: 页码
  - `size`: 每页大小
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [举报对象数组],
    "total": 5,
    "current": 1
  }
}
```

### 检查是否可以举报
- **路径**: `/reports/can-report`
- **方法**: `GET`
- **描述**: 检查是否可以举报指定内容
- **认证**: 需要
- **请求参数**:
  - `targetType`: 目标类型
  - `targetId`: 目标ID
- **返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": true
}
```

---

## 监控端点 (Actuator)

### 健康检查
- **路径**: `/actuator/health`
- **方法**: `GET`
- **描述**: 应用健康状态检查
- **认证**: 不需要（生产环境建议配置认证）
- **返回示例**:
```json
{
  "status": "UP",
  "components": {
    "db": {
      "status": "UP",
      "database": "MySQL",
      "validationQuery": "isValid()"
    },
    "diskSpace": {
      "status": "UP",
      "total": 250000000000,
      "free": 120000000000,
      "threshold": 10485760
    },
    "ping": {
      "status": "UP"
    },
    "redis": {
      "status": "UP",
      "version": "7.0.0",
      "uptimeInDays": 0
    }
  }
}
```

### 应用信息
- **路径**: `/actuator/info`
- **方法**: `GET`
- **描述**: 获取应用基本信息
- **认证**: 不需要
- **返回示例**:
```json
{
  "app": {
    "name": "Poetry Forum System",
    "description": "诗词赏析平台后端系统",
    "version": "1.0.0",
    "encoding": "UTF-8",
    "java": {
      "version": "1.8"
    }
  },
  "team": {
    "name": "Poetry Forum Team"
  }
}
```

### 指标数据
- **路径**: `/actuator/metrics`
- **方法**: `GET`
- **描述**: 获取可用的指标名称列表
- **认证**: 不需要（生产环境建议配置认证）
- **返回示例**:
```json
{
  "names": [
    "jvm.memory.max",
    "jvm.gc.pause",
    "system.cpu.count",
    "http.server.requests"
  ]
}
```

### Prometheus指标
- **路径**: `/actuator/prometheus`
- **方法**: `GET`
- **描述**: 获取Prometheus格式的指标数据
- **认证**: 不需要（生产环境建议配置认证）
- **返回格式**: 文本/纯文本

---

## 错误码说明

| 错误码 | 说明 |
|-------|------|
| 200 | 请求成功 |
| 400 | 请求参数错误 |
| 401 | 未授权，需要登录 |
| 403 | 无权限访问 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

---

## 使用说明

### 认证说明

大部分接口需要在请求头中携带JWT Token：

```
Authorization: Bearer {token}
```

Token在登录成功后会返回，刷新Token通过Refresh-Token头传递。

### 分页说明

所有列表接口支持分页，参数统一为：
- `page`: 页码，从1开始
- `pageSize`: 每页大小，通常默认为20

返回格式包含：
```json
{
  "records": [],
  "total": 100,
  "current": 1,
  "size": 20,
  "pages": 5
}
```

### 时间格式

所有时间字段使用ISO 8601格式：
```
2025-12-31T16:30:00
```

---

## 附录

### 枚举值说明

#### 帖子类型 (PostType)
- `discussion`: 讨论
- `appreciation`: 赏析
- `creation`: 创作

#### 帖子状态 (PostStatus)
- `0`: 已删除
- `1`: 正常
- `2`: 审核中

#### 用户角色 (UserRole)
- `user`: 普通用户
- `moderator`: 版主
- `admin`: 管理员

#### 用户状态 (UserStatus)
- `0`: 禁用
- `1`: 正常
- `2`: 封禁

#### 举报原因 (ReportReason)
- `spam`: 垃圾信息
- `inappropriate`: 不当内容
- `abuse`: 辱骂
- `violence`: 暴力
- `other`: 其他

#### 成就类型 (AchievementType)
- `CREATION`: 创作相关
- `SOCIAL`: 社交相关
- `GAME`: 游戏相关
- `ACTIVITY`: 活动相关

---

**文档版本**: v1.0
**最后更新**: 2025-12-31
**维护团队**: Poetry Forum Team
