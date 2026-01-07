-- ============================================================
-- 诗词赏析平台 - 关系与互动表
-- ============================================================

USE poetry_society;

-- 关注关系表
DROP TABLE IF EXISTS `user_follow`;
SET NAMES utf8mb4;
CREATE TABLE `user_follow` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `follower_id` BIGINT NOT NULL COMMENT '关注者ID',
  `following_id` BIGINT NOT NULL COMMENT '被关注者ID',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`follower_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`following_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
  UNIQUE KEY `uk_follow` (`follower_id`, `following_id`),
  INDEX `idx_follower` (`follower_id`),
  INDEX `idx_following` (`following_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='关注关系表';

-- 收藏表（统一管理诗词、帖子、作品收藏）
DROP TABLE IF EXISTS `collection`;
SET NAMES utf8mb4;
CREATE TABLE `collection` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `target_type` VARCHAR(20) NOT NULL COMMENT '收藏类型：poem-诗词 post-帖子 work-作品',
  `target_id` BIGINT NOT NULL COMMENT '目标ID',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
  UNIQUE KEY `uk_collection` (`user_id`, `target_type`, `target_id`),
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_target` (`target_type`, `target_id`),
  INDEX `idx_user_type` (`user_id`, `target_type`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

-- 点赞表（统一管理帖子、评论、作品点赞）
DROP TABLE IF EXISTS `like_record`;
SET NAMES utf8mb4;
CREATE TABLE `like_record` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `target_type` VARCHAR(20) NOT NULL COMMENT '点赞类型：post-帖子 comment-评论 work-作品',
  `target_id` BIGINT NOT NULL COMMENT '目标ID',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
  UNIQUE KEY `uk_like` (`user_id`, `target_type`, `target_id`),
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_target` (`target_type`, `target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='点赞表';

-- 用户黑名单表
DROP TABLE IF EXISTS `user_blacklist`;
SET NAMES utf8mb4;
CREATE TABLE `user_blacklist` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `blocked_user_id` BIGINT NOT NULL COMMENT '被拉黑用户ID',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`blocked_user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
  UNIQUE KEY `uk_blacklist` (`user_id`, `blocked_user_id`),
  INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户黑名单表';

-- ============================================================
-- 成就系统表
-- ============================================================

-- 成就配置表
DROP TABLE IF EXISTS `achievement_config`;
SET NAMES utf8mb4;
CREATE TABLE `achievement_config` (
  `id` INT PRIMARY KEY AUTO_INCREMENT,
  `code` VARCHAR(50) NOT NULL UNIQUE COMMENT '成就代码',
  `title` VARCHAR(50) NOT NULL COMMENT '成就标题',
  `description` VARCHAR(200) COMMENT '描述',
  `icon` VARCHAR(255) COMMENT '图标URL',
  `type` VARCHAR(50) NOT NULL COMMENT '类型：creation-创作 social-社交 game-游戏 activity-活跃',
  `level` INT DEFAULT 1 COMMENT '成就等级（1-3，铜银金）',
  `condition_type` VARCHAR(50) COMMENT '条件类型',
  `condition_value` INT COMMENT '条件值',
  `exp_reward` INT DEFAULT 0 COMMENT '经验奖励',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成就配置表';

-- 用户成就表
DROP TABLE IF EXISTS `user_achievement`;
SET NAMES utf8mb4;
CREATE TABLE `user_achievement` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `achievement_id` INT NOT NULL COMMENT '成就ID',
  `unlocked_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '解锁时间',
  FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`achievement_id`) REFERENCES `achievement_config`(`id`),
  UNIQUE KEY `uk_user_achievement` (`user_id`, `achievement_id`),
  INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户成就表';

-- ============================================================
-- 系统功能表
-- ============================================================

-- 通知消息表
DROP TABLE IF EXISTS `notification`;
SET NAMES utf8mb4;
CREATE TABLE `notification` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '接收者ID',
  `type` VARCHAR(50) NOT NULL COMMENT '通知类型: like-点赞 comment-评论 follow-关注 system-系统 achievement-成就',
  `title` VARCHAR(100) NOT NULL COMMENT '标题',
  `content` VARCHAR(500) COMMENT '内容',
  `related_type` VARCHAR(50) COMMENT '关联类型: post/comment/work/user',
  `related_id` BIGINT COMMENT '关联ID',
  `sender_id` BIGINT COMMENT '发送者ID',
  `is_read` TINYINT DEFAULT 0 COMMENT '是否已读: 0-未读 1-已读',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`sender_id`) REFERENCES `user`(`id`) ON DELETE SET NULL,
  INDEX `idx_user_id_read` (`user_id`, `is_read`),
  INDEX `idx_created_at` (`created_at`),
  INDEX `idx_user_read_created` (`user_id`, `is_read`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知消息表';

-- 短信验证码表
DROP TABLE IF EXISTS `sms_code`;
SET NAMES utf8mb4;
CREATE TABLE `sms_code` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `phone` VARCHAR(11) NOT NULL COMMENT '手机号',
  `code` VARCHAR(70) NOT NULL COMMENT '验证码(BCrypt加密后)',
  `type` VARCHAR(20) NOT NULL COMMENT '类型：login-登录 bind-绑定',
  `status` TINYINT DEFAULT 0 COMMENT '状态：0-未使用 1-已使用 2-已过期',
  `expired_at` DATETIME NOT NULL COMMENT '过期时间',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX `idx_phone_type` (`phone`, `type`),
  INDEX `idx_expired` (`expired_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='短信验证码表';

-- 操作日志表
DROP TABLE IF EXISTS `operation_log`;
SET NAMES utf8mb4;
CREATE TABLE `operation_log` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT COMMENT '用户ID',
  `action` VARCHAR(50) NOT NULL COMMENT '操作类型',
  `target_type` VARCHAR(50) COMMENT '目标类型',
  `target_id` BIGINT COMMENT '目标ID',
  `ip` VARCHAR(50) COMMENT 'IP地址',
  `user_agent` VARCHAR(500) COMMENT 'User Agent',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_action` (`action`),
  INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 系统配置表
DROP TABLE IF EXISTS `system_config`;
SET NAMES utf8mb4;
CREATE TABLE `system_config` (
  `id` INT PRIMARY KEY AUTO_INCREMENT,
  `config_key` VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键',
  `config_value` TEXT COMMENT '配置值',
  `description` VARCHAR(200) COMMENT '描述',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 标签表
DROP TABLE IF EXISTS `tag`;
SET NAMES utf8mb4;
CREATE TABLE `tag` (
  `id` INT PRIMARY KEY AUTO_INCREMENT,
  `name` VARCHAR(50) NOT NULL UNIQUE COMMENT '标签名',
  `category` VARCHAR(50) COMMENT '分类: theme-主题 style-风格 dynasty-朝代',
  `use_count` INT DEFAULT 0 COMMENT '使用次数',
  `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-正常',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX `idx_category` (`category`),
  INDEX `idx_use_count` (`use_count`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='标签表';

-- 帖子标签关联表
DROP TABLE IF EXISTS `post_tag`;
SET NAMES utf8mb4;
CREATE TABLE `post_tag` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `post_id` BIGINT NOT NULL,
  `tag_id` INT NOT NULL,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`post_id`) REFERENCES `post`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`tag_id`) REFERENCES `tag`(`id`) ON DELETE CASCADE,
  UNIQUE KEY `uk_post_tag` (`post_id`, `tag_id`),
  INDEX `idx_tag_id` (`tag_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子标签关联表';

-- 作品标签关联表
DROP TABLE IF EXISTS `work_tag`;
SET NAMES utf8mb4;
CREATE TABLE `work_tag` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `work_id` BIGINT NOT NULL,
  `tag_id` INT NOT NULL,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`work_id`) REFERENCES `work`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`tag_id`) REFERENCES `tag`(`id`) ON DELETE CASCADE,
  UNIQUE KEY `uk_work_tag` (`work_id`, `tag_id`),
  INDEX `idx_tag_id` (`tag_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作品标签关联表';

-- 搜索历史表
DROP TABLE IF EXISTS `search_history`;
SET NAMES utf8mb4;
CREATE TABLE `search_history` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT COMMENT '用户ID(未登录为NULL)',
  `keyword` VARCHAR(100) NOT NULL COMMENT '搜索关键词',
  `search_type` VARCHAR(50) NOT NULL COMMENT '搜索类型: poem-诗词 post-帖子 user-用户 all-全部',
  `result_count` INT DEFAULT 0 COMMENT '结果数量',
  `ip` VARCHAR(50) COMMENT 'IP地址',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_keyword` (`keyword`),
  INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='搜索历史表';

-- 热门搜索表
DROP TABLE IF EXISTS `hot_search`;
SET NAMES utf8mb4;
CREATE TABLE `hot_search` (
  `id` INT PRIMARY KEY AUTO_INCREMENT,
  `keyword` VARCHAR(100) NOT NULL UNIQUE COMMENT '关键词',
  `search_count` INT DEFAULT 0 COMMENT '搜索次数',
  `trend` VARCHAR(20) COMMENT '趋势: up-上升 down-下降 new-新增 stable-稳定',
  `rank` INT COMMENT '排名',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX `idx_rank` (`rank`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='热门搜索表';

-- 举报投诉表
DROP TABLE IF EXISTS `report`;
SET NAMES utf8mb4;
CREATE TABLE `report` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '举报者ID',
  `target_type` VARCHAR(50) NOT NULL COMMENT '举报类型: post-帖子 comment-评论 work-作品 user-用户',
  `target_id` BIGINT NOT NULL COMMENT '目标ID',
  `reason` VARCHAR(50) NOT NULL COMMENT '举报原因: spam-垃圾 abuse-辱骂 porn-色情 politics-政治 other-其他',
  `description` VARCHAR(500) COMMENT '详细描述',
  `images` JSON COMMENT '截图证据',
  `status` VARCHAR(20) DEFAULT 'pending' COMMENT '状态: pending-待处理 processing-处理中 resolved-已解决 rejected-已驳回',
  `handler_id` BIGINT COMMENT '处理人ID',
  `handle_result` VARCHAR(500) COMMENT '处理结果',
  `handled_at` DATETIME COMMENT '处理时间',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`user_id`) REFERENCES `user`(`id`),
  FOREIGN KEY (`handler_id`) REFERENCES `user`(`id`),
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_target` (`target_type`, `target_id`),
  INDEX `idx_status` (`status`),
  INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='举报投诉表';

-- 敏感词表
DROP TABLE IF EXISTS `sensitive_word`;
SET NAMES utf8mb4;
CREATE TABLE `sensitive_word` (
  `id` INT PRIMARY KEY AUTO_INCREMENT,
  `word` VARCHAR(100) NOT NULL UNIQUE COMMENT '敏感词',
  `level` TINYINT NOT NULL COMMENT '级别: 1-轻度(替换) 2-中度(审核) 3-重度(拒绝)',
  `category` VARCHAR(50) COMMENT '分类: politics-政治 porn-色情 abuse-辱骂 illegal-违法',
  `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX `idx_level` (`level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='敏感词表';

-- 分享记录表
DROP TABLE IF EXISTS `share_record`;
SET NAMES utf8mb4;
CREATE TABLE `share_record` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT COMMENT '分享者ID',
  `target_type` VARCHAR(50) NOT NULL COMMENT '分享类型: post-帖子 poem-诗词 work-作品',
  `target_id` BIGINT NOT NULL COMMENT '目标ID',
  `platform` VARCHAR(50) COMMENT '分享平台: wechat-微信 moments-朋友圈 weibo-微博 link-链接',
  `ip` VARCHAR(50) COMMENT 'IP地址',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE SET NULL,
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_target` (`target_type`, `target_id`),
  INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分享记录表';

-- 浏览历史表
DROP TABLE IF EXISTS `view_history`;
SET NAMES utf8mb4;
CREATE TABLE `view_history` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT COMMENT '用户ID',
  `target_type` VARCHAR(50) NOT NULL COMMENT '浏览类型: poem-诗词 post-帖子 work-作品',
  `target_id` BIGINT NOT NULL COMMENT '目标ID',
  `duration` INT DEFAULT 0 COMMENT '浏览时长(秒)',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
  INDEX `idx_user_id_created` (`user_id`, `created_at`),
  INDEX `idx_target` (`target_type`, `target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='浏览历史表';

-- 管理员表
DROP TABLE IF EXISTS `admin`;
SET NAMES utf8mb4;
CREATE TABLE `admin` (
  `id` INT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL UNIQUE COMMENT '用户ID',
  `role` VARCHAR(50) NOT NULL COMMENT '角色: super_admin-超级管理员 admin-管理员 moderator-版主',
  `permissions` JSON COMMENT '权限列表',
  `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-正常',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员表';