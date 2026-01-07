# ============================================================
# 诗词赏析平台 - 数据库初始化执行脚本
# 版本: v1.0
# 创建时间: 2025-12-30
# 执行顺序: 请按以下顺序依次执行
# ============================================================

# 使用说明:
# 1. 确保MySQL服务已启动
# 2. 在命令行进入database目录
# 3. 执行以下命令(Windows):
#    mysql -uroot -proot < 00_init_database.sql
#    mysql -uroot -proot < 01_create_tables.sql
#    mysql -uroot -proot < 02_create_triggers.sql
#    mysql -uroot -proot < 03_init_data.sql
# 4. 或者在MySQL客户端中依次source这些文件

# ============================================================
# 文件说明
# ============================================================

# 00_init_database.sql
# - 创建数据库 poetry_society
# - 设置字符集为 utf8mb4
# - 【必须首先执行】

# 01_create_tables.sql
# - 创建所有核心业务表
# - 包含: 用户表、诗词表、帖子表、评论表等所有表结构
# - 【必须执行】

# 02_create_triggers.sql
# - 创建所有触发器
# - 用于自动维护统计数据(如点赞数、评论数等)
# - 【必须执行,且在表创建之后执行】

# 03_init_data.sql
# - 初始化配置数据
# - 包含: 用户等级配置、词牌配置、成就配置、敏感词等
# - 【建议执行】

# ============================================================
# 已废弃的文件(不需要执行)
# ============================================================
# 以下文件已被整合到上面的文件中,不需要执行:
# - 02_poem_tables.sql (已整合到01_create_tables.sql)
# - 02_poem_alter_tables.sql (已整合到01_create_tables.sql)
# - 02_poem_sample_data.sql (诗词示例数据已包含在03_init_data.sql)
# - 02_create_poem_tables.sql (已整合到01_create_tables.sql)
# - 03_create_work_tables.sql (已整合到01_create_tables.sql)
# - 04_create_relation_tables.sql (已整合到01_create_tables.sql)
# - 05_create_triggers.sql (即02_create_triggers.sql)
# - 06_init_data.sql (即03_init_data.sql)

# ============================================================
# 执行验证
# ============================================================

# 执行完成后,可以使用以下SQL验证:
# USE poetry_society;
# SHOW TABLES;  -- 应该显示约30张表
# SELECT COUNT(*) FROM user_level_config;  -- 应该返回10
# SELECT COUNT(*) FROM cipai;  -- 应该返回20
# SELECT COUNT(*) FROM achievement_config;  -- 应该返回18
