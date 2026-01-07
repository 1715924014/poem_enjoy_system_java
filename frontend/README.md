# 诗词赏析平台 - 前端项目

基于 Next.js 16 + TypeScript + shadcn/ui 开发的诗词赏析平台前端应用。

## 技术栈

- **框架**: Next.js 16 (App Router)
- **语言**: TypeScript
- **UI组件**: Radix UI + shadcn/ui
- **样式**: Tailwind CSS
- **HTTP客户端**: Axios
- **状态管理**: React Hooks
- **图标**: Lucide React

## 快速开始

### 安装依赖

```bash
npm install
# 或
pnpm install
```

### 启动开发服务器

```bash
npm run dev
# 或
pnpm dev
```

访问 `http://localhost:3000`

### 构建生产版本

```bash
npm run build
npm start
```

## 配置说明

### 后端API地址

编辑 `lib/axios-instance.ts`:

```typescript
const axiosInstance = axios.create({
  baseURL: process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080',
  timeout: 10000,
})
```

### 环境变量

创建 `.env.local` 文件:

```bash
NEXT_PUBLIC_API_URL=http://localhost:8080
```

## 功能模块

- ✅ 诗词库浏览和搜索
- ✅ 论坛发帖和评论
- ✅ 用户登录
- ✅ 点赞和删除功能
- ⏳ 创作模块（开发中）
- ⏳ 飞花令游戏（开发中）

## 项目说明

详细文档请参考项目根目录的 README.md
