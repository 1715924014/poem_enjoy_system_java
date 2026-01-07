#!/bin/bash

# ============================================================================
# 诗词赏析平台 - 数据库一键初始化脚本
# ============================================================================

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

# 数据库配置
DB_NAME="poetry_society"
DB_USER="root"

echo "========================================"
echo "  诗词赏析平台 - 数据库初始化"
echo "========================================"
echo ""

# 检查MySQL
if ! command -v mysql &> /dev/null; then
    echo -e "${RED}错误: 未找到MySQL命令${NC}"
    exit 1
fi

# 获取密码
echo -e "${YELLOW}请输入MySQL密码:${NC}"
read -s DB_PASS
echo ""

# 测试连接
echo "测试数据库连接..."
mysql -u $DB_USER -p$DB_PASS -e "SELECT 1;" > /dev/null 2>&1
if [ $? -ne 0 ]; then
    echo -e "${RED}错误: 数据库连接失败${NC}"
    exit 1
fi
echo -e "${GREEN}数据库连接成功${NC}"
echo ""

# 创建数据库
echo "=========================================="
echo "步骤 1/6: 创建数据库"
echo "=========================================="
mysql -u $DB_USER -p$DB_PASS -e "DROP DATABASE IF EXISTS $DB_NAME;"
mysql -u $DB_USER -p$DB_PASS -e "CREATE DATABASE $DB_NAME CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
echo -e "${GREEN}✓ 数据库创建完成${NC}"
echo ""

# 核心表
echo "=========================================="
echo "步骤 2/6: 创建核心表"
echo "=========================================="
mysql -u $DB_USER -p$DB_PASS < 01_create_database.sql && echo -e "${GREEN}✓ 用户系统表${NC}" || echo -e "${RED}✗ 用户系统表${NC}"
mysql -u $DB_USER -p$DB_PASS $DB_NAME < 02_create_poem_tables.sql && echo -e "${GREEN}✓ 诗词论坛表${NC}" || echo -e "${RED}✗ 诗词论坛表${NC}"
mysql -u $DB_USER -p$DB_PASS $DB_NAME < 03_create_work_tables.sql && echo -e "${GREEN}✓ 作品系统表${NC}" || echo -e "${RED}✗ 作品系统表${NC}"
mysql -u $DB_USER -p$DB_PASS $DB_NAME < 04_create_relation_tables.sql && echo -e "${GREEN}✓ 关系系统表${NC}" || echo -e "${RED}✗ 关系系统表${NC}"
mysql -u $DB_USER -p$DB_PASS $DB_NAME < 05_create_triggers.sql && echo -e "${GREEN}✓ 触发器${NC}" || echo -e "${RED}✗ 触发器${NC}"
echo ""

# 社交功能
echo "=========================================="
echo "步骤 3/6: 社交功能模块"
echo "=========================================="
mysql -u $DB_USER -p$DB_PASS $DB_NAME < 06_social_features.sql && echo -e "${GREEN}✓ 成就/通知/社交${NC}" || echo -e "${YELLOW}⚠ 跳过成就/通知/社交${NC}"
echo ""

# 飞花令游戏
echo "=========================================="
echo "步骤 4/6: 飞花令游戏"
echo "=========================================="
mysql -u $DB_USER -p$DB_PASS $DB_NAME < flying_flower_complete.sql && echo -e "${GREEN}✓ 飞花令游戏${NC}" || echo -e "${YELLOW}⚠ 跳过飞花令游戏${NC}"
echo ""

# 性能优化
echo "=========================================="
echo "步骤 5/6: 性能优化"
echo "=========================================="
mysql -u $DB_USER -p$DB_PASS $DB_NAME < 07_performance_indexes.sql && echo -e "${GREEN}✓ 性能索引${NC}" || echo -e "${YELLOW}⚠ 跳过性能索引${NC}"
echo ""

# 初始化数据
echo "=========================================="
echo "步骤 6/6: 初始化数据"
echo "=========================================="
mysql -u $DB_USER -p$DB_PASS $DB_NAME < 06_init_data.sql && echo -e "${GREEN}✓ 基础数据${NC}" || echo -e "${YELLOW}⚠ 跳过基础数据${NC}"
mysql -u $DB_USER -p$DB_PASS $DB_NAME < 04_init_poem_samples.sql && echo -e "${GREEN}✓ 示例诗词${NC}" || echo -e "${YELLOW}⚠ 跳过示例诗词${NC}"
mysql -u $DB_USER -p$DB_PASS $DB_NAME < insert_cipai_data.sql && echo -e "${GREEN}✓ 词牌数据${NC}" || echo -e "${YELLOW}⚠ 跳过词牌数据${NC}"
mysql -u $DB_USER -p$DB_PASS $DB_NAME < insert_test_forum_data.sql && echo -e "${GREEN}✓ 测试数据${NC}" || echo -e "${YELLOW}⚠ 跳过测试数据${NC}"
echo ""

# 统计
echo "=========================================="
echo "数据库初始化完成！"
echo "=========================================="
mysql -u $DB_USER -p$DB_PASS $DB_NAME -e "SELECT COUNT(*) AS table_count FROM information_schema.TABLES WHERE TABLE_SCHEMA = '$DB_NAME';"
echo ""

echo -e "${GREEN}========================================"
echo "  初始化成功完成！"
echo "========================================${NC}"
echo ""
echo "数据库名: $DB_NAME"
echo "字符集: utf8mb4"
echo ""
echo "下一步:"
echo "1. 修改 application.yml 中的数据库配置"
echo "2. 启动应用程序"
echo ""
