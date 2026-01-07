-- ============================================================
-- 诗词赏析平台 - 数据库初始化脚本
-- 创建时间: 2025-12-29
-- 数据库版本: MySQL 5.7+
-- 字符集: utf8mb4
-- ============================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS poetry_society
  DEFAULT CHARSET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE poetry_society;

-- ============================================================
-- 1. 用户相关表
-- ============================================================

-- 用户表
DROP TABLE IF EXISTS `user`;
SET NAMES utf8mb4;
CREATE TABLE `user` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
  `openid` VARCHAR(64) UNIQUE COMMENT '微信小程序openid',
  `unionid` VARCHAR(64) COMMENT '微信unionid',
  `phone` VARCHAR(11) UNIQUE COMMENT '手机号',
  `username` VARCHAR(50) NOT NULL COMMENT '用户昵称',
  `avatar` VARCHAR(255) DEFAULT 'https://your-oss.com/default-avatar.png' COMMENT '头像URL',
  `gender` TINYINT DEFAULT 0 COMMENT '性别：0-未知 1-男 2-女',
  `location` VARCHAR(100) COMMENT '地理位置',
  `bio` VARCHAR(200) COMMENT '个人简介',
  `level` INT DEFAULT 1 COMMENT '用户等级(1-10)',
  `exp` INT DEFAULT 0 COMMENT '经验值',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-正常',
  `last_login_at` DATETIME COMMENT '最后登录时间',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX `idx_phone` (`phone`),
  INDEX `idx_openid` (`openid`),
  INDEX `idx_level` (`level`),
  INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 用户统计表（避免频繁COUNT）
DROP TABLE IF EXISTS `user_stats`;
SET NAMES utf8mb4;
CREATE TABLE `user_stats` (
  `user_id` BIGINT PRIMARY KEY COMMENT '用户ID',
  `works_count` INT DEFAULT 0 COMMENT '作品数量',
  `posts_count` INT DEFAULT 0 COMMENT '帖子数量',
  `comments_count` INT DEFAULT 0 COMMENT '评论数量',
  `followers_count` INT DEFAULT 0 COMMENT '粉丝数量',
  `following_count` INT DEFAULT 0 COMMENT '关注数量',
  `likes_received` INT DEFAULT 0 COMMENT '收到的赞',
  `total_views` INT DEFAULT 0 COMMENT '总浏览量',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户统计表';

-- 用户等级配置表
DROP TABLE IF EXISTS `user_level_config`;
SET NAMES utf8mb4;
CREATE TABLE `user_level_config` (
  `level` INT PRIMARY KEY COMMENT '等级',
  `name` VARCHAR(20) NOT NULL COMMENT '等级名称（如：初级诗人、中级诗人）',
  `exp_required` INT NOT NULL COMMENT '所需经验值',
  `icon` VARCHAR(255) COMMENT '等级图标',
  `color` VARCHAR(20) COMMENT '等级颜色',
  `privileges` JSON COMMENT '等级特权（JSON格式）',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户等级配置表';

-- 连续登录记录表
DROP TABLE IF EXISTS `login_streak`;
SET NAMES utf8mb4;
CREATE TABLE `login_streak` (
  `user_id` BIGINT PRIMARY KEY COMMENT '用户ID',
  `current_streak` INT DEFAULT 0 COMMENT '当前连续天数',
  `max_streak` INT DEFAULT 0 COMMENT '最高连续天数',
  `last_login_date` DATE COMMENT '最后登录日期',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='连续登录记录表';

-- 用户登录历史表
DROP TABLE IF EXISTS `login_history`;
SET NAMES utf8mb4;
CREATE TABLE `login_history` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `login_type` VARCHAR(20) NOT NULL COMMENT '登录方式: wechat-微信 phone-手机',
  `device_type` VARCHAR(50) COMMENT '设备类型: ios/android/web',
  `device_id` VARCHAR(100) COMMENT '设备ID',
  `ip` VARCHAR(50) COMMENT 'IP地址',
  `location` VARCHAR(100) COMMENT '登录地点',
  `user_agent` VARCHAR(500) COMMENT 'User Agent',
  `status` TINYINT DEFAULT 1 COMMENT '状态: 0-失败 1-成功',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户登录历史表';