-- ============================================================
-- Day 10: 性能优化 - 数据库索引优化
-- 创建时间: 2025-12-31
-- ============================================================

USE poetry_society;

-- ============================================================
-- 1. Post表索引优化
-- ============================================================

-- 注意：部分索引已在day10_add_hot_score.sql中创建
-- 如 idx_post_hot_score, idx_post_status_created

-- 复合索引：用于帖子列表查询（状态 + 创建时间）
-- 适用于：SELECT * FROM post WHERE status = 1 ORDER BY created_at DESC
-- CREATE INDEX IF NOT EXISTS idx_post_status_created_at ON post(status, created_at DESC);

-- 复合索引：用于帖子类型查询（类型 + 状态 + 创建时间）
-- 适用于：SELECT * FROM post WHERE type = 'discussion' AND status = 1 ORDER BY created_at DESC
CREATE INDEX idx_post_type_status_created ON post(type, status, created_at DESC);

-- 复合索引：用于用户帖子查询（用户ID + 状态 + 创建时间）
-- 适用于：SELECT * FROM post WHERE user_id = ? AND status = 1 ORDER BY created_at DESC
CREATE INDEX idx_post_user_status_created ON post(user_id, status, created_at DESC);

-- 单列索引：用于标签搜索（如果使用JSON_CONTAINS）
CREATE INDEX idx_post_tags ON post((CAST(tags AS CHAR(255))));

-- ============================================================
-- 2. Poem表索引优化
-- ============================================================

-- 单列索引：用于诗词浏览排序
CREATE INDEX idx_poem_view_count ON poem(view_count DESC);

-- 复合索引：用于诗词搜索（标题 + 作者）
-- 适用于：SELECT * FROM poem WHERE title LIKE '%keyword%' OR author LIKE '%keyword%'
CREATE INDEX idx_poem_title_author ON poem(title, author);

-- 单列索引：用于朝代查询
CREATE INDEX idx_poem_dynasty ON poem(dynasty);

-- ============================================================
-- 3. Comment表索引优化
-- ============================================================

-- 复合索引：用于帖子评论查询（帖子ID + 创建时间）
-- 适用于：SELECT * FROM comment WHERE post_id = ? ORDER BY created_at DESC
CREATE INDEX idx_comment_post_created ON comment(post_id, created_at DESC);

-- 复合索引：用于用户评论查询（用户ID + 创建时间）
-- 适用于：SELECT * FROM comment WHERE user_id = ? ORDER BY created_at DESC
CREATE INDEX idx_comment_user_created ON comment(user_id, created_at DESC);

-- 单列索引：用于状态查询
CREATE INDEX idx_comment_status ON comment(status);

-- ============================================================
-- 4. User表索引优化
-- ============================================================

-- 单列索引：用于用户活跃度排序
CREATE INDEX idx_user_exp ON user(exp DESC);

-- 单列索引：用于用户创建时间排序
CREATE INDEX idx_user_created_at ON user(created_at DESC);

-- ============================================================
-- 5. LikeRecord表索引优化
-- ============================================================

-- 复合索引：用于查询用户是否点赞（用户ID + 目标类型 + 目标ID）
-- 适用于：SELECT * FROM like_record WHERE user_id = ? AND target_type = ? AND target_id = ?
CREATE INDEX idx_like_record_user_target ON like_record(user_id, target_type, target_id);

-- 复合索引：用于统计内容的点赞数（目标类型 + 目标ID）
-- 适用于：SELECT COUNT(*) FROM like_record WHERE target_type = ? AND target_id = ?
CREATE INDEX idx_like_record_target ON like_record(target_type, target_id);

-- ============================================================
-- 6. UserFollow表索引优化
-- ============================================================

-- 复合索引：用于查询粉丝列表（关注者ID）
-- 适用于：SELECT * FROM user_follow WHERE follower_id = ?
CREATE INDEX idx_user_follow_follower ON user_follow(follower_id);

-- 复合索引：用于查询关注列表（被关注者ID）
-- 适用于：SELECT * FROM user_follow WHERE followee_id = ?
CREATE INDEX idx_user_follow_followee ON user_follow(followee_id);

-- 唯一索引：防止重复关注
CREATE UNIQUE INDEX idx_user_follow_unique ON user_follow(follower_id, followee_id);

-- ============================================================
-- 7. Report表索引优化
-- ============================================================

-- 复合索引：用于查询待处理举报（状态 + 创建时间）
-- 适用于：SELECT * FROM report WHERE status = 'pending' ORDER BY created_at DESC
CREATE INDEX idx_report_status_created ON report(status, created_at DESC);

-- 复合索引：用于查询用户举报历史（用户ID + 创建时间）
-- 适用于：SELECT * FROM report WHERE user_id = ? ORDER BY created_at DESC
CREATE INDEX idx_report_user_created ON report(user_id, created_at DESC);

-- ============================================================
-- 8. Notification表索引优化
-- ============================================================

-- 复合索引：用于查询用户通知（接收者ID + 已读状态 + 创建时间）
-- 适用于：SELECT * FROM notification WHERE receiver_id = ? AND is_read = 0 ORDER BY created_at DESC
CREATE INDEX idx_notification_receiver_read_created ON notification(receiver_id, is_read, created_at DESC);

-- ============================================================
-- 9. OperationLog表索引优化
-- ============================================================

-- 复合索引：用于查询用户操作日志（用户ID + 创建时间）
-- 适用于：SELECT * FROM operation_log WHERE user_id = ? ORDER BY created_at DESC
CREATE INDEX idx_operation_log_user_created ON operation_log(user_id, created_at DESC);

-- 复合索引：用于查询日志类型（操作类型 + 创建时间）
-- 适用于：SELECT * FROM operation_log WHERE operation_type = ? ORDER BY created_at DESC
CREATE INDEX idx_operation_log_type_created ON operation_log(operation_type, created_at DESC);

-- 单列索引：用于按时间范围查询（用于定时清理任务）
CREATE INDEX idx_operation_log_created_at ON operation_log(created_at);

-- ============================================================
-- 10. SMSCode表索引优化
-- ============================================================

-- 单列索引：用于查询验证码（手机号 + 类型 + 创建时间）
-- 适用于：SELECT * FROM sms_code WHERE mobile = ? AND type = ? ORDER BY created_at DESC
CREATE INDEX idx_sms_code_mobile_type_created ON sms_code(mobile, type, created_at DESC);

-- 单列索引：用于定时清理过期验证码
CREATE INDEX idx_sms_code_created_at ON sms_code(created_at);

-- ============================================================
-- 11. SearchHistory表索引优化
-- ============================================================

-- 复合索引：用于查询用户搜索历史（用户ID + 创建时间）
-- 适用于：SELECT * FROM search_history WHERE user_id = ? ORDER BY created_at DESC
CREATE INDEX idx_search_history_user_created ON search_history(user_id, created_at DESC);

-- 单列索引：用于定时清理过期历史
CREATE INDEX idx_search_history_created_at ON search_history(created_at);

-- ============================================================
-- 索引创建完成提示
-- ============================================================

SELECT 'Day 10 performance indexes created successfully!' AS result;

-- 显示所有表的索引信息
SELECT
    TABLE_NAME,
    INDEX_NAME,
    COLUMN_NAME,
    SEQ_IN_INDEX
FROM information_schema.STATISTICS
WHERE TABLE_SCHEMA = 'poetry_society'
ORDER BY TABLE_NAME, INDEX_NAME, SEQ_IN_INDEX;
