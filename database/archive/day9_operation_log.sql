-- ============================================================
-- Day 9: 操作日志和数据统计相关表
-- 创建时间: 2025-12-31
-- ============================================================

USE poetry_society;

-- 操作日志表
DROP TABLE IF EXISTS `operation_log`;
SET NAMES utf8mb4;
CREATE TABLE `operation_log` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
  `user_id` BIGINT COMMENT '操作用户ID',
  `username` VARCHAR(50) COMMENT '用户名',
  `operation` VARCHAR(100) COMMENT '操作类型',
  `method` VARCHAR(200) COMMENT '请求方法',
  `params` TEXT COMMENT '请求参数',
  `ip` VARCHAR(50) COMMENT 'IP地址',
  `location` VARCHAR(100) COMMENT 'IP归属地',
  `user_agent` VARCHAR(500) COMMENT 'User Agent',
  `status` TINYINT DEFAULT 1 COMMENT '状态: 0-失败 1-成功',
  `error_msg` VARCHAR(500) COMMENT '错误信息',
  `execute_time` INT COMMENT '执行时间(ms)',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_operation` (`operation`),
  INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';
