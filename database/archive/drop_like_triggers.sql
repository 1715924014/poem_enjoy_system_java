-- ============================================================
-- 删除点赞相关触发器（因为代码中已经手动更新like_count了）
-- ============================================================

USE poetry_society;

DELIMITER $$

-- 删除点赞插入触发器
DROP TRIGGER IF EXISTS `after_like_insert`$$

-- 删除点赞删除触发器
DROP TRIGGER IF EXISTS `after_like_delete`$$

DELIMITER ;

-- 验证触发器已删除
SHOW TRIGGERS LIKE 'after_like%';
