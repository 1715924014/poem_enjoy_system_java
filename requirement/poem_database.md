## 一、数据库设计(MySQL 5.7+)

### 1.1 用户相关表

```sql
-- 用户表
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
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX `idx_phone` (`phone`),
  INDEX `idx_openid` (`openid`),
  INDEX `idx_level` (`level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 用户统计表（避免频繁COUNT）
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
CREATE TABLE `user_level_config` (
  `level` INT PRIMARY KEY COMMENT '等级',
  `name` VARCHAR(20) NOT NULL COMMENT '等级名称（如：初级诗人、中级诗人）',
  `exp_required` INT NOT NULL COMMENT '所需经验值',
  `icon` VARCHAR(255) COMMENT '等级图标',
  `color` VARCHAR(20) COMMENT '等级颜色',
  `privileges` JSON COMMENT '等级特权（JSON格式）'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户等级配置表';

-- 插入等级配置数据
INSERT INTO `user_level_config` (`level`, `name`, `exp_required`, `color`) VALUES
(1, '初入诗门', 0, '#95a5a6'),
(2, '诗坛新秀', 100, '#3498db'),
(3, '文采斐然', 300, '#2ecc71'),
(4, '才思敏捷', 600, '#1abc9c'),
(5, '诗词达人', 1000, '#f39c12'),
(6, '满腹经纶', 1500, '#e67e22'),
(7, '诗坛名家', 2200, '#e74c3c'),
(8, '文坛宗师', 3000, '#9b59b6'),
(9, '诗圣词仙', 4000, '#c0392b'),
(10, '旷世奇才', 5500, '#d4af37');
```

### 1.2 诗词相关表

```sql
-- 诗词表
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
  FULLTEXT INDEX `ft_title_content` (`title`, `content`, `author`) WITH PARSER ngram
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='诗词表';

-- 每日一诗表
CREATE TABLE `daily_poem` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `poem_id` BIGINT NOT NULL COMMENT '诗词ID',
  `display_date` DATE NOT NULL UNIQUE COMMENT '展示日期',
  `reason` VARCHAR(200) COMMENT '推荐理由',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`poem_id`) REFERENCES `poem`(`id`),
  INDEX `idx_date` (`display_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='每日一诗表';
```

### 1.3 论坛相关表

```sql
-- 帖子表
CREATE TABLE `post` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '帖子ID',
  `user_id` BIGINT NOT NULL COMMENT '作者ID',
  `type` VARCHAR(20) NOT NULL COMMENT '类型：discussion/appreciation/creation',
  `title` VARCHAR(200) NOT NULL COMMENT '标题',
  `content` TEXT NOT NULL COMMENT '内容',
  `images` JSON COMMENT '图片URLs（JSON数组）',
  `tags` VARCHAR(255) COMMENT '标签（逗号分隔）',
  `is_pinned` TINYINT DEFAULT 0 COMMENT '是否精华：0-否 1-是',
  `is_top` TINYINT DEFAULT 0 COMMENT '是否置顶：0-否 1-是',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-删除 1-正常 2-审核中',
  `like_count` INT DEFAULT 0 COMMENT '点赞数',
  `comment_count` INT DEFAULT 0 COMMENT '评论数',
  `view_count` INT DEFAULT 0 COMMENT '浏览数',
  `share_count` INT DEFAULT 0 COMMENT '分享数',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`user_id`) REFERENCES `user`(`id`),
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_type` (`type`),
  INDEX `idx_created_at` (`created_at`),
  INDEX `idx_is_pinned` (`is_pinned`),
  FULLTEXT INDEX `ft_title_content` (`title`, `content`) WITH PARSER ngram
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子表';

-- 评论表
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
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`post_id`) REFERENCES `post`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`user_id`) REFERENCES `user`(`id`),
  FOREIGN KEY (`parent_id`) REFERENCES `comment`(`id`) ON DELETE CASCADE,
  INDEX `idx_post_id` (`post_id`),
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_parent_id` (`parent_id`),
  INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';
```

### 1.4 创作相关表

