@echo off
REM ============================================================================
REM 诗词赏析平台 - 数据库一键初始化脚本 (Windows)
REM ============================================================================

setlocal enabledelayedexpansion

set DB_NAME=poetry_society
set DB_USER=root

echo ========================================
echo   诗词赏析平台 - 数据库初始化
echo ========================================
echo.

REM 检查MySQL是否可用
where mysql >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未找到MySQL命令
    pause
    exit /b 1
)

echo 请输入MySQL密码:
set /p DB_PASS=

echo.
echo 测试数据库连接...
mysql -u %DB_USER% -p%DB_PASS% -e "SELECT 1;" >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 数据库连接失败
    pause
    exit /b 1
)
echo [成功] 数据库连接成功
echo.

REM 创建数据库
echo ===========================================
echo 步骤 1/6: 创建数据库
echo ===========================================
mysql -u %DB_USER% -p%DB_PASS% -e "DROP DATABASE IF EXISTS %DB_NAME%;"
mysql -u %DB_USER% -p%DB_PASS% -e "CREATE DATABASE %DB_NAME% CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
echo [成功] 数据库创建完成
echo.

REM 执行核心建表文件
echo ===========================================
echo 步骤 2/6: 创建核心表
echo ===========================================

mysql -u %DB_USER% -p%DB_PASS% < 01_create_database.sql
if %errorlevel% equ 0 (echo [成功] 用户系统表) else (echo [失败] 用户系统表)

mysql -u %DB_USER% -p%DB_PASS% %DB_NAME% < 02_create_poem_tables.sql
if %errorlevel% equ 0 (echo [成功] 诗词论坛表) else (echo [失败] 诗词论坛表)

mysql -u %DB_USER% -p%DB_PASS% %DB_NAME% < 03_create_work_tables.sql
if %errorlevel% equ 0 (echo [成功] 作品系统表) else (echo [失败] 作品系统表)

mysql -u %DB_USER% -p%DB_PASS% %DB_NAME% < 04_create_relation_tables.sql
if %errorlevel% equ 0 (echo [成功] 关系系统表) else (echo [失败] 关系系统表)

mysql -u %DB_USER% -p%DB_PASS% %DB_NAME% < 05_create_triggers.sql
if %errorlevel% equ 0 (echo [成功] 触发器) else (echo [失败] 触发器)
echo.

REM 社交功能模块
echo ===========================================
echo 步骤 3/6: 社交功能模块
echo ===========================================

mysql -u %DB_USER% -p%DB_PASS% %DB_NAME% < 06_social_features.sql
if %errorlevel% equ 0 (echo [成功] 成就/通知/社交) else (echo [跳过] 成就/通知/社交)
echo.

REM 飞花令游戏模块
echo ===========================================
echo 步骤 4/6: 飞花令游戏
echo ===========================================

mysql -u %DB_USER% -p%DB_PASS% %DB_NAME% < flying_flower_complete.sql
if %errorlevel% equ 0 (echo [成功] 飞花令游戏) else (echo [跳过] 飞花令游戏)
echo.

REM 性能优化
echo ===========================================
echo 步骤 5/6: 性能优化
echo ===========================================

mysql -u %DB_USER% -p%DB_PASS% %DB_NAME% < 07_performance_indexes.sql
if %errorlevel% equ 0 (echo [成功] 性能索引) else (echo [跳过] 性能索引)
echo.

REM 导入初始化数据
echo ===========================================
echo 步骤 6/6: 初始化数据
echo ===========================================

mysql -u %DB_USER% -p%DB_PASS% %DB_NAME% < 06_init_data.sql
if %errorlevel% equ 0 (echo [成功] 基础数据) else (echo [跳过] 基础数据)

mysql -u %DB_USER% -p%DB_PASS% %DB_NAME% < 04_init_poem_samples.sql
if %errorlevel% equ 0 (echo [成功] 示例诗词) else (echo [跳过] 示例诗词)

mysql -u %DB_USER% -p%DB_PASS% %DB_NAME% < insert_cipai_data.sql
if %errorlevel% equ 0 (echo [成功] 词牌数据) else (echo [跳过] 词牌数据)

mysql -u %DB_USER% -p%DB_PASS% %DB_NAME% < insert_test_forum_data.sql
if %errorlevel% equ 0 (echo [成功] 测试数据) else (echo [跳过] 测试数据)
echo.

echo ===========================================
echo 数据库初始化完成！
echo ===========================================
mysql -u %DB_USER% -p%DB_PASS% %DB_NAME% -e "SELECT COUNT(*) AS table_count FROM information_schema.TABLES WHERE TABLE_SCHEMA = '%DB_NAME%';"
echo.

echo ========================================
echo   初始化成功完成！
echo ========================================
echo.
echo 数据库名: %DB_NAME%
echo 字符集: utf8mb4
echo.
echo 下一步:
echo 1. 修改 application.yml 中的数据库配置
echo 2. 启动应用程序
echo.
pause
