# 诗词赏析平台 - 前端对接指南

## 🎯 快速开始

### 1. 后端服务状态

后端服务已成功启动并运行在：
- **服务地址**: `http://localhost:8080`
- **API前缀**: `/api`
- **完整示例**: `http://localhost:8080/api/poems`

### 2. 系统健康检查

测试后端是否正常运行：
```bash
# 方法1：浏览器访问
http://localhost:8080/api/system/config/public

# 方法2：使用测试脚本
test_apis.bat
```

### 3. 重要文件清单

| 文件名 | 说明 |
|--------|------|
| `API_DOCUMENTATION.md` | **完整API接口文档** - 所有67个接口的详细说明 |
| `test_apis.bat` | API接口测试脚本 |
| `DAY10_COMPLETE.md` | Day 10功能完成总结 |
| `actuator.yml` | 监控配置文件 |

---

## 📡 API接口概览

### 接口统计
- **总接口数**: 67个
- **模块数**: 21个
- **无需认证**: 约20个接口
- **需要认证**: 约47个接口

### 核心模块

#### 1. 认证模块 (3个接口)
```
POST /auth/phone/login         - 手机号登录
POST /auth/refresh              - 刷新Token
POST /auth/logout               - 退出登录
```

#### 2. 诗词模块 (5个接口)
```
GET  /poems                      - 获取诗词列表（分页、筛选）
GET  /poems/{id}                 - 获取诗词详情
GET  /poems/daily                - 获取每日一诗
POST /poems/{id}/collect         - 收藏诗词
DELETE /poems/{id}/collect       - 取消收藏
```

#### 3. 帖子模块 (5个接口)
```
POST /posts                      - 创建帖子
PUT  /posts/{id}                 - 更新帖子
DELETE /posts/{id}               - 删除帖子
GET  /posts/{id}                 - 获取帖子详情
GET  /posts                      - 获取帖子列表
```

#### 4. 评论模块 (3个接口)
```
POST /posts/{postId}/comments    - 发表评论
DELETE /comments/{id}            - 删除评论
GET  /posts/{postId}/comments    - 获取评论列表
```

#### 5. 作品模块 (10个接口)
```
POST   /works                    - 创建作品
PUT    /works/{id}               - 更新作品
DELETE /works/{id}               - 删除作品
POST   /works/{id}/publish       - 发布草稿
GET    /works/{id}               - 获取作品详情
GET    /works                    - 获取我的作品
GET    /works/user/{userId}      - 获取用户作品
GET    /works/public             - 获取公开作品
POST   /works/{id}/like          - 点赞作品
DELETE /works/{id}/like          - 取消点赞
```

#### 6. 飞花令游戏模块 (8个接口)
```
POST /flying-flower/games                - 创建游戏
POST /flying-flower/games/join-by-code   - 加入游戏
GET  /flying-flower/games/{id}           - 获取游戏详情
POST /flying-flower/games/{id}/submit    - 提交诗句
GET  /flying-flower/games/{id}/current-round - 当前回合
GET  /flying-flower/games/leaderboard    - 排行榜
GET  /flying-flower/games/stats/my       - 我的统计
GET  /flying-flower/games/stats/global   - 全局统计
```

---

## 🔐 认证机制

### JWT Token认证

#### 登录流程
1. 调用 `/auth/phone/login` 获取Token
2. 保存返回的 `token` 和 `refreshToken`
3. 后续请求在Header中携带Token

#### 请求示例
```javascript
// 登录
POST /api/auth/phone/login
{
  "phone": "13800138000",
  "code": "123456"
}

// 响应
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "userId": 1,
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
  }
}

// 后续请求携带Token
GET /api/posts
Headers: {
  "Authorization": "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

#### Token刷新
```javascript
// 当Token过期时，使用refreshToken获取新Token
POST /api/auth/refresh
Headers: {
  "Refresh-Token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

---

## 📊 统一响应格式

### 成功响应
```json
{
  "code": 200,
  "message": "success",
  "data": {
    // 实际数据
  }
}
```

### 错误响应
```json
{
  "code": 500,
  "message": "错误描述",
  "data": null
}
```

### 错误码说明
| 错误码 | 说明 |
|-------|------|
| 200 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未授权（未登录或Token过期） |
| 403 | 无权限 |
| 404 | 资源不存在 |
| 500 | 服务器错误 |

---

## 📝 分页说明

### 请求参数
```
page: 1          // 页码，从1开始
pageSize: 20     // 每页大小
```

### 响应格式
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [],     // 数据列表
    "total": 100,      // 总记录数
    "current": 1,      // 当前页
    "size": 20,        // 每页大小
    "pages": 5         // 总页数
  }
}
```

---

## 🕐 时间格式

所有时间字段使用ISO 8601格式：
```
2025-12-31T16:30:00
```

前端处理建议：
```javascript
// 格式化显示
new Date("2025-12-31T16:30:00").toLocaleString('zh-CN')
// 输出: "2025/12/31 16:30:00"
```

---

## 🚀 快速测试接口

### 1. 无需认证的接口（可直接测试）

#### 获取公开配置
```bash
GET http://localhost:8080/api/system/config/public
```

#### 获取诗词列表
```bash
GET http://localhost:8080/api/poems?page=1&pageSize=10
```

#### 获取每日一诗
```bash
GET http://localhost:8080/api/poems/daily
```

#### 搜索诗词
```bash
GET http://localhost:8080/api/search/poems?q=月&page=1&pageSize=10
```

#### 获取公开作品
```bash
GET http://localhost:8080/api/works/public?page=1&pageSize=10
```

#### 获取所有词牌
```bash
GET http://localhost:8080/cipai/list
```

### 2. 需要认证的接口（需要先登录）

#### 完整登录流程示例
```javascript
// 1. 发送验证码（测试环境可跳过）
POST /api/auth/sms/send
{
  "phone": "13800138000",
  "type": "login"
}

