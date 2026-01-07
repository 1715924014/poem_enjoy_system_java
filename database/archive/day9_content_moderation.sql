-- ============================================================
-- Day 9: 内容审核相关表
-- 创建时间: 2025-12-31
-- ============================================================

USE poetry_society;

-- 敏感词表
DROP TABLE IF EXISTS `sensitive_word`;
CREATE TABLE `sensitive_word` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '敏感词ID',
  `word` VARCHAR(100) NOT NULL COMMENT '敏感词',
  `type` VARCHAR(20) DEFAULT 'other' COMMENT '类型: politics-政治 porn-色情 violence-暴力 abuse-辱骂 spam-垃圾信息 other-其他',
  `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY `uk_word` (`word`),
  INDEX `idx_type` (`type`),
  INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='敏感词表';

-- 内容审核日志表
DROP TABLE IF EXISTS `content_moderation_log`;
CREATE TABLE `content_moderation_log` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
  `user_id` BIGINT COMMENT '用户ID',
  `content_type` VARCHAR(20) COMMENT '内容类型: post-帖子 work-作品 comment-评论',
  `content_id` BIGINT COMMENT '内容ID',
  `content` TEXT COMMENT '内容原文',
  `has_sensitive` TINYINT DEFAULT 0 COMMENT '是否包含敏感词: 0-否 1-是',
  `sensitive_words` VARCHAR(500) COMMENT '检测到的敏感词(JSON格式)',
  `action` VARCHAR(20) DEFAULT 'passed' COMMENT '处理动作: passed-通过 blocked-阻止 modified-替换',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_content` (`content_type`, `content_id`),
  INDEX `idx_has_sensitive` (`has_sensitive`),
  INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='内容审核日志表';

-- 插入测试敏感词
INSERT INTO `sensitive_word` (`word`, `type`) VALUES
('badword', 'abuse'),
('spam', 'spam'),
('violence', 'violence');
