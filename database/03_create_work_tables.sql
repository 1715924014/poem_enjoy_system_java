-- ============================================================
-- 诗词赏析平台 - 创作与飞花令相关表
-- ============================================================

USE poetry_society;

-- ============================================================
-- 创作相关表
-- ============================================================

-- 作品表
DROP TABLE IF EXISTS `work`;
SET NAMES utf8mb4;
CREATE TABLE `work` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '作品ID',
  `user_id` BIGINT NOT NULL COMMENT '作者ID',
  `title` VARCHAR(100) NOT NULL COMMENT '标题',
  `content` TEXT NOT NULL COMMENT '内容',
  `cipai` VARCHAR(50) COMMENT '词牌名',
  `category` VARCHAR(50) COMMENT '分类',
  `status` VARCHAR(20) NOT NULL DEFAULT 'draft' COMMENT '状态：draft-草稿 published-已发布',
  `like_count` INT DEFAULT 0 COMMENT '点赞数',
  `comment_count` INT DEFAULT 0 COMMENT '评论数',
  `collect_count` INT DEFAULT 0 COMMENT '收藏数',
  `view_count` INT DEFAULT 0 COMMENT '浏览数',
  `published_at` DATETIME COMMENT '发布时间',
  `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`user_id`) REFERENCES `user`(`id`),
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_status` (`status`),
  INDEX `idx_published_at` (`published_at`),
  INDEX `idx_user_status` (`user_id`, `status`, `published_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作品表';

-- ============================================================
-- 飞花令相关表
-- ============================================================

-- 飞花令游戏表
DROP TABLE IF EXISTS `flying_flower_game`;
SET NAMES utf8mb4;
CREATE TABLE `flying_flower_game` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '游戏ID',
  `keyword` VARCHAR(10) NOT NULL COMMENT '关键字',
  `mode` VARCHAR(20) NOT NULL COMMENT '模式：ai-人机 pvp-玩家对战',
  `room_code` VARCHAR(20) UNIQUE COMMENT '房间号（PVP模式）',
  `status` VARCHAR(20) NOT NULL DEFAULT 'waiting' COMMENT '状态：waiting-等待 playing-进行中 finished-已结束',
  `current_round` INT DEFAULT 0 COMMENT '当前回合数',
  `current_player_id` BIGINT COMMENT '当前出招玩家ID',
  `winner_id` BIGINT COMMENT '获胜者ID',
  `finish_reason` VARCHAR(50) COMMENT '结束原因：timeout-超时 surrender-认输 normal-正常结束',
  `started_at` DATETIME COMMENT '开始时间',
  `finished_at` DATETIME COMMENT '结束时间',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX `idx_status` (`status`),
  INDEX `idx_room_code` (`room_code`),
  INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='飞花令游戏表';

-- 飞花令玩家表
DROP TABLE IF EXISTS `flying_flower_player`;
SET NAMES utf8mb4;
CREATE TABLE `flying_flower_player` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `game_id` BIGINT NOT NULL COMMENT '游戏ID',
  `user_id` BIGINT COMMENT '用户ID（AI为NULL）',
  `player_type` VARCHAR(20) NOT NULL COMMENT '玩家类型：human-人类 ai-AI',
  `player_name` VARCHAR(50) NOT NULL COMMENT '玩家名称',
  `avatar` VARCHAR(255) COMMENT '头像',
  `turn_order` TINYINT COMMENT '出招顺序（0或1）',
  `is_winner` TINYINT DEFAULT 0 COMMENT '是否获胜',
  `score` INT DEFAULT 0 COMMENT '得分',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`game_id`) REFERENCES `flying_flower_game`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`user_id`) REFERENCES `user`(`id`),
  INDEX `idx_game_id` (`game_id`),
  INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='飞花令玩家表';

-- 飞花令回合表
DROP TABLE IF EXISTS `flying_flower_round`;
SET NAMES utf8mb4;
CREATE TABLE `flying_flower_round` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `game_id` BIGINT NOT NULL,
  `round_number` INT NOT NULL,
  `player_id` BIGINT NOT NULL COMMENT '玩家ID（flying_flower_player表）',
  `content` VARCHAR(500) NOT NULL,
  `poem_source` VARCHAR(200),
  `is_valid` TINYINT DEFAULT 1,
  `validation_msg` VARCHAR(200),
  `response_time` INT,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`game_id`) REFERENCES `flying_flower_game`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`player_id`) REFERENCES `flying_flower_player`(`id`) ON DELETE CASCADE,
  INDEX `idx_game_id` (`game_id`),
  INDEX `idx_round_number` (`round_number`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='飞花令回合表';

-- 飞花令排行榜表
DROP TABLE IF EXISTS `flying_flower_leaderboard`;
SET NAMES utf8mb4;
CREATE TABLE `flying_flower_leaderboard` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `period` VARCHAR(20) NOT NULL COMMENT '周期：daily-日 weekly-周 monthly-月 all-总',
  `period_key` VARCHAR(20) NOT NULL COMMENT '周期键（如：2025-12-26）',
  `wins` INT DEFAULT 0 COMMENT '胜场数',
  `losses` INT DEFAULT 0 COMMENT '败场数',
  `max_rounds` INT DEFAULT 0 COMMENT '最高连胜回合数',
  `total_rounds` INT DEFAULT 0 COMMENT '总回合数',
  `rank` INT COMMENT '排名',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`user_id`) REFERENCES `user`(`id`),
  UNIQUE KEY `uk_user_period` (`user_id`, `period`, `period_key`),
  INDEX `idx_period_rank` (`period`, `period_key`, `rank`),
  INDEX `idx_period_rank_score` (`period`, `period_key`, `rank`, `max_rounds`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='飞花令排行榜表';