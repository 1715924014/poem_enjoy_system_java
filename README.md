# 诗词赏析平台 - Poetry Forum

## 项目简介

诗词赏析平台是一个基于 Spring Boot 开发的诗词学习和创作社区系统,提供诗词欣赏、创作分享、论坛交流、飞花令游戏等功能。

## 技术栈

### 后端
- **后端框架**: Spring Boot 2.7.18
- **数据库**: MySQL 5.7+ / Redis
- **ORM框架**: MyBatis Plus 3.5.3.1
- **认证授权**: JWT (io.jsonwebtoken:jjwt:0.9.1)
- **对象存储**: 阿里云 OSS
- **短信服务**: 阿里云 SMS
- **工具类**: Hutool 5.8.11
- **JDK版本**: Java 8

### 前端
- **框架**: Next.js 16 (App Router)
- **UI库**: Radix UI + shadcn/ui
- **语言**: TypeScript
- **状态管理**: React Hooks
- **HTTP客户端**: Axios
- **样式**: Tailwind CSS

## 项目结构

```
poem_enjoy_system_java/
├── frontend/                         # 前端项目 (Next.js)
│   ├── app/                         # Next.js App Router
│   ├── components/                  # React组件
│   ├── lib/                         # 工具库和配置
│   ├── services/                    # API服务层
│   ├── types/                       # TypeScript类型定义
│   ├── public/                      # 静态资源
│   └── package.json                 # 前端依赖配置
├── src/main/java/com/poetry/forum/
│   ├── PoetryForumApplication.java   # 主启动类
│   ├── config/                       # 配置类
│   │   ├── MybatisPlusConfig.java    # MyBatis Plus配置
│   │   ├── RedisConfig.java          # Redis配置
│   │   ├── WebMvcConfig.java         # Web MVC配置
│   │   └── WebSocketConfig.java      # WebSocket配置
│   ├── controller/                   # 控制器
│   ├── service/                      # 服务层
│   ├── mapper/                       # MyBatis Mapper
│   ├── entity/                       # 实体类
│   ├── dto/                          # 数据传输对象
│   ├── common/                       # 公共类
│   │   ├── Result.java              # 统一返回结果
│   │   ├── PageResult.java          # 分页结果
│   │   ├── Constants.java           # 常量定义
│   │   └── RedisUtil.java           # Redis工具类
│   ├── security/                     # 安全相关
│   │   ├── JwtUtil.java             # JWT工具类
│   │   └── JwtAuthenticationFilter.java  # JWT过滤器
│   ├── exception/                    # 异常处理
│   │   ├── BusinessException.java   # 业务异常
│   │   └── GlobalExceptionHandler.java  # 全局异常处理
│   └── websocket/                    # WebSocket
├── src/main/resources/
│   ├── application.yml               # 主配置文件
│   ├── application-dev.yml           # 开发环境配置
│   ├── application-prod.yml          # 生产环境配置
│   └── mapper/                       # MyBatis XML
├── database/                         # 数据库脚本
│   ├── 01_create_database.sql      # 创建数据库
│   ├── 02_create_poem_tables.sql   # 诗词论坛表
│   ├── 03_create_work_tables.sql   # 作品系统表
│   ├── 04_create_relation_tables.sql # 关系系统表
│   ├── 05_create_triggers.sql      # 触发器
│   ├── 06_social_features.sql      # 社交功能(成就/通知/社交)
│   ├── 07_performance_indexes.sql  # 性能索引
│   ├── flying_flower_complete.sql  # 飞花令游戏
│   ├── init_all.bat                # Windows一键初始化
│   ├── init_all.sh                 # Linux/Mac一键初始化
│   └── README.md                   # 数据库使用指南
├── requirement/                      # 需求文档
└── pom.xml                          # Maven配置文件
```

## 数据库设计

### 核心表(共32张表)

