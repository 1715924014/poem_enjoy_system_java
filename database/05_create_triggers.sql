-- ============================================================
-- 诗词赏析平台 - 触发器脚本
-- 用于自动维护统计数据
-- ============================================================

USE poetry_society;

DELIMITER $$

-- ============================================================
-- 1. 作品相关触发器
-- ============================================================

-- 作品插入后更新用户统计
DROP TRIGGER IF EXISTS `after_work_insert`$$
CREATE TRIGGER `after_work_insert` AFTER INSERT ON `work`
FOR EACH ROW
BEGIN
  IF NEW.status = 'published' THEN
    UPDATE `user_stats` SET `works_count` = `works_count` + 1
    WHERE `user_id` = NEW.user_id;
  END IF;
END$$

-- 作品状态更新时更新用户统计
DROP TRIGGER IF EXISTS `after_work_update`$$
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
    UPDATE `user_stats` SET `works_count` = GREATEST(`works_count` - 1, 0)
    WHERE `user_id` = NEW.user_id;
  END IF;
END$$

-- 作品删除后更新用户统计
DROP TRIGGER IF EXISTS `after_work_delete`$$
CREATE TRIGGER `after_work_delete` AFTER DELETE ON `work`
FOR EACH ROW
BEGIN
  IF OLD.status = 'published' THEN
    UPDATE `user_stats` SET `works_count` = GREATEST(`works_count` - 1, 0)
    WHERE `user_id` = OLD.user_id;
  END IF;
END$$

-- ============================================================
-- 2. 帖子相关触发器
-- ============================================================

-- 帖子插入后更新用户统计
DROP TRIGGER IF EXISTS `after_post_insert`$$
CREATE TRIGGER `after_post_insert` AFTER INSERT ON `post`
FOR EACH ROW
BEGIN
  UPDATE `user_stats` SET `posts_count` = `posts_count` + 1
  WHERE `user_id` = NEW.user_id;
END$$

-- ============================================================
-- 3. 评论相关触发器
-- ============================================================

-- 评论插入后更新用户统计和帖子评论数
DROP TRIGGER IF EXISTS `after_comment_insert`$$
CREATE TRIGGER `after_comment_insert` AFTER INSERT ON `comment`
FOR EACH ROW
BEGIN
  -- 更新用户统计
  UPDATE `user_stats` SET `comments_count` = `comments_count` + 1
  WHERE `user_id` = NEW.user_id;

  -- 更新帖子评论数
  UPDATE `post` SET `comment_count` = `comment_count` + 1
  WHERE `id` = NEW.post_id;

  -- 更新帖子最后评论时间
  UPDATE `post` SET `last_comment_at` = NOW()
  WHERE `id` = NEW.post_id;
END$$

-- 评论删除后更新帖子评论数
DROP TRIGGER IF EXISTS `after_comment_delete`$$
CREATE TRIGGER `after_comment_delete` AFTER DELETE ON `comment`
FOR EACH ROW
BEGIN
  UPDATE `post` SET `comment_count` = GREATEST(`comment_count` - 1, 0)
  WHERE `id` = OLD.post_id;
END$$

-- ============================================================
-- 4. 关注相关触发器
-- ============================================================

-- 关注时更新用户统计
DROP TRIGGER IF EXISTS `after_follow_insert`$$
CREATE TRIGGER `after_follow_insert` AFTER INSERT ON `user_follow`
FOR EACH ROW
BEGIN
  UPDATE `user_stats` SET `following_count` = `following_count` + 1
  WHERE `user_id` = NEW.follower_id;

  UPDATE `user_stats` SET `followers_count` = `followers_count` + 1
  WHERE `user_id` = NEW.following_id;
END$$

-- 取消关注时更新用户统计
DROP TRIGGER IF EXISTS `after_follow_delete`$$
CREATE TRIGGER `after_follow_delete` AFTER DELETE ON `user_follow`
FOR EACH ROW
BEGIN
  UPDATE `user_stats` SET `following_count` = GREATEST(`following_count` - 1, 0)
  WHERE `user_id` = OLD.follower_id;

  UPDATE `user_stats` SET `followers_count` = GREATEST(`followers_count` - 1, 0)
  WHERE `user_id` = OLD.following_id;
END$$

-- ============================================================
-- 5. 点赞相关触发器（已禁用）
-- ============================================================
-- 注意：点赞相关功能已由代码层手动控制 like_count，不需要触发器
-- 如果启用触发器，会导致点赞数重复增加（代码+1，触发器+1，总共+2）
-- 因此这两个触发器已被注释掉，不再创建

-- 点赞时更新目标点赞数（已禁用）
-- DROP TRIGGER IF EXISTS `after_like_insert`$$
-- CREATE TRIGGER `after_like_insert` AFTER INSERT ON `like_record`
-- FOR EACH ROW
-- BEGIN
--   CASE NEW.target_type
--     WHEN 'post' THEN
--       UPDATE `post` SET `like_count` = `like_count` + 1 WHERE `id` = NEW.target_id;
--     WHEN 'work' THEN
--       UPDATE `work` SET `like_count` = `like_count` + 1 WHERE `id` = NEW.target_id;
--     WHEN 'comment' THEN
--       UPDATE `comment` SET `like_count` = `like_count` + 1 WHERE `id` = NEW.target_id;
--   END CASE;
-- END$$

-- 取消点赞时更新目标点赞数（已禁用）
-- DROP TRIGGER IF EXISTS `after_like_delete`$$
-- CREATE TRIGGER `after_like_delete` AFTER DELETE ON `like_record`
-- FOR EACH ROW
-- BEGIN
--   CASE OLD.target_type
--     WHEN 'post' THEN
--       UPDATE `post` SET `like_count` = GREATEST(`like_count` - 1, 0) WHERE `id` = OLD.target_id;
--     WHEN 'work' THEN
--       UPDATE `work` SET `like_count` = GREATEST(`like_count` - 1, 0) WHERE `id` = OLD.target_id;
--     WHEN 'comment' THEN
--       UPDATE `comment` SET `like_count` = GREATEST(`like_count` - 1, 0) WHERE `id` = OLD.target_id;
--   END CASE;
-- END$$

-- ============================================================
-- 6. 收藏相关触发器
-- ============================================================

-- 收藏时更新目标收藏数
DROP TRIGGER IF EXISTS `after_collection_insert`$$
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

-- 取消收藏时更新目标收藏数
DROP TRIGGER IF EXISTS `after_collection_delete`$$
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

-- ============================================================
-- 验证触发器创建成功
-- ============================================================
-- SHOW TRIGGERS;
-- 应该显示 12 个触发器（不包括已禁用的2个点赞触发器）
-- 已禁用的触发器：after_like_insert, after_like_delete
-- 注意：不要手动启用这两个触发器，否则会导致点赞数重复增加