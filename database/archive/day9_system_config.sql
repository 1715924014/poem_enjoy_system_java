-- ============================================================
-- Day 9: 系统配置相关表
-- 创建时间: 2025-12-31
-- ============================================================

USE poetry_society;

-- 系统配置表
DROP TABLE IF EXISTS `system_config`;
CREATE TABLE `system_config` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '配置ID',
  `config_key` VARCHAR(100) NOT NULL COMMENT '配置键',
  `config_value` TEXT COMMENT '配置值',
  `config_type` VARCHAR(20) DEFAULT 'string' COMMENT '配置类型: string-字符串 int-整数 boolean-布尔 json-JSON',
  `description` VARCHAR(500) COMMENT '配置描述',
  `group_name` VARCHAR(50) DEFAULT 'default' COMMENT '配置分组',
  `is_public` TINYINT DEFAULT 0 COMMENT '是否公开: 0-否 1-是(前端可获取)',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY `uk_config_key` (`config_key`),
  INDEX `idx_group_name` (`group_name`),
  INDEX `idx_is_public` (`is_public`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 插入预设配置
INSERT INTO `system_config` (`config_key`, `config_value`, `config_type`, `description`, `group_name`, `is_public`) VALUES
('site.name', 'Poetry Society', 'string', 'Site name', 'site', 1),
('site.description', 'A place for poetry lovers', 'string', 'Site description', 'site', 1),
('site.logo', '', 'string', 'Site logo URL', 'site', 1),
('user.default_avatar', 'https://default-avatar.png', 'string', 'Default avatar URL', 'user', 1),
('post.max_length', '5000', 'int', 'Max post length', 'post', 1),
('comment.max_length', '500', 'int', 'Max comment length', 'comment', 1),
('report.pending_threshold', '5', 'int', 'Report pending threshold', 'report', 0),
('report.auto_delete_threshold', '10', 'int', 'Report auto delete threshold', 'report', 0),
('sensitive.word_filter_enabled', 'true', 'boolean', 'Enable sensitive word filter', 'content', 0),
('register.enabled', 'true', 'boolean', 'Enable registration', 'user', 1);
