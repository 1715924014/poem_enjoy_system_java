# 收藏数量调试指南

## 问题描述
在"我的收藏"页面，取消收藏后右上角显示的数量总是多1，当把所有收藏都取消后，点击"前往诗词广场"会404。

## 已修复的问题

### ✅ 问题1: 前往诗词广场404
**修复文件**: `app/collections/page.tsx`

**修改内容**:
```tsx
// 修改前
<Button onClick={() => router.push('/forum')}>

// 修改后
<Button onClick={() => router.push('/#library')}>
```

现在点击"前往诗词广场"会正确跳转到主页面的诗词库标签页。

---

### ⏳ 问题2: 收藏数量不准确

**添加的调试日志**:

在 `app/collections/page.tsx` 的 `loadCollections` 函数中添加了详细的日志：

```typescript
const loadCollections = async () => {
  setLoading(true)
  try {
    const response = await userService.getMyCollections(page, pageSize)
    console.log('[收藏页面] 收藏列表:', response)
    console.log('[收藏页面] records.length:', response.records.length)  // 当前页数量
    console.log('[收藏页面] total:', response.total)                    // 总数量
    console.log('[收藏页面] 是否一致:', response.records.length === response.total)
    setCollections(response.records)
    setTotal(response.total)
  } catch (error: any) {
    console.error('[收藏页面] 加载失败:', error.message)
  } finally {
    setLoading(false)
  }
}
```

在 `handleRemoveCollection` 中添加了日志：

```typescript
const handleRemoveCollection = async (poemId: number) => {
  try {
    console.log('[收藏页面] 开始取消收藏, poemId:', poemId)
    await userService.removeCollection(poemId)
    console.log('[收藏页面] 取消收藏成功，重新加载列表')
    await loadCollections()
  } catch (error: any) {
    console.error('[收藏页面] 取消收藏失败:', error.message)
  }
}
```

---

## 调试步骤

### 1. 打开浏览器控制台
按 F12 打开开发者工具，切换到 Console 标签

### 2. 进入收藏页面
- 点击底部导航 → "我的"
- 点击"最近收藏"卡片

### 3. 查看初始加载日志
应该看到类似：
```
[收藏页面] 收藏列表: {records: [...], total: 3}
[收藏页面] records.length: 3
[收藏页面] total: 3
[收藏页面] 是否一致: true
```

### 4. 取消收藏
点击任意诗词的"取消收藏"按钮，观察控制台：

**期望输出**:
```
[收藏页面] 开始取消收藏, poemId: 123
[收藏页面] 取消收藏成功，重新加载列表
[收藏页面] 收藏列表: {records: [...], total: 2}
[收藏页面] records.length: 2
[收藏页面] total: 2
[收藏页面] 是否一致: true
```

**问题输出** (如果total不准确):
```
[收藏页面] 收藏列表: {records: [...], total: 3}  // total没变!
[收藏页面] records.length: 2
[收藏页面] total: 3
[收藏页面] 是否一致: false
```

---

## 可能的原因

### 原因1: 后端缓存问题
后端的 `CollectionServiceImpl` 有缓存清除逻辑：

```java
// 清除缓存
redisUtil.delete("user:collections:" + userId);
```

但是 `getUserCollections` 方法中没有读取缓存的逻辑，所以缓存应该不是问题。

**验证方法**: 检查控制台日志，看 `total` 字段是否来自正确的响应。

### 原因2: 数据库查询问题
后端的 `getUserCollections` 使用分页查询：

```java
Page<UserCollection> collectionPage = new Page<>(page, pageSize);
Page<UserCollection> collectionResult = collectionMapper.selectPage(collectionPage, wrapper);

// 返回结果
Page<PoemListVO> voPage = new Page<>(...);
voPage.setRecords(voList);
return voPage;
```

这里的 `collectionResult.getTotal()` 应该返回数据库中的真实总数。

**验证方法**: 直接查询数据库
```sql
-- 查看当前用户收藏数量
SELECT COUNT(*)
FROM user_collection
WHERE user_id = 你的用户ID
  AND target_type = 'poem';
```

### 原因3: 前端状态更新延迟
如果后端返回正确，但前端显示不正确，可能是状态更新问题。

**验证方法**: 检查控制台日志，看 `total` 是否正确更新。

---

## 后端接口测试

