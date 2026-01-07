-- Insert test forum data
USE poetry_society;

-- Create test posts
INSERT INTO post (user_id, type, title, content, tags, images, is_pinned, is_top, status, like_count, comment_count, view_count, share_count, author_name, author_avatar, created_at, updated_at)
VALUES
(1, 'discussion', 'Li Bai Poetry Discussion', 'Discussion about Li Bai famous poems. This is a test post for the forum module.', '["poetry", "discussion"]', '[]', 1, 0, 1, 15, 5, 120, 3, 'Test User', 'https://example.com/avatar1.jpg', NOW(), NOW()),
(1, 'appreciation', 'Modern Poem Sharing', 'Sharing a modern poem that I really like today...', '["modern", "sharing"]', '[]', 0, 0, 1, 8, 2, 45, 1, 'Test User', 'https://example.com/avatar1.jpg', NOW(), NOW()),
(1, 'creation', 'Original Poem: Spring Days', 'Spring breeze, green willows,\nSwallows return year after year.\nFlowers bloom and fade freely,\nWhere is life not like spring?\n\nWelcome your comments!', '["original", "poetry"]', '[]', 0, 0, 1, 22, 8, 89, 5, 'Test User', 'https://example.com/avatar1.jpg', NOW(), NOW());

-- Create test level-1 comments
INSERT INTO comment (post_id, user_id, parent_id, reply_to_id, reply_to_user_id, content, images, like_count, status, created_at)
VALUES
(1, 1, NULL, NULL, NULL, 'Great post! Li Bai poems are classics.', '[]', 5, 1, NOW()),
(1, 1, NULL, NULL, NULL, 'Very well written, learned a lot!', '[]', 3, 1, NOW()),
(3, 1, NULL, NULL, NULL, 'Beautiful poem! Lovely imagery.', '[]', 12, 1, NOW());

-- Create test level-2 comments (replies)
INSERT INTO comment (post_id, user_id, parent_id, reply_to_id, reply_to_user_id, content, images, like_count, status, created_at)
VALUES
(1, 1, 1, 1, 1, 'Thank you for your support!', '[]', 2, 1, NOW()),
(1, 1, 2, 2, 1, 'Let us learn and progress together!', '[]', 1, 1, NOW()),
(3, 1, 3, 3, 1, 'Thanks for the compliment!', '[]', 5, 1, NOW());

-- Create like records
INSERT INTO like_record (user_id, target_type, target_id, created_at)
VALUES
(1, 'post', 1, NOW()),
(1, 'post', 3, NOW()),
(1, 'comment', 1, NOW()),
(1, 'comment', 3, NOW());

SELECT 'Test data inserted successfully!' AS message;
SELECT COUNT(*) AS post_count FROM post WHERE status = 1;
SELECT COUNT(*) AS comment_count FROM comment WHERE status = 1;
SELECT COUNT(*) AS like_count FROM like_record;
