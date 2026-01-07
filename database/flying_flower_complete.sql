-- ============================================================================
-- 飞花令游戏模块 - 完整数据库脚本
-- ============================================================================
-- 创建时间: 2025-12-31
-- 说明: 这是一个完整的、可重复执行的飞花令游戏模块数据库脚本
-- 使用方法: mysql -u root -p poetry_forum < flying_flower_complete.sql
-- ============================================================================

-- 设置字符集
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================================
-- 第一部分: 删除旧表(如果存在) - 用于全新安装或重置
-- ============================================================================
 DROP TABLE IF EXISTS `flying_flower_leaderboard`;
 DROP TABLE IF EXISTS `flying_flower_round`;
 DROP TABLE IF EXISTS `flying_flower_player`;
 DROP TABLE IF EXISTS `flying_flower_game`;
-- 注意: 如果需要保留数据,请注释掉上面的DROP语句

-- ============================================================================
-- 第二部分: 创建飞花令游戏表
-- ============================================================================

CREATE TABLE IF NOT EXISTS `flying_flower_game` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '游戏ID',
    `mode` VARCHAR(20) NOT NULL COMMENT '游戏模式: ai=人机对战, pvp=玩家对战',
    `status` VARCHAR(20) NOT NULL COMMENT '游戏状态: waiting=等待玩家, playing=进行中, finished=已结束',
    `keyword` VARCHAR(10) NOT NULL COMMENT '关键字(单个汉字)',
    `room_code` VARCHAR(10) DEFAULT NULL COMMENT '房间号(PVP模式使用)',
    `current_round` INT DEFAULT 1 COMMENT '当前回合数',
    `current_player_id` BIGINT DEFAULT NULL COMMENT '当前出招玩家ID(AI为NULL)',
    `winner_id` BIGINT DEFAULT NULL COMMENT '获胜者ID',
    `finish_reason` VARCHAR(50) DEFAULT NULL COMMENT '结束原因: invalid_poem/timeout/surrender/max_rounds',
    `started_at` DATETIME DEFAULT NULL COMMENT '游戏开始时间',
    `finished_at` DATETIME DEFAULT NULL COMMENT '游戏结束时间',
    `last_action_time` DATETIME DEFAULT NULL COMMENT '最后操作时间(用于超时判定)',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_room_code` (`room_code`),
    KEY `idx_status` (`status`),
    KEY `idx_mode_status` (`mode`, `status`),
    KEY `idx_created_at` (`created_at`),
    KEY `idx_last_action_time` (`last_action_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='飞花令游戏表';

-- ============================================================================
-- 第三部分: 创建飞花令游戏玩家表
-- ============================================================================

CREATE TABLE IF NOT EXISTS `flying_flower_player` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '玩家ID',
    `game_id` BIGINT NOT NULL COMMENT '游戏ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID(AI为NULL)',
    `is_ai` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否为AI玩家',
    `turn_order` INT NOT NULL COMMENT '出招顺序(0先手,1后手)',
    `wins` INT DEFAULT 0 COMMENT '胜利场次',
    `losses` INT DEFAULT 0 COMMENT '失败场次',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_game_id` (`game_id`),
    KEY `idx_user_id` (`user_id`),
    UNIQUE KEY `uk_game_user` (`game_id`, `user_id`),
    FOREIGN KEY (`game_id`) REFERENCES `flying_flower_game`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='飞花令游戏玩家表';

-- ============================================================================
-- 第四部分: 创建飞花令游戏回合表
-- ============================================================================

CREATE TABLE IF NOT EXISTS `flying_flower_round` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '回合ID',
    `game_id` BIGINT NOT NULL COMMENT '游戏ID',
    `round_number` INT NOT NULL COMMENT '回合数',
    `player_id` BIGINT DEFAULT NULL COMMENT '玩家ID(AI为NULL)',
    `is_ai` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否为AI玩家',
    `content` TEXT NOT NULL COMMENT '提交的诗句内容',
    `is_valid` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '诗句是否有效',
    `poem_id` BIGINT DEFAULT NULL COMMENT '诗词ID(如果来自诗词库)',
    `poem_title` VARCHAR(100) DEFAULT NULL COMMENT '诗词标题',
    `poem_author` VARCHAR(50) DEFAULT NULL COMMENT '诗词作者',
    `poem_dynasty` VARCHAR(20) DEFAULT NULL COMMENT '诗词朝代',
    `invalid_reason` VARCHAR(200) DEFAULT NULL COMMENT '验证失败原因',
    `duration` INT DEFAULT NULL COMMENT '回合耗时(秒)',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_game_id` (`game_id`),
    KEY `idx_round_number` (`game_id`, `round_number`),
    KEY `idx_player_id` (`player_id`),
    KEY `idx_created_at` (`created_at`),
    FOREIGN KEY (`game_id`) REFERENCES `flying_flower_game`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='飞花令游戏回合表';

