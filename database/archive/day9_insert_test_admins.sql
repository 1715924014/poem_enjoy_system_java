USE poetry_society;

-- 插入测试管理员账号
INSERT INTO `user` (`openid`, `username`, `role`, `level`, `exp`, `status`)
VALUES ('super_admin_test', 'SuperAdmin', 'super_admin', 10, 99999, 1)
ON DUPLICATE KEY UPDATE `role` = 'super_admin';

INSERT INTO `user` (`openid`, `username`, `role`, `level`, `exp`, `status`)
VALUES ('admin_test', 'Admin', 'admin', 8, 5000, 1)
ON DUPLICATE KEY UPDATE `role` = 'admin';

INSERT INTO `user` (`openid`, `username`, `role`, `level`, `exp`, `status`)
VALUES ('moderator_test', 'Moderator', 'moderator', 6, 2000, 1)
ON DUPLICATE KEY UPDATE `role` = 'moderator';