### 测试收藏列表接口
```bash
# 1. 获取收藏列表（初始状态）
curl -X GET "http://localhost:8080/api/users/me/collections?page=1&pageSize=12" \
  -H "Authorization: Bearer YOUR_TOKEN"

# 记录返回的 total

# 2. 取消收藏
curl -X DELETE "http://localhost:8080/api/poems/123/collect" \
  -H "Authorization: Bearer YOUR_TOKEN"

# 3. 再次获取收藏列表
curl -X GET "http://localhost:8080/api/users/me/collections?page=1&pageSize=12" \
  -H "Authorization: Bearer YOUR_TOKEN"

# 比较 total 是否减少 1
```

---

## 解决方案

### 方案1: 如果后端返回错误
需要在后端 `CollectionServiceImpl.getUserCollections` 方法中添加调试日志：

```java
@Override
public Page<PoemListVO> getUserCollections(Long userId, Integer page, Integer pageSize) {
    log.info("getUserCollections: userId={}, page={}, pageSize={}", userId, page, pageSize);

    QueryWrapper<UserCollection> wrapper = new QueryWrapper<>();
    wrapper.eq("user_id", userId);
    wrapper.eq("target_type", "poem");
    wrapper.orderByDesc("created_at");

    Page<UserCollection> collectionPage = new Page<>(page, pageSize);
    Page<UserCollection> collectionResult = collectionMapper.selectPage(collectionPage, wrapper);

    log.info("收藏记录总数: {}", collectionResult.getTotal());  // 添加此行
    log.info("当前页记录数: {}", collectionResult.getRecords().size());  // 添加此行

    // ... 其余代码
}
```

### 方案2: 如果前端显示错误
确保组件正确渲染：

```tsx
<Badge variant="secondary" className="ml-auto">
  共 {total} 首
</Badge>
```

这个 `total` 应该从 `response.total` 获取，在 `loadCollections` 中设置：

```typescript
setTotal(response.total)  // ✅ 正确
```

### 方案3: 如果需要强制刷新
可以在取消收藏后添加一个小的延迟，确保后端数据库事务完成：

```typescript
const handleRemoveCollection = async (poemId: number) => {
  try {
    console.log('[收藏页面] 开始取消收藏, poemId:', poemId)
    await userService.removeCollection(poemId)

    // 等待后端事务完成
    await new Promise(resolve => setTimeout(resolve, 100))

    console.log('[收藏页面] 取消收藏成功，重新加载列表')
    await loadCollections()
  } catch (error: any) {
    console.error('[收藏页面] 取消收藏失败:', error.message)
  }
}
```

---

## 测试检查清单

### 前端测试
- [ ] 打开控制台
- [ ] 进入收藏页面
- [ ] 检查初始加载日志
- [ ] 取消一个收藏
- [ ] 检查取消后的日志
- [ ] 验证右上角数量是否正确
- [ ] 取消所有收藏
- [ ] 点击"前往诗词广场"
- [ ] 验证是否正确跳转到诗词库

### 后端测试
- [ ] 测试 `/users/me/collections` 接口
- [ ] 测试删除收藏接口
- [ ] 验证数据库中的收藏数量
- [ ] 检查是否有缓存问题
- [ ] 添加后端调试日志

### 数据库验证
```sql
-- 1. 查看用户收藏总数
SELECT COUNT(*) as total
FROM user_collection
WHERE user_id = 你的用户ID
  AND target_type = 'poem';

-- 2. 查看收藏记录详情
SELECT uc.id, uc.target_id as poem_id, p.title, uc.created_at
FROM user_collection uc
LEFT JOIN poem p ON uc.target_id = p.id
WHERE uc.user_id = 你的用户ID
  AND uc.target_type = 'poem'
ORDER BY uc.created_at DESC;

-- 3. 检查是否有重复记录
SELECT user_id, target_id, COUNT(*) as count
FROM user_collection
WHERE target_type = 'poem'
GROUP BY user_id, target_id
HAVING COUNT(*) > 1;
```

---

## 后续工作

根据控制台日志的输出，确定问题所在：

### 如果 `response.total` 不正确
- 问题在后端
- 需要检查数据库查询
- 需要检查 MyBatis-Plus 分页配置

### 如果 `response.total` 正确但显示错误
- 问题在前端状态管理
- 需要检查 React 状态更新
- 需要检查组件重新渲染

### 如果两者都正确
- 可能是数据库中确实有多余的收藏记录
- 需要清理重复数据
- 需要检查是否有并发问题

---

**调试时间**: 2026-01-07
**版本**: v21.0 (收藏数量调试)
**状态**: ⏳ 等待用户提供控制台日志