// 2. 使用验证码登录
POST /api/auth/phone/login
{
  "phone": "13800138000",
  "code": "123456"  // 测试环境使用任意6位数字
}

// 3. 保存Token
localStorage.setItem('token', response.data.token)

// 4. 后续请求携带Token
GET /api/users/me
Headers: {
  "Authorization": "Bearer " + localStorage.getItem('token')
}
```

---

## 🎨 前端开发建议

### 1. API请求封装

```javascript
// api/config.js
export const BASE_URL = 'http://localhost:8080/api'

// api/request.js
import axios from 'axios'

const request = axios.create({
  baseURL: BASE_URL,
  timeout: 10000
})

// 请求拦截器：添加Token
request.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截器：处理错误
request.interceptors.response.use(
  response => {
    const { code, message, data } = response.data
    if (code === 200) {
      return data
    } else {
      return Promise.reject(new Error(message))
    }
  },
  error => {
    if (error.response?.status === 401) {
      // Token过期，跳转登录
      localStorage.removeItem('token')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

export default request
```

### 2. API模块化

```javascript
// api/poem.js
import request from './request'

export const poemApi = {
  // 获取诗词列表
  getList(params) {
    return request.get('/poems', { params })
  },

  // 获取诗词详情
  getDetail(id) {
    return request.get(`/poems/${id}`)
  },

  // 获取每日一诗
  getDaily() {
    return request.get('/poems/daily')
  },

  // 收藏诗词
  collect(id) {
    return request.post(`/poems/${id}/collect`)
  },

  // 取消收藏
  uncollect(id) {
    return request.delete(`/poems/${id}/collect`)
  }
}
```

### 3. 状态管理

```javascript
// store/user.js
export default {
  state: {
    token: localStorage.getItem('token'),
    userInfo: null
  },

  mutations: {
    SET_TOKEN(state, token) {
      state.token = token
      localStorage.setItem('token', token)
    },

    SET_USER_INFO(state, userInfo) {
      state.userInfo = userInfo
    },

    LOGOUT(state) {
      state.token = null
      state.userInfo = null
      localStorage.removeItem('token')
    }
  },

  actions: {
    async login({ commit }, { phone, code }) {
      const res = await authApi.login({ phone, code })
      commit('SET_TOKEN', res.token)
      return res
    },

    async getUserInfo({ commit }) {
      const res = await userApi.getCurrent()
      commit('SET_USER_INFO', res)
      return res
    }
  }
}
```

---

## ⚠️ 注意事项

### 1. CORS跨域

后端已配置CORS，允许所有来源访问。生产环境建议限制具体域名：

```java
// WebConfig.java
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")  // 生产环境改为前端域名
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
```

### 2. 图片上传

接口返回的是图片URL，前端直接使用：
```javascript
{
  "avatar": "https://example.com/avatar.jpg",
  "images": ["https://example.com/img1.jpg", "https://example.com/img2.jpg"]
}
```

### 3. 文件上传

目前使用阿里云OSS，前端直接上传到OSS后获取URL：
```javascript
// 上传到OSS获取URL
const imageUrl = await uploadToOSS(file)

// 创建帖子时使用URL
POST /api/posts
{
  "images": [imageUrl]
}
```

### 4. WebSocket连接

飞花令游戏使用WebSocket：
```javascript
const ws = new WebSocket('ws://localhost:8080/api/flying-flower/websocket')

ws.onopen = () => {
  console.log('WebSocket已连接')
}

ws.onmessage = (event) => {
  const message = JSON.parse(event.data)
  console.log('收到消息:', message)
}
```

---

## 📱 监控端点

### 健康检查
```
GET /actuator/health
```

### 应用信息
```
GET /actuator/info
```

### Prometheus指标
```
GET /actuator/prometheus
```

---

## 📚 完整文档

详细的API接口文档请查看：
- **文件**: `API_DOCUMENTATION.md`
- **包含**: 所有67个接口的详细说明、请求参数、返回示例

---

## 🛠️ 故障排查

### 问题1: 无法连接后端
**检查**:
1. 后端是否启动（访问 http://localhost:8080）
2. 防火墙是否阻止
3. 端口8080是否被占用

### 问题2: 401未授权错误
**解决**:
1. 确认已登录并获取Token
2. 检查请求头是否携带 `Authorization: Bearer {token}`
3. Token可能已过期，使用refreshToken刷新

### 问题3: CORS跨域错误
**解决**:
1. 确认后端已启动
2. 检查后端CORS配置
3. 确认请求Origin是否正确

---

## 📞 技术支持

如有问题请联系：
- **后端团队**: Poetry Forum Team
- **文档位置**: API_DOCUMENTATION.md
- **测试脚本**: test_apis.bat

---

**文档版本**: v1.0
**最后更新**: 2025-12-31
**状态**: ✅ 后端已就绪，可以开始前端对接
