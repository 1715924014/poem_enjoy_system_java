-- ============================================================
-- 诗词赏析平台 - 诗词相关表
-- ============================================================

USE poetry_society;

-- 诗词表
DROP TABLE IF EXISTS `poem`;
SET NAMES utf8mb4;
CREATE TABLE `poem` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '诗词ID',
  `title` VARCHAR(100) NOT NULL COMMENT '标题',
  `author` VARCHAR(50) NOT NULL COMMENT '作者',
  `dynasty` VARCHAR(20) NOT NULL COMMENT '朝代',
  `content` TEXT NOT NULL COMMENT '正文内容',
  `category` VARCHAR(50) COMMENT '分类（五言绝句、七言律诗等）',
  `theme` VARCHAR(50) COMMENT '主题（思乡、写景、抒情等）',
  `translation` TEXT COMMENT '译文',
  `appreciation` TEXT COMMENT '赏析',
  `is_classic` TINYINT DEFAULT 0 COMMENT '是否经典名作: 0-否 1-是',
  `difficulty` INT DEFAULT 1 COMMENT '难度等级: 1-简单 2-中等 3-困难',
  `keywords` VARCHAR(255) COMMENT '关键词(用于搜索),逗号分隔',
  `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-正常',
  `sort_order` INT DEFAULT 0 COMMENT '排序值',
  `annotations` JSON COMMENT '注释（JSON格式）',
  `tags` VARCHAR(255) COMMENT '标签（逗号分隔）',
  `collect_count` INT DEFAULT 0 COMMENT '收藏数',
  `view_count` INT DEFAULT 0 COMMENT '浏览数',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX `idx_author` (`author`),
  INDEX `idx_dynasty` (`dynasty`),
  INDEX `idx_category` (`category`),
  INDEX `idx_theme` (`theme`),
  INDEX `idx_status` (`status`),
  INDEX `idx_is_classic` (`is_classic`),
  FULLTEXT INDEX `ft_title_content` (`title`, `content`, `author`) WITH PARSER ngram
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='诗词表';

-- 每日一诗表
DROP TABLE IF EXISTS `daily_poem`;
SET NAMES utf8mb4;
CREATE TABLE `daily_poem` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `poem_id` BIGINT NOT NULL COMMENT '诗词ID',
  `display_date` DATE NOT NULL UNIQUE COMMENT '展示日期',
  `reason` VARCHAR(200) COMMENT '推荐理由',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`poem_id`) REFERENCES `poem`(`id`),
  INDEX `idx_date` (`display_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='每日一诗表';

-- 词牌配置表
DROP TABLE IF EXISTS `cipai`;
SET NAMES utf8mb4;
CREATE TABLE `cipai` (
  `id` INT PRIMARY KEY AUTO_INCREMENT,
  `name` VARCHAR(50) NOT NULL UNIQUE COMMENT '词牌名',
  `alias` VARCHAR(100) COMMENT '别名',
  `pattern` TEXT COMMENT '格律模式',
  `word_count` INT COMMENT '字数',
  `description` TEXT COMMENT '描述',
  `example` TEXT COMMENT '示例',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='词牌配置表';

-- ============================================================
-- 论坛相关表
-- ============================================================

-- 帖子表
DROP TABLE IF EXISTS `post`;
SET NAMES utf8mb4;
CREATE TABLE `post` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '帖子ID',
  `user_id` BIGINT NOT NULL COMMENT '作者ID',
  `type` VARCHAR(20) NOT NULL COMMENT '类型：discussion/appreciation/creation',
  `title` VARCHAR(200) NOT NULL COMMENT '标题',
  `content` TEXT NOT NULL COMMENT '内容',
  `images` JSON COMMENT '图片URLs（JSON数组）',
  `tags` VARCHAR(255) COMMENT '标签（逗号分隔）',
  `author_name` VARCHAR(50) COMMENT '作者昵称(冗余字段)',
  `author_avatar` VARCHAR(255) COMMENT '作者头像(冗余字段)',
  `is_pinned` TINYINT DEFAULT 0 COMMENT '是否精华：0-否 1-是',
  `is_top` TINYINT DEFAULT 0 COMMENT '是否置顶：0-否 1-是',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-删除 1-正常 2-审核中',
  `like_count` INT DEFAULT 0 COMMENT '点赞数',
  `comment_count` INT DEFAULT 0 COMMENT '评论数',
  `view_count` INT DEFAULT 0 COMMENT '浏览数',
  `share_count` INT DEFAULT 0 COMMENT '分享数',
  `last_comment_at` DATETIME COMMENT '最后评论时间',
  `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`user_id`) REFERENCES `user`(`id`),
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_type` (`type`),
  INDEX `idx_created_at` (`created_at`),
  INDEX `idx_is_pinned` (`is_pinned`),
  INDEX `idx_hot` (`status`, `like_count`, `created_at`),
  INDEX `idx_status_hot` (`status`, `is_pinned`, `is_top`, `like_count` DESC, `created_at` DESC),
  FULLTEXT INDEX `ft_title_content` (`title`, `content`) WITH PARSER ngram
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子表';

-- 评论表
DROP TABLE IF EXISTS `comment`;
SET NAMES utf8mb4;
CREATE TABLE `comment` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评论ID',
  `post_id` BIGINT NOT NULL COMMENT '帖子ID',
  `user_id` BIGINT NOT NULL COMMENT '评论者ID',
  `parent_id` BIGINT DEFAULT NULL COMMENT '父评论ID（一级评论为NULL）',
  `reply_to_id` BIGINT DEFAULT NULL COMMENT '回复目标评论ID',
  `reply_to_user_id` BIGINT DEFAULT NULL COMMENT '回复目标用户ID',
  `content` TEXT NOT NULL COMMENT '评论内容',
  `images` JSON COMMENT '图片URLs',
  `like_count` INT DEFAULT 0 COMMENT '点赞数',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-删除 1-正常',
  `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`post_id`) REFERENCES `post`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`user_id`) REFERENCES `user`(`id`),
  FOREIGN KEY (`parent_id`) REFERENCES `comment`(`id`) ON DELETE CASCADE,
  INDEX `idx_post_id` (`post_id`),
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_parent_id` (`parent_id`),
  INDEX `idx_created_at` (`created_at`),
  INDEX `idx_post_parent` (`post_id`, `parent_id`, `created_at`),
  INDEX `idx_parent_status_created` (`parent_id`, `status`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';