-- ============================================================================
-- 第五部分: 创建飞花令排行榜表
-- ============================================================================

CREATE TABLE IF NOT EXISTS `flying_flower_leaderboard` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '排行榜ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `period` VARCHAR(20) NOT NULL COMMENT '周期: daily/weekly/monthly/all',
    `period_key` VARCHAR(20) NOT NULL COMMENT '周期键: YYYY-MM-DD/YYYY-Www/YYYY-MM/all',
    `wins` INT DEFAULT 0 COMMENT '胜场数',
    `losses` INT DEFAULT 0 COMMENT '败场数',
    `max_rounds` INT DEFAULT 0 COMMENT '最高回合数',
    `total_rounds` INT DEFAULT 0 COMMENT '总回合数',
    `rank` INT DEFAULT NULL COMMENT '排名',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_period` (`user_id`, `period`, `period_key`),
    KEY `idx_period_rank` (`period`, `period_key`, `rank`),
    KEY `idx_user_id` (`user_id`),
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='飞花令排行榜表';

-- ============================================================================
-- 第六部分: 为已存在的表添加缺失字段(兼容性更新)
-- ============================================================================

-- 检查并添加 last_action_time 字段到 flying_flower_game 表
-- 使用存储过程来安全地添加字段(如果不存在)
DELIMITER $$

DROP PROCEDURE IF EXISTS add_column_if_not_exists$$

CREATE PROCEDURE add_column_if_not_exists()
BEGIN
    -- 检查 last_action_time 字段是否存在
    IF NOT EXISTS (
        SELECT * FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'flying_flower_game'
          AND COLUMN_NAME = 'last_action_time'
    ) THEN
        -- 字段不存在,添加字段
        ALTER TABLE `flying_flower_game`
        ADD COLUMN `last_action_time` DATETIME DEFAULT NULL
        COMMENT '最后操作时间(用于超时判定)'
        AFTER `finished_at`;

        -- 添加索引
        CREATE INDEX `idx_last_action_time` ON `flying_flower_game`(`last_action_time`);

        SELECT '字段 last_action_time 添加成功' AS result;
    ELSE
        SELECT '字段 last_action_time 已存在,无需添加' AS result;
    END IF;
END$$

DELIMITER ;

-- 执行存储过程
CALL add_column_if_not_exists();

-- 删除临时存储过程
DROP PROCEDURE IF EXISTS add_column_if_not_exists;

-- ============================================================================
-- 第七部分: 添加updated_at字段到player表(如果不存在)
-- ============================================================================

DELIMITER $$

DROP PROCEDURE IF EXISTS add_player_updated_at$$

CREATE PROCEDURE add_player_updated_at()
BEGIN
    IF NOT EXISTS (
        SELECT * FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'flying_flower_player'
          AND COLUMN_NAME = 'updated_at'
    ) THEN
        ALTER TABLE `flying_flower_player`
        ADD COLUMN `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP
        COMMENT '更新时间'
        AFTER `created_at`;

        SELECT '字段 updated_at 添加到 player 表成功' AS result;
    ELSE
        SELECT '字段 updated_at 已存在于 player 表' AS result;
    END IF;
END$$

DELIMITER ;

CALL add_player_updated_at();
DROP PROCEDURE IF EXISTS add_player_updated_at;

-- ============================================================================
-- 第八部分: 验证表结构
-- ============================================================================

SELECT '========== 表结构验证 ==========' AS '';

-- 查看 flying_flower_game 表结构
SELECT 'flying_flower_game 表结构:' AS '';
DESC flying_flower_game;

SELECT '' AS '';
SELECT 'flying_flower_player 表结构:' AS '';
DESC flying_flower_player;

SELECT '' AS '';
SELECT 'flying_flower_round 表结构:' AS '';
DESC flying_flower_round;

SELECT '' AS '';
SELECT 'flying_flower_leaderboard 表结构:' AS '';
DESC flying_flower_leaderboard;

-- ============================================================================
-- 第九部分: 恢复外键检查
-- ============================================================================

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================================
-- 执行完成
-- ============================================================================

SELECT '========================================' AS '';
SELECT '飞花令游戏模块数据库初始化完成!' AS result;
SELECT '========================================' AS '';
SELECT '创建的表:' AS '';
SELECT CONCAT('- flying_flower_game (', COUNT(*), ' 条记录)') AS result FROM flying_flower_game
UNION ALL
SELECT CONCAT('- flying_flower_player (', COUNT(*), ' 条记录)') FROM flying_flower_player
UNION ALL
SELECT CONCAT('- flying_flower_round (', COUNT(*), ' 条记录)') FROM flying_flower_round
UNION ALL
SELECT CONCAT('- flying_flower_leaderboard (', COUNT(*), ' 条记录)') FROM flying_flower_leaderboard;
