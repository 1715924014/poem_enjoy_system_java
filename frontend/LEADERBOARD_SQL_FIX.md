# 飞花令排行榜 SQL 错误修复

## 错误信息

```
SQLSyntaxErrorException: You have an error in your SQL syntax; check the manual that corresponds to your MySQL server version for the right syntax to use near ',created_at,updated_at  FROM flying_flower_leaderboard
```

## 根本原因

### 问题 1: 表结构不一致

数据库中存在两个不同的表结构定义：

**文件 1**: `database/03_create_work_tables.sql` (缺少 created_at)
```sql
CREATE TABLE `flying_flower_leaderboard` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `period` VARCHAR(20) NOT NULL,
  `period_key` VARCHAR(20) NOT NULL,
  `wins` INT DEFAULT 0,
  `losses` INT DEFAULT 0,
  `max_rounds` INT DEFAULT 0,
  `total_rounds` INT DEFAULT 0,
  `rank` INT,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  -- ❌ 缺少 created_at 字段！
  ...
)
```

**文件 2**: `database/create_flying_flower_tables.sql` (完整)
```sql
CREATE TABLE IF NOT EXISTS `flying_flower_leaderboard` (
  ...
  `rank` INT DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,  -- ✅ 有此字段
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  ...
)
```

**Java 实体类**: `FlyingFlowerLeaderboard.java`
```java
@TableField("created_at")
private LocalDateTime createdAt;  // ✅ 实体类有此字段

@TableField("updated_at")
private LocalDateTime updatedAt;
```

当 MyBatis-Plus 尝试生成 SELECT 语句时：
- 它会读取实体类的所有字段
- 尝试生成 `SELECT id,user_id,...,rank,created_at,updated_at FROM ...`
- 但如果数据库表中缺少 `created_at` 字段，会导致字段顺序错乱
- 结果生成错误的 SQL: `SELECT ... ,created_at,updated_at FROM` (缺少字段名)

### 问题 2: period 参数值错误

前端现在发送的 `period="week"`，但数据库中存储的是 `weekly`。

## 修复步骤

### 步骤 1: 修复数据库表结构

连接到 MySQL 数据库并执行以下 SQL：

```bash
# 方式1: 使用 MySQL 客户端
mysql -u root -p poetry_forum < database/fix_flying_flower_leaderboard.sql

# 方式2: 使用 Docker
docker exec -i poetry-mysql mysql -u root -proot poetry_forum < database/fix_flying_flower_leaderboard.sql

# 方式3: 手动执行 SQL
```

手动执行 SQL（推荐）：
```sql
USE poetry_forum;

-- 检查当前表结构
DESC flying_flower_leaderboard;

-- 如果缺少 created_at 字段，添加它
ALTER TABLE `flying_flower_leaderboard`
ADD COLUMN `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间' AFTER `rank`;

-- 验证修复结果
DESC flying_flower_leaderboard;

-- 应该看到以下字段：
-- id, user_id, period, period_key, wins, losses, max_rounds, total_rounds, rank, created_at, updated_at
```

### 步骤 2: 重启后端服务

修复表结构后，重启后端服务让修改生效：

```bash
# 停止后端
# 停止 Spring Boot 应用

# 重新启动
mvn spring-boot:run
```

### 步骤 3: 刷新前端页面

强制刷新前端页面（清除缓存）：

- Windows/Linux: `Ctrl + Shift + R` 或 `Ctrl + F5`
- Mac: `Cmd + Shift + R`

## 验证修复

### 1. 检查表结构

```sql
USE poetry_forum;
DESC flying_flower_leaderboard;
```

**预期输出**:
```
+-------------+-------------+------+-----+-------------------+-----------------------------+
| Field       | Type        | Null | Key | Default           | Extra                       |
+-------------+-------------+------+-----+-------------------+-----------------------------+
| id          | bigint      | NO   | PRI | NULL              | auto_increment              |
| user_id     | bigint      | NO   | MUL | NULL              |                             |
| period      | varchar(20) | NO   | MUL | NULL              |                             |
| period_key  | varchar(20) | NO   |     | NULL              |                             |
| wins        | int         | YES  |     | 0                 |                             |
| losses      | int         | YES  |     | 0                 |                             |
| max_rounds  | int         | YES  |     | 0                 |                             |
| total_rounds| int         | YES  |     | 0                 |                             |
| rank        | int         | YES  |     | NULL              |                             |
| created_at  | datetime    | NO   |     | CURRENT_TIMESTAMP |                             |
| updated_at  | datetime    | YES  |     | CURRENT_TIMESTAMP | on update CURRENT_TIMESTAMP   |
+-------------+-------------+------+-----+-------------------+-----------------------------+
```

### 2. 测试 API

使用 curl 测试排行榜接口：

```bash
# 测试总榜
curl -X GET "http://localhost:8080/api/flying-flower/games/leaderboard?period=all&limit=10"

# 测试周榜（前端已映射为 weekly）
curl -X GET "http://localhost:8080/api/flying-flower/games/leaderboard?period=weekly&limit=10"

# 测试月榜（前端已映射为 monthly）
curl -X GET "http://localhost:8080/api/flying-flower/games/leaderboard?period=monthly&limit=10"
```

**预期返回**:
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "rank": 1,
      "user": {
        "id": 1,
        "username": "诗友001",
        "avatar": null,
        "level": 1
      },
      "wins": 10,
      "losses": 2,
      "maxRounds": 15,
      "totalRounds": 150
    }
  ]
}
```

## 预防措施

### 1. 统一表结构定义

将所有表定义统一到 `database/create_flying_flower_tables.sql`，删除过时的定义。

### 2. 添加数据库迁移脚本

创建 `database/migrations/` 目录，按版本管理数据库变更：

```
database/
  migrations/
    V1__create_flying_flower_tables.sql
    V2__fix_leaderboard_created_at.sql  -- 修复脚本
    V3__add_indexes.sql
```

### 3. 使用 Flyway 或 Liquibase

集成数据库迁移工具，自动管理表结构变更：

```xml
<!-- pom.xml -->
<dependency>
  <groupId>org.flywaydb</groupId>
  <artifactId>flyway-core</artifactId>
</dependency>
<dependency>
  <groupId>org.flywaydb</groupId>
  <artifactId>flyway-mysql</artifactId>
</dependency>
```

## 相关文件

- ✅ `database/fix_flying_flower_leaderboard.sql` - 表结构修复脚本
- ✅ `services/flying-flower.service.ts` - 前端参数映射（已修复）
- ✅ `entity/FlyingFlowerLeaderboard.java` - 实体类（正确）
- ❌ `database/03_create_work_tables.sql` - 旧表定义（缺少 created_at）

## 总结

1. **立即执行** `database/fix_flying_flower_leaderboard.sql` 修复表结构
2. **重启后端** 让修改生效
3. **刷新前端** 清除缓存
4. **验证** 排行榜是否正常显示

修复完成后，飞花令广场的排行榜应该能正常加载了！🎉

---

**修复时间**: 2025-12-31
**修复人**: Claude
**影响范围**: 飞花令排行榜功能