```sql
-- 作品表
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
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`user_id`) REFERENCES `user`(`id`),
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_status` (`status`),
  INDEX `idx_published_at` (`published_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作品表';

-- 词牌配置表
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

-- 插入常见词牌数据
INSERT INTO `cipai` (`name`, `word_count`, `description`) VALUES
('水调歌头', 95, '宋词常用词牌，适合抒发豪放情怀'),
('念奴娇', 100, '又名《大江东去》，苏轼代表作'),
('满江红', 93, '岳飞《满江红·怒发冲冠》为代表'),
('虞美人', 56, '李煜代表作，格调凄婉'),
('浣溪沙', 42, '小令词牌，清新婉约'),
('蝶恋花', 60, '常用于写离愁别绪'),
('鹊桥仙', 56, '秦观名作《鹊桥仙·纤云弄巧》'),
('西江月', 50, '辛弃疾常用词牌'),
('临江仙', 58, '适合写景抒情'),
('如梦令', 33, '李清照代表作');
```

### 1.5 飞花令相关表

```sql
-- 飞花令游戏表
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
-- 修正 flying_flower_round 表
CREATE TABLE `flying_flower_round` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `game_id` BIGINT NOT NULL,
  `round_number` INT NOT NULL,
  `player_id` BIGINT NOT NULL COMMENT '玩家ID（flying_flower_player表）',
  -- 删除冗余的 user_id 字段，通过 player_id JOIN 获取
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
  INDEX `idx_period_rank` (`period`, `period_key`, `rank`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='飞花令排行榜表';
```

### 1.6 关系与互动表

```sql
-- 关注关系表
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
CREATE TABLE `collection` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `target_type` VARCHAR(20) NOT NULL COMMENT '收藏类型：poem-诗词 post-帖子 work-作品',
  `target_id` BIGINT NOT NULL COMMENT '目标ID',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
  UNIQUE KEY `uk_collection` (`user_id`, `target_type`, `target_id`),
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_target` (`target_type`, `target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

-- 点赞表（统一管理帖子、评论、作品点赞）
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
```

### 1.7 成就系统表

```sql
-- 成就配置表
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

-- 插入成就配置数据
INSERT INTO `achievement_config` (`code`, `title`, `description`, `type`, `level`, `condition_type`, `condition_value`, `exp_reward`) VALUES
-- 创作类
('first_work', '初试笔锋', '发布第一篇作品', 'creation', 1, 'work_count', 1, 10),
('work_master_10', '笔耕不辍', '发布10篇作品', 'creation', 2, 'work_count', 10, 50),
('work_master_50', '著作等身', '发布50篇作品', 'creation', 3, 'work_count', 50, 200),
-- 社交类
('first_follow', '初识知音', '关注第一位诗友', 'social', 1, 'follow_count', 1, 5),
('popular_10', '小有名气', '获得10位粉丝', 'social', 2, 'follower_count', 10, 30),
('popular_100', '名动诗坛', '获得100位粉丝', 'social', 3, 'follower_count', 100, 150),
('like_received_100', '备受赞赏', '作品累计获赞100次', 'social', 2, 'like_received', 100, 50),
-- 游戏类
('feihua_first_win', '飞花初胜', '赢得第一场飞花令', 'game', 1, 'feihua_win', 1, 10),
('feihua_win_10', '令行高手', '赢得10场飞花令', 'game', 2, 'feihua_win', 10, 50),
('feihua_win_50', '飞花宗师', '赢得50场飞花令', 'game', 3, 'feihua_win', 50, 200),
('feihua_rounds_20', '博古通今', '单场飞花令达到20回合', 'game', 2, 'feihua_max_rounds', 20, 80),
-- 活跃类
('login_streak_7', '持之以恒', '连续登录7天', 'activity', 1, 'login_streak', 7, 20),
('login_streak_30', '坚持不懈', '连续登录30天', 'activity', 2, 'login_streak', 30, 100),
('post_count_10', '活跃发言', '发布10个帖子', 'activity', 1, 'post_count', 10, 30),
('comment_count_50', '热心参与', '发表50条评论', 'activity', 2, 'comment_count', 50, 50);

-- 用户成就表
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
```

### 1.8 系统相关表

```sql
-- 短信验证码表
CREATE TABLE `sms_code` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `phone` VARCHAR(11) NOT NULL COMMENT '手机号',
  `code` VARCHAR(6) NOT NULL COMMENT '验证码',
  `type` VARCHAR(20) NOT NULL COMMENT '类型：login-登录 bind-绑定',
  `status` TINYINT DEFAULT 0 COMMENT '状态：0-未使用 1-已使用 2-已过期',
  `expired_at` DATETIME NOT NULL COMMENT '过期时间',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX `idx_phone_code` (`phone`, `code`),
  INDEX `idx_expired` (`expired_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='短信验证码表';

-- 操作日志表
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
CREATE TABLE `system_config` (
  `id` INT PRIMARY KEY AUTO_INCREMENT,
  `config_key` VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键',
  `config_value` TEXT COMMENT '配置值',
  `description` VARCHAR(200) COMMENT '描述',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- ============================================================
-- 补充表设计
-- ============================================================

-- 1. 通知消息表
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
  INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知消息表';

-- 2. 标签表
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

-- 3. 帖子标签关联表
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

-- 4. 作品标签关联表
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

-- 5. 搜索历史表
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

-- 6. 热门搜索表(统计用)
CREATE TABLE `hot_search` (
  `id` INT PRIMARY KEY AUTO_INCREMENT,
  `keyword` VARCHAR(100) NOT NULL UNIQUE COMMENT '关键词',
  `search_count` INT DEFAULT 0 COMMENT '搜索次数',
  `trend` VARCHAR(20) COMMENT '趋势: up-上升 down-下降 new-新增 stable-稳定',
  `rank` INT COMMENT '排名',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX `idx_rank` (`rank`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='热门搜索表';

-- 7. 用户登录历史表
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

-- 8. 举报投诉表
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

-- 9. 敏感词表
CREATE TABLE `sensitive_word` (
  `id` INT PRIMARY KEY AUTO_INCREMENT,
  `word` VARCHAR(100) NOT NULL UNIQUE COMMENT '敏感词',
  `level` TINYINT NOT NULL COMMENT '级别: 1-轻度(替换) 2-中度(审核) 3-重度(拒绝)',
  `category` VARCHAR(50) COMMENT '分类: politics-政治 porn-色情 abuse-辱骂 illegal-违法',
  `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX `idx_level` (`level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='敏感词表';

-- 10. 分享记录表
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

-- 11. 浏览历史表(可选,用于推荐系统)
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

-- 12. 管理员表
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

-- 13. 用户黑名单表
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

-- 14. 连续登录记录表(用于成就系统)
CREATE TABLE `login_streak` (
  `user_id` BIGINT PRIMARY KEY COMMENT '用户ID',
  `current_streak` INT DEFAULT 0 COMMENT '当前连续天数',
  `max_streak` INT DEFAULT 0 COMMENT '最高连续天数',
  `last_login_date` DATE COMMENT '最后登录日期',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='连续登录记录表';

-- ============================================================
-- 补充索引优化
-- ============================================================

-- user表补充索引
ALTER TABLE `user` ADD INDEX `idx_created_at` (`created_at`);

-- post表补充组合索引(用于热门排序)
ALTER TABLE `post` ADD INDEX `idx_hot` (`status`, `like_count`, `created_at`);

-- comment表补充组合索引(用于评论楼层查询)
ALTER TABLE `comment` ADD INDEX `idx_post_parent` (`post_id`, `parent_id`, `created_at`);

-- work表补充索引
ALTER TABLE `work` ADD INDEX `idx_user_status` (`user_id`, `status`, `published_at`);

-- collection表补充组合索引
ALTER TABLE `collection` ADD INDEX `idx_user_type` (`user_id`, `target_type`, `created_at`);

-- ============================================================
-- 补充触发器(用于自动更新统计数据)
-- ============================================================

-- 创建作品时更新用户统计
DELIMITER $$
CREATE TRIGGER `after_work_insert` AFTER INSERT ON `work`
FOR EACH ROW
BEGIN
  IF NEW.status = 'published' THEN
    UPDATE `user_stats` SET `works_count` = `works_count` + 1 
    WHERE `user_id` = NEW.user_id;
  END IF;
END$$
DELIMITER ;

-- 删除作品时更新用户统计
DELIMITER $$
CREATE TRIGGER `after_work_delete` AFTER DELETE ON `work`
FOR EACH ROW
BEGIN
  IF OLD.status = 'published' THEN
    UPDATE `user_stats` SET `works_count` = `works_count` - 1 
    WHERE `user_id` = OLD.user_id;
  END IF;
END$$
DELIMITER ;

-- 创建帖子时更新用户统计
DELIMITER $$
CREATE TRIGGER `after_post_insert` AFTER INSERT ON `post`
FOR EACH ROW
BEGIN
  UPDATE `user_stats` SET `posts_count` = `posts_count` + 1 
  WHERE `user_id` = NEW.user_id;
END$$
DELIMITER ;

-- 创建评论时更新用户统计和帖子评论数
DELIMITER $$
CREATE TRIGGER `after_comment_insert` AFTER INSERT ON `comment`
FOR EACH ROW
BEGIN
  UPDATE `user_stats` SET `comments_count` = `comments_count` + 1 
  WHERE `user_id` = NEW.user_id;
  
  UPDATE `post` SET `comment_count` = `comment_count` + 1 
  WHERE `id` = NEW.post_id;
END$$
DELIMITER ;

-- 关注时更新用户统计
DELIMITER $$
CREATE TRIGGER `after_follow_insert` AFTER INSERT ON `user_follow`
FOR EACH ROW
BEGIN
  UPDATE `user_stats` SET `following_count` = `following_count` + 1 
  WHERE `user_id` = NEW.follower_id;
  
  UPDATE `user_stats` SET `followers_count` = `followers_count` + 1 
  WHERE `user_id` = NEW.following_id;
END$$
DELIMITER ;

-- 取消关注时更新用户统计
DELIMITER $$
CREATE TRIGGER `after_follow_delete` AFTER DELETE ON `user_follow`
FOR EACH ROW
BEGIN
  UPDATE `user_stats` SET `following_count` = `following_count` - 1 
  WHERE `user_id` = OLD.follower_id;
  
  UPDATE `user_stats` SET `followers_count` = `followers_count` - 1 
  WHERE `user_id` = OLD.following_id;
END$$
DELIMITER ;
      
-- 建议将一些经常用于统计的计数字段改为 UNSIGNED
ALTER TABLE `post` MODIFY `like_count` INT UNSIGNED DEFAULT 0;
ALTER TABLE `post` MODIFY `comment_count` INT UNSIGNED DEFAULT 0;
-- 其他 count 字段类似处理

-- 对于需要保留数据的表,建议增加 deleted_at 字段(软删除支持)
ALTER TABLE `post` ADD `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间';
ALTER TABLE `work` ADD `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间';
ALTER TABLE `comment` ADD `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间';
-- 查询时统一使用: WHERE deleted_at IS NULL
```

### 1.9 补充表设计优化

#### 1.9.1 缺失字段补充

```sql
-- user表添加最后登录时间
ALTER TABLE `user` ADD `last_login_at` DATETIME COMMENT '最后登录时间';

-- post表添加最后评论时间(用于"最新回复"排序)
ALTER TABLE `post` ADD `last_comment_at` DATETIME COMMENT '最后评论时间';

-- 为post表添加缓存字段(减少JOIN查询)
ALTER TABLE `post` ADD `author_name` VARCHAR(50) COMMENT '作者昵称(冗余字段)';
ALTER TABLE `post` ADD `author_avatar` VARCHAR(255) COMMENT '作者头像(冗余字段)';
```

#### 1.9.2 索引优化补充

```sql
-- 通知列表查询优化
ALTER TABLE `notification`
ADD INDEX `idx_user_read_created` (`user_id`, `is_read`, `created_at`);

-- 飞花令排行榜查询优化
ALTER TABLE `flying_flower_leaderboard`
ADD INDEX `idx_period_rank_score` (`period`, `period_key`, `rank`, `max_rounds`);

-- 帖子热门排序优化(支持置顶+热门综合排序)
ALTER TABLE `post`
ADD INDEX `idx_status_hot` (`status`, `is_pinned`, `is_top`, `like_count` DESC, `created_at` DESC);

-- 评论回复查询优化
ALTER TABLE `comment`
ADD INDEX `idx_parent_status_created` (`parent_id`, `status`, `created_at`);
```

#### 1.9.3 完整触发器设计

```sql
-- ============================================================
-- 完整触发器设计
-- ============================================================

-- 1. 作品状态更新触发器
DELIMITER $$
CREATE TRIGGER `after_work_update` AFTER UPDATE ON `work`
FOR EACH ROW
BEGIN
  -- 从草稿变为已发布
  IF OLD.status = 'draft' AND NEW.status = 'published' THEN
    UPDATE `user_stats` SET `works_count` = `works_count` + 1
    WHERE `user_id` = NEW.user_id;
  END IF;

  -- 从已发布变为草稿(撤回)
  IF OLD.status = 'published' AND NEW.status = 'draft' THEN
    UPDATE `user_stats` SET `works_count` = `works_count` - 1
    WHERE `user_id` = NEW.user_id;
  END IF;
END$$
DELIMITER ;

-- 2. 点赞计数触发器(自动维护点赞数)
DELIMITER $$
CREATE TRIGGER `after_like_insert` AFTER INSERT ON `like_record`
FOR EACH ROW
BEGIN
  CASE NEW.target_type
    WHEN 'post' THEN
      UPDATE `post` SET `like_count` = `like_count` + 1 WHERE `id` = NEW.target_id;
    WHEN 'work' THEN
      UPDATE `work` SET `like_count` = `like_count` + 1 WHERE `id` = NEW.target_id;
    WHEN 'comment' THEN
      UPDATE `comment` SET `like_count` = `like_count` + 1 WHERE `id` = NEW.target_id;
  END CASE;
END$$

CREATE TRIGGER `after_like_delete` AFTER DELETE ON `like_record`
FOR EACH ROW
BEGIN
  CASE OLD.target_type
    WHEN 'post' THEN
      UPDATE `post` SET `like_count` = GREATEST(`like_count` - 1, 0) WHERE `id` = OLD.target_id;
    WHEN 'work' THEN
      UPDATE `work` SET `like_count` = GREATEST(`like_count` - 1, 0) WHERE `id` = OLD.target_id;
    WHEN 'comment' THEN
      UPDATE `comment` SET `like_count` = GREATEST(`like_count` - 1, 0) WHERE `id` = OLD.target_id;
  END CASE;
END$$
DELIMITER ;

-- 3. 收藏计数触发器
DELIMITER $$
CREATE TRIGGER `after_collection_insert` AFTER INSERT ON `collection`
FOR EACH ROW
BEGIN
  CASE NEW.target_type
    WHEN 'poem' THEN
      UPDATE `poem` SET `collect_count` = `collect_count` + 1 WHERE `id` = NEW.target_id;
    WHEN 'work' THEN
      UPDATE `work` SET `collect_count` = `collect_count` + 1 WHERE `id` = NEW.target_id;
  END CASE;
END$$

CREATE TRIGGER `after_collection_delete` AFTER DELETE ON `collection`
FOR EACH ROW
BEGIN
  CASE OLD.target_type
    WHEN 'poem' THEN
      UPDATE `poem` SET `collect_count` = GREATEST(`collect_count` - 1, 0) WHERE `id` = OLD.target_id;
    WHEN 'work' THEN
      UPDATE `work` SET `collect_count` = GREATEST(`collect_count` - 1, 0) WHERE `id` = OLD.target_id;
  END CASE;
END$$
DELIMITER ;

-- 4. 评论插入时更新帖子最后评论时间
DELIMITER $$
CREATE TRIGGER `after_comment_insert_update_post` AFTER INSERT ON `comment`
FOR EACH ROW
BEGIN
  UPDATE `post` SET `last_comment_at` = NOW() WHERE `id` = NEW.post_id;
END$$
DELIMITER ;
```

#### 1.9.4 分区表优化(大数据量场景)

```sql
-- 日志类表按月分区(适用于百万级以上数据)
ALTER TABLE `operation_log` PARTITION BY RANGE (YEAR(created_at) * 100 + MONTH(created_at)) (
  PARTITION p202512 VALUES LESS THAN (202601),
  PARTITION p202601 VALUES LESS THAN (202602),
  PARTITION p202602 VALUES LESS THAN (202603),
  PARTITION p_future VALUES LESS THAN MAXVALUE
);

-- 搜索历史表按月分区
ALTER TABLE `search_history` PARTITION BY RANGE (YEAR(created_at) * 100 + MONTH(created_at)) (
  PARTITION p202512 VALUES LESS THAN (202601),
  PARTITION p202601 VALUES LESS THAN (202602),
  PARTITION p_future VALUES LESS THAN MAXVALUE
);

-- 通知表按月分区
ALTER TABLE `notification` PARTITION BY RANGE (YEAR(created_at) * 100 + MONTH(created_at)) (
  PARTITION p202512 VALUES LESS THAN (202601),
  PARTITION p202601 VALUES LESS THAN (202602),
  PARTITION p_future VALUES LESS THAN MAXVALUE
);
```

#### 1.9.5 全文搜索优化

```sql
-- 方案1: 创建搜索专用表(适用于MySQL 5.7)
CREATE TABLE `search_index` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `target_type` VARCHAR(50) NOT NULL COMMENT '目标类型: post/work/poem',
  `target_id` BIGINT NOT NULL COMMENT '目标ID',
  `title` VARCHAR(200) COMMENT '标题',
  `content` TEXT COMMENT '内容摘要',
  `keywords` VARCHAR(500) COMMENT '关键词',
  `author_name` VARCHAR(50) COMMENT '作者',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FULLTEXT INDEX `ft_search` (`title`, `content`, `keywords`) WITH PARSER ngram,
  INDEX `idx_target` (`target_type`, `target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='全文搜索索引表';

-- 方案2: 使用MySQL 8.0+ 的改进全文索引(建议)
-- ALTER TABLE `post` ADD FULLTEXT INDEX `ft_title_content` (`title`, `content`) WITH PARSER ngram;
-- ALTER TABLE `work` ADD FULLTEXT INDEX `ft_title_content` (`title`, `content`) WITH PARSER ngram;

-- 方案3: 集成Elasticsearch(生产环境推荐)
-- 需要单独部署ES集群,通过Logstash同步数据
```

---

## 数据库设计总结

### ✅ 设计优点

1. **表结构规范**: 主键、索引、外键设计合理,符合数据库范式
2. **统计表设计**: user_stats 避免频繁COUNT查询,性能优化到位
3. **扩展性良好**: JSON字段用于存储灵活数据(annotations, images等)
4. **触发器应用**: 自动维护统计数据,减少业务代码复杂度
5. **软删除支持**: deleted_at字段保留历史数据,支持数据恢复
6. **完整性约束**: 外键级联删除保证数据一致性
7. **索引优化**: 覆盖索引、组合索引提升查询性能

### 🎯 核心表数量统计

- **核心业务表**: 10张 (user, poem, post, comment, work, cipai, flying_flower_*)
- **关系与互动表**: 3张 (user_follow, collection, like_record)
- **系统功能表**: 5张 (user_stats, achievement_*, sms_code, operation_log, system_config)
- **补充功能表**: 14张 (notification, tag, search_history, login_history等)
- **总计**: 约32张表

### 📊 性能优化要点

1. **读写分离**: 统计数据使用 user_stats 冗余存储
2. **缓存字段**: post表增加 author_name, author_avatar 减少JOIN
3. **分区表**: 日志类表按月分区,提升查询和维护效率
4. **触发器**: 自动维护计数字段,避免业务代码遗漏
5. **覆盖索引**: 高频查询字段建立组合索引

### 🚀 生产环境建议

1. **MySQL版本**: 建议使用 MySQL 8.0+ (更好的全文索引、JSON支持)
2. **搜索引擎**: 百万级以上数据建议集成 Elasticsearch
3. **缓存方案**: Redis缓存热点数据(user_info, hot_posts等)
4. **主从复制**: 配置MySQL主从复制,读写分离
5. **定期备份**: 设置定时任务备份重要数据
6. **监控告警**: 部署MySQL监控(Prometheus + Grafana)

---