1. **用户相关表**: user, user_stats, user_level_config, login_streak, login_history
2. **诗词相关表**: poem, daily_poem, cipai
3. **论坛相关表**: post, comment
4. **创作相关表**: work
5. **飞花令相关表**: flying_flower_game, flying_flower_player, flying_flower_round, flying_flower_leaderboard
6. **关系与互动表**: user_follow, collection, like_record, user_blacklist
7. **成就系统表**: achievement_config, user_achievement
8. **系统功能表**: notification, sms_code, operation_log, system_config, tag, post_tag, work_tag, search_history, hot_search, report, sensitive_word, share_record, view_history, admin

### 触发器(14个)

自动维护统计数据,包括:
- 作品统计 (works_count)
- 帖子统计 (posts_count)
- 评论统计 (comments_count)
- 关注/粉丝统计 (following_count, followers_count)
- 点赞/收藏统计

## 快速开始

### 前置要求

- JDK 8+
- Maven 3.6+
- MySQL 5.7+
- Redis 5.0+

### 1. 数据库初始化

**Windows (一键初始化):**
```bash
cd database
init_all.bat
```

**Linux/Mac (一键初始化):**
```bash
cd database
chmod +x init_all.sh
./init_all.sh
```

详细说明请查看: `database/README.md`

### 2. 修改配置文件

编辑 `src/main/resources/application-dev.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/poetry_society?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: your_password  # 修改为你的密码

  redis:
    host: localhost
    port: 6379
    password: your_redis_password  # 如果有密码
```

### 3. 启动项目

```bash
# 编译项目
mvn clean install

# 启动项目
mvn spring-boot:run
```

或直接在IDE中运行 `PoetryForumApplication.java`

### 4. 验证启动成功

访问测试接口:
```bash
curl http://localhost:8080/api/test/health
```

返回结果:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "status": "UP",
    "service": "poetry-forum",
    "time": "2025-12-29T16:00:00",
    "message": "诗词赏析平台运行正常"
  },
  "timestamp": 1703865600000
}
```

### 5. 启动前端项目

进入前端目录:
```bash
cd frontend
```

安装依赖 (首次运行):
```bash
npm install
# 或使用 pnpm
pnpm install
```

启动开发服务器:
```bash
npm run dev
# 或
pnpm dev
```

前端访问地址: `http://localhost:3000`

**注意**:
- 前端默认后端API地址为 `http://localhost:8080`
- 如需修改后端地址,请编辑 `frontend/lib/axios-instance.ts`
- 确保 CORS 配置正确,允许前端跨域访问

## API 接口

### 测试接口
- `GET /api/test/health` - 健康检查
- `GET /api/test/hello` - 测试接口
- `GET /api/test/info` - 系统信息

### 用户接口(开发中)
- `POST /api/auth/sms/send` - 发送验证码
- `POST /api/auth/phone/login` - 手机号登录

### 诗词接口(开发中)
- `GET /api/poems/daily` - 每日一诗
- `GET /api/poems` - 诗词列表
- `GET /api/poems/{id}` - 诗词详情

更多接口正在开发中...

## 开发计划

### 第1天(已完成)
- ✅ 项目初始化
- ✅ 数据库设计(32张表)
- ✅ 触发器创建(14个)
- ✅ 基础配置类
- ✅ 基础工具类

### 第2天(计划中)
- ⏳ MyBatis Plus代码生成
- ⏳ 用户认证模块
- ⏳ 短信验证码功能

### 第3-10天(计划中)
- ⏳ 诗词模块
- ⏳ 论坛模块
- ⏳ 创作模块
- ⏳ 飞花令游戏
- ⏳ 成就系统

## 注意事项

1. **数据库字符集**: 必须使用 `utf8mb4`,支持存储emoji表情
2. **MySQL版本**: 建议使用 MySQL 8.0+,更好的全文索引支持
3. **JWT密钥**: 生产环境请修改 `application.yml` 中的 `jwt.secret`
4. **阿里云配置**: 生产环境需要配置真实的阿里云OSS和SMS密钥

## 贡献者

- Poetry Forum Team

## 许可证

Copyright © 2025 Poetry Forum Team. All rights reserved.