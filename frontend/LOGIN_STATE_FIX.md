# 登录状态持久化修复

## 问题描述

用户报告：进入个人中心页面（如"我的作品"）后，点击左上角返回箭头会回到主页，但登录状态丢失，需要重新登录。

## 根本原因

主页组件 (`app/page.tsx`) 在初始化时没有从 localStorage 恢复登录状态。

当用户：
1. 在主页登录成功
2. 点击个人中心菜单按钮进入新页面（如 `/works`）
3. 点击返回按钮回到主页

此时主页组件会重新挂载，但 `isLoggedIn` 和 `user` 状态被重置为初始值（`false` 和 `null`），导致登录状态丢失。

## 解决方案

在主页组件添加 `useEffect` hook，在组件挂载时从 localStorage 恢复登录状态。

### 修改文件

**文件**: `app/page.tsx`

**修改内容**:

```typescript
// 添加导入
import { useState, useEffect } from "react"
import { authService } from "@/services/auth.service"

// 在组件内添加 useEffect
useEffect(() => {
  const currentUser = authService.getCurrentUser()
  if (currentUser && authService.isAuthenticated()) {
    console.log('[主页] 恢复登录状态:', currentUser)
    setUser({
      userId: currentUser.userId || currentUser.id || 0,
      name: currentUser.nickname || currentUser.username || "",
      avatar: currentUser.avatar || "/placeholder.svg"
    })
    setIsLoggedIn(true)
  }
}, [])
```

### 工作原理

1. **登录时**：
   - 用户通过 `LoginDialog` 登录成功
   - `authService.login()` 将 token 和用户信息保存到 localStorage
   - 主页组件的 `setUser` 和 `setIsLoggedIn` 更新状态

2. **页面刷新或导航返回时**：
   - 主页组件重新挂载
   - `useEffect` 立即执行
   - 从 localStorage 读取用户信息和 token
   - 如果 token 存在且有效，恢复登录状态

3. **状态恢复**：
   - `setUser()` - 恢复用户信息
   - `setIsLoggedIn(true)` - 恢复登录状态
   - UI 自动更新显示已登录状态

## 测试验证

### 测试步骤

```bash
# 1. 刷新页面
Ctrl + Shift + R

# 2. 登录
点击登录 → 输入手机号和验证码 → 登录成功

# 3. 进入个人中心页面
点击用户头像 → 点击"我的作品"

# 4. 点击返回按钮
点击左上角返回箭头

# 5. 验证结果
✅ 应该回到主页
✅ 登录状态保持（仍然显示用户头像和昵称）
✅ 不需要重新登录
```

### 预期结果

```
✅ 登录状态持久化
✅ 页面刷新后保持登录
✅ 导航返回后保持登录
✅ 关闭浏览器重新打开后保持登录（如果 token 未过期）
```

## 相关文件

### 修改的文件
- ✅ `app/page.tsx` - 添加登录状态恢复逻辑

### 依赖的服务
- `authService.getCurrentUser()` - 从 localStorage 获取用户信息
- `authService.isAuthenticated()` - 检查 token 是否存在
- `authService.getToken()` - 从 localStorage 获取 token

### 未修改的文件
- `services/auth.service.ts` - 已有所需方法
- `components/login-dialog.tsx` - 登录逻辑正确

## 技术细节

### localStorage 存储结构

```typescript
// authService.login() 保存的数据
localStorage.setItem(TOKEN_KEY, token)                    // 访问令牌
localStorage.setItem(REFRESH_TOKEN_KEY, refreshToken)     // 刷新令牌
localStorage.setItem(USER_KEY, JSON.stringify(loginData)) // 用户信息
```

### LoginResponse 数据结构

```typescript
interface LoginResponse {
  userId?: number
  id?: number
  username?: string
  nickname?: string
  avatar?: string
  accessToken?: string
  token?: string
  refreshToken?: string
}
```

### 状态恢复逻辑

```typescript
// 兼容多种字段名
userId: currentUser.userId || currentUser.id || 0
name: currentUser.nickname || currentUser.username || ""
avatar: currentUser.avatar || "/placeholder.svg"
```

## 其他说明

### Token 有效期

- Access Token 通常有效期为 2 小时
- Refresh Token 通常有效期为 7 天
- Token 过期后，axios 拦截器会自动刷新

### 退出登录

退出登录时，`authService.logout()` 会：
1. 调用后端 `/auth/logout` 接口
2. 清除 localStorage 中的所有数据
3. 主页组件状态重置

### 安全考虑

- Token 存储在 localStorage（方便但需注意 XSS）
- 每次请求都在 axios 拦截器中携带 token
- 后端验证 token 有效性
- Token 过期自动刷新

## 后续优化建议

### 短期
1. ✅ 已完成：登录状态持久化

### 中期
1. 添加 Token 过期提示
2. 添加自动刷新 Token 的 UI 反馈
3. 添加"记住我"功能（延长 Refresh Token 有效期）

### 长期
1. 考虑使用 httpOnly Cookie 存储 token（更安全）
2. 添加指纹识别等生物认证
3. 实现多设备登录管理

---

**修复时间**: 2026-01-06
**版本**: v17.0 (登录状态持久化)
**状态**: ✅ 已完成，请刷新页面测试

**快速测试**:
```bash
# 1. 刷新页面
Ctrl + Shift + R

# 2. 登录系统
# 3. 进入"我的作品"
# 4. 点击返回箭头
# 5. 验证登录状态是否保持 ✅
```
