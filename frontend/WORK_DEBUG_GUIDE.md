# 作品模块问题调试指南

## 问题描述
发布作品后,在"我的作品"列表中看不到作品,页面显示为空。

## 已修复的问题

### 1. 字段不匹配问题 ✅
**问题**: WorkListVO 返回 `contentPreview` 而不是 `content`

**修复**:
- 更新了 `Work` 类型,添加 `contentPreview?: string` 字段
- 修改显示逻辑使用 `work.contentPreview || work.content`

### 2. 数据类型不匹配 ✅
**问题**: CreateWorkRequest 参数不匹配

**修复**:
- 前端现在发送正确的参数: `cipai` (字符串) 和 `status` ("draft"|"published")
- 移除了不存在的 `cipaiId`, `isDraft`, `tags` 字段

## 调试步骤

### 步骤 1: 检查浏览器控制台

打开浏览器开发者工具(F12),查看 Console 标签页:

1. **查看作品列表响应**:
   - 应该看到: `作品列表响应: {records: Array, total: 1, current: 1, ...}`
   - 应该看到: `作品记录: [{id: 1, title: "...", contentPreview: "...", ...}]`

2. **查看错误信息**:
   - 如果有错误,会显示完整的错误堆栈
   - 注意网络错误(CORS, 401, 500等)

### 步骤 2: 检查网络请求

在开发者工具的 Network 标签页:

1. **找到 `GET /api/works` 请求**
2. **查看 Response**:
   ```json
   {
     "code": 200,
     "message": "success",
     "data": {
       "records": [
         {
           "id": 1,
           "title": "你的作品标题",
           "contentPreview": "内容预览...",
           "cipai": "水调歌头",
           "status": "published",
           "likeCount": 0,
           "commentCount": 0,
           "collectCount": 0,
           "viewCount": 0,
           "author": {
             "id": 1,
             "username": "你的用户名"
           },
           "createdAt": "2025-12-31T16:30:00"
         }
       ],
       "total": 1,
       "current": 1,
       "size": 20,
       "pages": 1
     }
   }
   ```

### 步骤 3: 使用调试工具

我已经创建了 `test_work_debug.html` 调试工具:

1. 在浏览器中打开 `test_work_debug.html`
2. 点击"登录并获取Token"
3. 点击"创建测试作品"
4. 点击"获取全部作品"
5. 查看返回的数据结构

### 步骤 4: 检查后端日志

查看后端控制台输出,确认:
- 作品是否成功保存到数据库
- SQL 查询是否正确执行
- 是否有异常或错误信息

## 常见问题排查

### 问题 1: 显示"还没有作品"

**可能原因**:
1. 作品创建失败(检查是否有"发布失败"提示)
2. 获取列表时状态过滤不正确
3. Token 过期或无效

**解决方法**:
1. 查看浏览器控制台的错误日志
2. 确认创建作品时返回了成功响应
3. 检查 Network 标签中 `/works` 请求的响应

### 问题 2: 显示"加载中..."但不消失

**可能原因**:
1. 请求超时
2. 网络错误
3. 后端服务未启动

**解决方法**:
1. 检查后端服务是否运行在 `http://localhost:8080`
2. 检查浏览器控制台是否有网络错误
3. 确认 CORS 配置正确

### 问题 3: 创建成功但列表为空

**可能原因**:
1. axios 拦截器未正确解包响应
2. PageResponse 类型不匹配
3. 状态筛选问题

**解决方法**:
1. 确认响应格式: `{code: 200, message: "...", data: {...}}`
2. axios 拦截器应该返回 `response.data.data`
3. 检查 `status` 参数是否为 "all"

## 手动测试 API

使用 curl 或 Postman 测试:

```bash
# 1. 登录
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"phone":"13800138000","code":"123456"}'

# 2. 创建作品(替换 YOUR_TOKEN)
curl -X POST http://localhost:8080/api/works \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{
    "title": "测试作品",
    "content": "测试内容",
    "status": "published"
  }'

# 3. 获取作品列表
curl -X GET "http://localhost:8080/api/works?status=all&page=1&pageSize=10" \
  -H "Authorization: Bearer YOUR_TOKEN"
```

## 数据结构对比

### WorkDetailVO (创建/详情返回)
```json
{
  "id": 1,
  "title": "作品标题",
  "content": "完整内容",
  "cipai": "水调歌头",
  "category": "词",
  "status": "published",
  "author": {...},
  "likeCount": 0,
  "commentCount": 0,
  "collectCount": 0,
  "viewCount": 0,
  "isLiked": false,
  "isCollected": false,
  "createdAt": "...",
  "publishedAt": "...",
  "updatedAt": "..."
}
```

### WorkListVO (列表返回)
```json
{
  "id": 1,
  "title": "作品标题",
  "contentPreview": "内容预览...",
  "cipai": "水调歌头",
  "category": "词",
  "status": "published",
  "author": {...},
  "likeCount": 0,
  "commentCount": 0,
  "collectCount": 0,
  "viewCount": 0,
  "createdAt": "...",
  "publishedAt": "..."
}
```

**关键区别**: 列表返回 `contentPreview`,详情返回 `content`

## 检查清单

- [ ] 后端服务正在运行
- [ ] 数据库连接正常
- [ ] 前端已登录(有有效 Token)
- [ ] 作品创建成功(有成功提示)
- [ ] Network 标签中 `/works` 请求返回 200
- [ ] Response 中 `records` 数组不为空
- [ ] Console 中没有错误信息
- [ ] `myWorks` 状态已更新
- [ ] 页面渲染逻辑正确

## 下一步

如果问题仍未解决:

1. 打开 `test_work_debug.html` 进行完整测试
2. 截图控制台输出和网络请求
3. 检查后端日志
4. 确认数据库中是否真的有数据
