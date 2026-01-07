# 数据库SQL文件使用指南

## 🚀 快速开始

### 一键初始化（推荐）

**Windows:**
```cmd
init_all.bat
```

**Linux/Mac:**
```bash
chmod +x init_all.sh
./init_all.sh
```

### 手动执行

```bash
# 1. 创建数据库
mysql -u root -p < 01_create_database.sql

# 2. 创建核心表（按顺序）
mysql -u root -p poetry_society < 02_create_poem_tables.sql
mysql -u root -p poetry_society < 03_create_work_tables.sql
mysql -u root -p poetry_society < 04_create_relation_tables.sql
mysql -u root -p poetry_society < 05_create_triggers.sql

# 3. 社交功能（可选）
mysql -u root -p poetry_society < 06_social_features.sql

# 4. 飞花令游戏（可选）
mysql -u root -p poetry_society < flying_flower_complete.sql

# 5. 性能优化（可选）
mysql -u root -p poetry_society < 07_performance_indexes.sql

# 6. 导入数据
mysql -u root -p poetry_society < 06_init_data.sql
mysql -u root -p poetry_society < 04_init_poem_samples.sql
mysql -u root -p poetry_society < insert_cipai_data.sql
mysql -u root -p poetry_society < insert_test_forum_data.sql
```

---

## 📁 文件说明

### 核心建表（必须）

| 文件 | 说明 |
|------|------|
| 01_create_database.sql | 用户系统（5张表） |
| 02_create_poem_tables.sql | 诗词+论坛（5张表） |
| 03_create_work_tables.sql | 作品系统（1张表） |
| 04_create_relation_tables.sql | 关系系统（3张表） |
| 05_create_triggers.sql | 触发器 |

### 功能模块（可选）

| 文件 | 说明 |
|------|------|
| 06_social_features.sql | 成就/通知/社交（6张表） |
| flying_flower_complete.sql | 飞花令游戏（4张表） |
| 07_performance_indexes.sql | 性能索引 |

### 初始化数据

| 文件 | 说明 |
|------|------|
| 06_init_data.sql | 用户等级配置 |
| 04_init_poem_samples.sql | 示例诗词 |
| insert_cipai_data.sql | 词牌数据 |
| insert_test_forum_data.sql | 测试数据 |

### Archive归档

`archive/` 目录包含扩展功能：
- day9_* - 举报、操作日志、系统配置、内容审核
- 如需使用，直接执行：`mysql -u root -p poetry_society < archive/day9_operation_log.sql`

---

## 📊 数据库结构

**核心表**: 18张
- 用户系统: 5张
- 诗词系统: 3张
- 论坛系统: 2张
- 作品系统: 1张
- 关系系统: 3张
- 飞花令: 4张

**扩展表（archive）**: 约6张

---

## ⚙️ 配置

修改 `application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/poetry_society?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: your_password
```

**数据库参数**:
- 名称: `poetry_society`
- 字符集: `utf8mb4`
- 引擎: `InnoDB`

---

## 🔧 常用操作

### 查看表
```sql
SHOW TABLES;
DESC user;
```

### 备份
```bash
mysqldump -u root -p poetry_society > backup.sql
```

### 恢复
```bash
mysql -u root -p poetry_society < backup.sql
```

### 重置
```bash
mysql -u root -p -e "DROP DATABASE IF EXISTS poetry_society;"
# 然后重新初始化
```

---

## ⚠️ 注意事项

1. **执行顺序**: 01→02→03→04→05 按顺序执行
2. **MySQL版本**: 5.7+
3. **字符集**: utf8mb4
4. **外键**: 已启用

---

## 🐛 故障排查

### Unknown database
```sql
CREATE DATABASE poetry_society CHARACTER SET utf8mb4;
```

### 外键失败
- 检查是否按顺序执行
- 确保被引用的表已创建

### 字符乱码
```sql
ALTER DATABASE poetry_society CHARACTER SET = utf8mb4;
```

---

**最后更新**: 2025-01-07
