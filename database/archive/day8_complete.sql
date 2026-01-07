-- ===================================================
-- Day 8: 用户关系与成就系统 - 完整数据库脚本
-- 创建时间: 2025-12-31
-- 包含: 关注、成就、通知、动态、黑名单、连续登录
-- ===================================================

USE poetry_forum;

-- ===================================================
-- 1. 用户关注关系表
-- ===================================================
DROP TABLE IF EXISTS `user_follow`;
SET NAMES utf8mb4;
CREATE TABLE `user_follow` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `follower_id` BIGINT NOT NULL COMMENT '关注者ID',
    `followee_id` BIGINT NOT NULL COMMENT '被关注者ID',
    `is_mutual` BOOLEAN DEFAULT FALSE COMMENT '是否互相关注',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_follower_followee` (`follower_id`, `followee_id`),
    KEY `idx_follower` (`follower_id`),
    KEY `idx_followee` (`followee_id`),
    CONSTRAINT `fk_follower` FOREIGN KEY (`follower_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_followee` FOREIGN KEY (`followee_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户关注关系表';

-- ===================================================
-- 2. 成就配置表
-- ===================================================
DROP TABLE IF EXISTS `achievement_config`;
SET NAMES utf8mb4;
CREATE TABLE `achievement_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `name` VARCHAR(100) NOT NULL COMMENT '成就名称',
    `description` VARCHAR(500) NOT NULL COMMENT '成就描述',
    `type` VARCHAR(50) NOT NULL COMMENT '成就类型: CREATION(创作), SOCIAL(社交), GAME(游戏), ACTIVITY(活跃)',
    `target_value` INT NOT NULL DEFAULT 0 COMMENT '达成条件(目标值)',
    `reward_points` INT NOT NULL DEFAULT 0 COMMENT '奖励积分',
    `icon_url` VARCHAR(500) COMMENT '图标URL',
    `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序顺序',
    `is_enabled` BOOLEAN DEFAULT TRUE COMMENT '是否启用',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_type` (`type`),
    KEY `idx_enabled` (`is_enabled`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成就配置表';

-- 插入初始成就配置数据
INSERT INTO `achievement_config` (`name`, `description`, `type`, `target_value`, `reward_points`, `sort_order`) VALUES
-- 创作类成就
('初试锋芒', '发布第1个作品', 'CREATION', 1, 10, 1),
('小有成就', '发布10个作品', 'CREATION', 10, 50, 2),
('著作等身', '发布50个作品', 'CREATION', 50, 200, 3),
('文学巨匠', '发布100个作品', 'CREATION', 100, 500, 4),

('论坛新人', '发布第1个帖子', 'CREATION', 1, 5, 5),
('活跃分子', '发布10个帖子', 'CREATION', 10, 30, 6),
('话题达人', '发布50个帖子', 'CREATION', 50, 100, 7),

-- 社交类成就
('初次关注', '关注第1个用户', 'SOCIAL', 1, 5, 8),
('社交达人', '关注20个用户', 'SOCIAL', 20, 30, 9),
('第一个粉丝', '获得第1个粉丝', 'SOCIAL', 1, 10, 10),
('人气之星', '获得100个粉丝', 'SOCIAL', 100, 200, 11),
('万人迷', '获得1000个粉丝', 'SOCIAL', 1000, 1000, 12),

('点赞之手', '点赞100次', 'SOCIAL', 100, 20, 13),
('评论达人', '评论100次', 'SOCIAL', 100, 30, 14),

-- 游戏类成就
('飞花令新手', '完成1局飞花令游戏', 'GAME', 1, 10, 15),
('飞花令达人', '完成10局飞花令游戏', 'GAME', 10, 50, 16),
('游戏高手', '完成50局飞花令游戏', 'GAME', 50, 150, 17),

-- 活跃类成就
('初次登录', '连续登录1天', 'ACTIVITY', 1, 5, 18),
('坚持不懈', '连续登录7天', 'ACTIVITY', 7, 50, 19),
('月度活跃', '连续登录30天', 'ACTIVITY', 30, 200, 20),
('百日坚守', '连续登录100天', 'ACTIVITY', 100, 1000, 21),

('积分新星', '积分达到100', 'ACTIVITY', 100, 20, 22),
('积分精英', '积分达到1000', 'ACTIVITY', 1000, 100, 23),
('等级达人', '等级达到5级', 'ACTIVITY', 5, 50, 24),
('等级大师', '等级达到10级', 'ACTIVITY', 10, 200, 25);

-- ===================================================
-- 3. 用户成就表
-- ===================================================
DROP TABLE IF EXISTS `user_achievement`;
SET NAMES utf8mb4;
CREATE TABLE `user_achievement` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `achievement_id` BIGINT NOT NULL COMMENT '成就配置ID',
    `progress` INT NOT NULL DEFAULT 0 COMMENT '当前进度值',
    `is_unlocked` BOOLEAN DEFAULT FALSE COMMENT '是否已解锁',
    `unlocked_at` DATETIME COMMENT '解锁时间',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_achievement` (`user_id`, `achievement_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_achievement_id` (`achievement_id`),
    KEY `idx_is_unlocked` (`is_unlocked`),
    CONSTRAINT `fk_ua_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_ua_achievement` FOREIGN KEY (`achievement_id`) REFERENCES `achievement_config` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户成就表';

-- ===================================================
-- 4. 通知表
-- ===================================================
DROP TABLE IF EXISTS `notification`;
SET NAMES utf8mb4;
CREATE TABLE `notification` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `receiver_id` BIGINT NOT NULL COMMENT '接收者ID',
    `sender_id` BIGINT COMMENT '发送者ID(可为空,系统通知)',
    `type` VARCHAR(50) NOT NULL COMMENT '通知类型: FOLLOW, LIKE, COMMENT, ACHIEVEMENT, SYSTEM',
    `title` VARCHAR(200) NOT NULL COMMENT '通知标题',
    `content` VARCHAR(1000) NOT NULL COMMENT '通知内容',
    `entity_type` VARCHAR(50) COMMENT '关联实体类型(POST, WORK, USER等)',
    `entity_id` BIGINT COMMENT '关联实体ID',
    `is_read` BOOLEAN DEFAULT FALSE COMMENT '是否已读',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_receiver_read` (`receiver_id`, `is_read`),
    KEY `idx_sender` (`sender_id`),
    KEY `idx_type` (`type`),
    KEY `idx_created_at` (`created_at`),
    CONSTRAINT `fk_notif_receiver` FOREIGN KEY (`receiver_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_notif_sender` FOREIGN KEY (`sender_id`) REFERENCES `user` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知表';

-- ===================================================
-- 5. 用户动态表
-- ===================================================
DROP TABLE IF EXISTS `user_activity`;
SET NAMES utf8mb4;
CREATE TABLE `user_activity` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `activity_type` VARCHAR(50) NOT NULL COMMENT '动态类型: PUBLISH_WORK, PUBLISH_POST, COMMENT, LIKE, FOLLOW, UNLOCK_ACHIEVEMENT',
    `description` VARCHAR(500) COMMENT '动态描述',
    `entity_type` VARCHAR(50) COMMENT '关联实体类型(WORK, POST, USER等)',
    `entity_id` BIGINT COMMENT '关联实体ID',
    `entity_title` VARCHAR(200) COMMENT '实体标题(冗余字段,便于展示)',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_activity_type` (`activity_type`),
    KEY `idx_created_at` (`created_at`),
    KEY `idx_entity` (`entity_type`, `entity_id`),
    CONSTRAINT `fk_activity_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户动态表';

-- ===================================================
-- 6. 用户黑名单表
-- ===================================================
DROP TABLE IF EXISTS `user_blacklist`;
SET NAMES utf8mb4;
CREATE TABLE `user_blacklist` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID(拉黑者)',
    `blocked_user_id` BIGINT NOT NULL COMMENT '被拉黑的用户ID',
    `reason` VARCHAR(500) COMMENT '拉黑原因',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_blocked` (`user_id`, `blocked_user_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_blocked_user_id` (`blocked_user_id`),
    CONSTRAINT `fk_bl_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_bl_blocked_user` FOREIGN KEY (`blocked_user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户黑名单表';

-- ===================================================
-- 7. 连续登录记录表
-- ===================================================
DROP TABLE IF EXISTS `login_streak`;
SET NAMES utf8mb4;
CREATE TABLE `login_streak` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `login_date` DATE NOT NULL COMMENT '登录日期',
    `current_streak` INT NOT NULL DEFAULT 1 COMMENT '当前连续登录天数',
    `max_streak` INT NOT NULL DEFAULT 1 COMMENT '最大连续登录天数',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_date` (`user_id`, `login_date`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_login_date` (`login_date`),
    CONSTRAINT `fk_ls_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='连续登录记录表';

-- ===================================================
-- 8. 更新用户表(添加新字段)
-- ===================================================

-- 检查并添加字段(如果不存在)
ALTER TABLE `user`
SET NAMES utf8mb4;
ADD COLUMN IF NOT EXISTS `following_count` INT NOT NULL DEFAULT 0 COMMENT '关注数' AFTER `exp`,
ADD COLUMN IF NOT EXISTS `followers_count` INT NOT NULL DEFAULT 0 COMMENT '粉丝数' AFTER `following_count`,
ADD COLUMN IF NOT EXISTS `works_count` INT NOT NULL DEFAULT 0 COMMENT '作品数' AFTER `followers_count`,
ADD COLUMN IF NOT EXISTS `posts_count` INT NOT NULL DEFAULT 0 COMMENT '帖子数' AFTER `works_count`,
ADD COLUMN IF NOT EXISTS `likes_count` INT NOT NULL DEFAULT 0 COMMENT '点赞数' AFTER `posts_count`,
ADD COLUMN IF NOT EXISTS `comments_count` INT NOT NULL DEFAULT 0 COMMENT '评论数' AFTER `likes_count`,
ADD COLUMN IF NOT EXISTS `games_count` INT NOT NULL DEFAULT 0 COMMENT '游戏数' AFTER `comments_count`,
ADD COLUMN IF NOT EXISTS `achievements_count` INT NOT NULL DEFAULT 0 COMMENT '成就数' AFTER `games_count`,
ADD COLUMN IF NOT EXISTS `login_streak` INT NOT NULL DEFAULT 0 COMMENT '连续登录天数' AFTER `achievements_count`,
ADD COLUMN IF NOT EXISTS `points` INT NOT NULL DEFAULT 0 COMMENT '积分' AFTER `login_streak`,
ADD COLUMN IF NOT EXISTS `last_login_time` DATETIME COMMENT '最后登录时间' AFTER `points`;

-- ===================================================
-- 9. 创建索引优化查询性能
-- ===================================================

-- 用户表索引
CREATE INDEX IF NOT EXISTS `idx_user_level` ON `user` (`level`);
CREATE INDEX IF NOT EXISTS `idx_user_points` ON `user` (`points` DESC);
CREATE INDEX IF NOT EXISTS `idx_user_last_login` ON `user` (`last_login_time` DESC);
CREATE INDEX IF NOT EXISTS `idx_user_followers` ON `user` (`followers_count` DESC);

-- ===================================================
-- 10. 创建视图方便查询
-- ===================================================

-- 用户统计视图
DROP VIEW IF EXISTS `v_user_stats`;
CREATE VIEW `v_user_stats` AS
SELECT
    u.id,
    u.username,
    u.nickname,
    u.level,
    u.points,
    u.following_count,
    u.followers_count,
    u.works_count,
    u.posts_count,
    u.likes_count,
    u.comments_count,
    u.games_count,
    u.achievements_count,
    u.login_streak,
    u.last_login_time,
    (SELECT COUNT(*) FROM user_achievement WHERE user_id = u.id AND is_unlocked = TRUE) as unlocked_achievements
FROM `user` u;

-- ===================================================
-- 完成
-- ===================================================
SELECT 'Day 8 数据库表创建完成!' AS message;
