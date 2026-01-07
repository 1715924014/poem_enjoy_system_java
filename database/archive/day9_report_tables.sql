-- ============================================================
-- Day 9: 举报管理相关表
-- 创建时间: 2025-12-31
-- ============================================================

USE poetry_society;

-- 举报表
DROP TABLE IF EXISTS `report`;
CREATE TABLE `report` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '举报ID',
  `reporter_id` BIGINT NOT NULL COMMENT '举报人ID',
  `target_type` VARCHAR(20) NOT NULL COMMENT '举报对象类型: post-帖子 work-作品 comment-评论 user-用户',
  `target_id` BIGINT NOT NULL COMMENT '举报对象ID',
  `reason` VARCHAR(20) NOT NULL COMMENT '举报原因: spam-垃圾信息 illegal-违法内容 abuse-辱骂 other-其他',
  `description` VARCHAR(500) COMMENT '举报描述',
  `status` VARCHAR(20) DEFAULT 'pending' COMMENT '处理状态: pending-待处理 processing-处理中 resolved-已处理 rejected-已驳回',
  `handler_id` BIGINT COMMENT '处理人ID',
  `handle_result` VARCHAR(500) COMMENT '处理结果',
  `handle_time` DATETIME COMMENT '处理时间',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '举报时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  FOREIGN KEY (`reporter_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`handler_id`) REFERENCES `user`(`id`) ON DELETE SET NULL,
  INDEX `idx_target` (`target_type`, `target_id`),
  INDEX `idx_reporter` (`reporter_id`),
  INDEX `idx_status` (`status`),
  INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='举报表';

-- 举报统计表(用于快速查询举报次数)
DROP TABLE IF EXISTS `report_stats`;
CREATE TABLE `report_stats` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `target_type` VARCHAR(20) NOT NULL COMMENT '举报对象类型',
  `target_id` BIGINT NOT NULL COMMENT '举报对象ID',
  `report_count` INT DEFAULT 0 COMMENT '举报次数',
  `pending_count` INT DEFAULT 0 COMMENT '待处理次数',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY `uk_target` (`target_type`, `target_id`),
  INDEX `idx_report_count` (`report_count`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='举报统计表';
