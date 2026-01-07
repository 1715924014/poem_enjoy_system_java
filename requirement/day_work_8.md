# 第8天：用户关系与成就系统

## 📋 今日目标

完成用户关系管理（关注、粉丝）、推荐系统、成就系统。

## 🎯 核心任务

### 1. 实体类和Mapper（1小时）
- [ ] 创建实体类
  - UserFollow.java（关注关系表）
  - UserAchievement.java（用户成就表）
  - AchievementConfig.java（成就配置表，已存在）

- [ ] 创建Mapper接口
  - UserFollowMapper.java
  - UserAchievementMapper.java
  - AchievementConfigMapper.java

### 2. 关注功能（2.5小时）
- [ ] UserFollowService.java - 关注服务
  - followUser(Long followerId, Long followingId) - 关注用户
  - unfollowUser(Long followerId, Long followingId) - 取消关注
  - isFollowing(Long followerId, Long followingId) - 检查是否已关注
  - getFollowers(Long userId, int page, int pageSize) - 获取粉丝列表
  - getFollowing(Long userId, int page, int pageSize) - 获取关注列表

- [ ] 实现关注逻辑
  - 检查是否关注自己（不允许）
  - 检查是否已关注
  - 插入关注记录
  - 触发器自动更新following_count和followers_count
  - 发送关注通知给被关注者
  - 检查成就解锁（如"初识知音"、"小有名气"）

- [ ] 实现取消关注逻辑
  - 删除关注记录
  - 触发器自动更新计数

- [ ] UserFollowController.java - 关注接口
  - POST /api/users/{id}/follow - 关注用户
  - DELETE /api/users/{id}/follow - 取消关注
  - GET /api/users/{id}/followers - 获取粉丝列表
  - GET /api/users/{id}/following - 获取关注列表

### 3. 用户推荐系统（2小时）
- [ ] UserRecommendationService.java - 用户推荐服务
  - getRecommendations(Long userId, int limit) - 获取推荐诗友

- [ ] 实现推荐算法
  - 排除自己
  - 排除已关注的用户
  - 推荐权重计算：
    * 等级高的用户权重高
    * 作品数多的用户权重高
    * 粉丝数多的用户权重高
    * 活跃度高的用户权重高
  - 随机打散推荐结果
  - 最多返回10个

- [ ] UserController.java - 扩展接口
  - GET /api/users/recommendations - 获取推荐诗友

### 4. 成就系统（4小时）
- [ ] AchievementService.java - 成就服务
  - getAllAchievements(Long userId) - 获取所有成就及解锁状态
  - getUnlockedAchievements(Long userId) - 获取已解锁成就
  - checkAchievement(Long userId, String code) - 检查并解锁成就
  - unlockAchievement(Long userId, Integer achievementId) - 解锁成就

- [ ] 实现成就检查逻辑
  - 创作类成就
    * first_work: 发布第一篇作品
    * work_master_10: 发布10篇作品
    * work_master_50: 发布50篇作品

  - 社交类成就
    * first_follow: 关注第一位诗友
    * popular_10: 获得10位粉丝
    * popular_100: 获得100位粉丝
    * like_received_100: 作品累计获赞100次

  - 游戏类成就
    * feihua_first_win: 赢得第一场飞花令
    * feihua_win_10: 赢得10场飞花令
    * feihua_win_50: 赢得50场飞花令
    * feihua_rounds_20: 单场飞花令达到20回合

  - 活跃类成就
    * login_streak_7: 连续登录7天
    * login_streak_30: 连续登录30天
    * post_count_10: 发布10个帖子
    * comment_count_50: 发表50条评论

- [ ] 实现成就解锁
  - 检查是否已解锁
  - 插入user_achievement记录
  - 发送成就解锁通知
  - 奖励经验值（exp_reward）
  - 检查等级提升

- [ ] 实现成就进度显示
  - 已解锁：显示解锁时间
  - 未解锁：显示进度（如7/10）

- [ ] AchievementController.java - 成就接口
  - GET /api/achievements - 获取成就列表

### 5. 连续登录记录（1.5小时）
- [ ] LoginStreakService.java - 连续登录服务
  - recordLogin(Long userId) - 记录登录
  - getLoginStreak(Long userId) - 获取连续登录天数
  - updateStreak() - 更新连续登录天数（定时任务）

- [ ] 实现连续登录逻辑
  - 查询login_streak表
  - 如果今天首次登录：
    * 如果last_login_date是昨天：current_streak+1
    * 如果last_login_date不是昨天：current_streak=1（断签）
  * 更新last_login_date为今天
  * 如果current_streak > max_streak：更新max_streak
  * 检查成就解锁（login_streak_7、login_streak_30）

### 6. 用户主页（1.5小时）
- [ ] UserService - 扩展服务
  - getUserProfile(Long userId) - 获取用户主页信息
  - getUserActivity(Long userId, int page, int pageSize) - 获取用户动态

- [ ] 实现用户主页
  - 基本信息（昵称、头像、等级、简介）
  - 统计数据（作品数、帖子数、粉丝数、关注数）
  - 最新作品
  - 最新帖子
  - 成就展示

- [ ] 实现用户动态
  - 发布作品
  - 发布帖子
  - 发表评论
  - 获得成就
  - 按时间倒序

- [ ] UserController - 扩展接口
  - GET /api/users/{id}/profile - 获取用户主页
  - GET /api/users/{id}/activity - 获取用户动态

### 7. 黑名单功能（1小时）
- [ ] BlacklistService.java - 黑名单服务
  - blockUser(Long userId, Long blockedUserId) - 拉黑用户
  - unblockUser(Long userId, Long blockedUserId) - 取消拉黑
  - isBlocked(Long userId, Long targetUserId) - 检查是否已拉黑

- [ ] 实现功能
  - 插入user_blacklist记录
  - 拉黑后同时取消关注
  - 过滤被拉黑用户的内容

- [ ] UserController - 黑名单接口
  - POST /api/users/{id}/block - 拉黑用户
  - DELETE /api/users/{id}/block - 取消拉黑
  - GET /api/users/me/blacklist - 获取黑名单

### 1. 实体类和Mapper

**时间：** 1.5小时 ⬆️

#### 创建实体类

- `UserFollow.java`（关注关系表）
- `UserAchievement.java`（用户成就表）
- `AchievementConfig.java`（成就配置表）
- `Notification.java`（通知表）🆕
- `UserActivity.java`（用户动态表）🆕
- `UserBlacklist.java`（黑名单表）🆕
- `LoginStreak.java`（连续登录表）🆕

#### 创建Mapper接口

- `UserFollowMapper.java`
- `UserAchievementMapper.java`
- `AchievementConfigMapper.java`
- `NotificationMapper.java` 🆕
- `UserActivityMapper.java` 🆕
- `UserBlacklistMapper.java`
- `LoginStreakMapper.java`

#### 创建DTO和VO类

- `UserProfileVO.java`（用户主页返回）
- `UserSimpleVO.java`（用户简要信息）
- `AchievementVO.java`（成就返回）
- `NotificationVO.java`（通知返回）🆕
- `ActivityVO.java`（动态返回）🆕

---

### 2. 统计更新服务

**时间：** 1小时 🆕

替代触发器，统一管理所有统计字段的更新

#### `UserStatsUpdateService.java` - 用户统计更新服务

**`incrementFollowingCount(Long userId)` - 关注数+1**

```sql
UPDATE user_stats
SET following_count = following_count + 1
WHERE user_id = ?
```

**`decrementFollowingCount(Long userId)` - 关注数-1**

**`incrementFollowersCount(Long userId)` - 粉丝数+1**

**`decrementFollowersCount(Long userId)` - 粉丝数-1**

**`incrementWorksCount(Long userId)` - 作品数+1**

**`incrementPostsCount(Long userId)` - 帖子数+1**

**`incrementCommentsCount(Long userId)` - 评论数+1**

**`incrementLikesReceived(Long userId)` - 获赞数+1**

#### 使用事务保证一致性 🔄

- 与主操作在同一事务中
- 使用`@Transactional`注解
- 失败时回滚

---

### 3. 关注功能

**时间：** 2.5小时

#### `UserFollowService.java` - 关注服务

**`followUser(Long followerId, Long followingId)`**

**参数校验**

- 不能关注自己
- 目标用户存在
- 目标用户未被拉黑

**检查是否已关注**

**检查关注上限（单用户最多关注2000人）** 🆕

**插入关注记录**

```sql
INSERT INTO user_follow (follower_id, following_id)
VALUES (?, ?)
```

**更新统计（调用`UserStatsUpdateService`）**

- `follower`的`following_count+1`
- `following`的`followers_count+1`

**记录用户动态（调用`ActivityService`）** 🆕

**发送通知给被关注者（调用`NotificationService`）** 🆕

**异步检查成就（调用`AchievementService`）**

**`unfollowUser(Long followerId, Long followingId)`**

- 删除关注记录
- 更新统计（-1）
- 取消相关通知

**`isFollowing(Long followerId, Long followingId)`**

```sql
SELECT COUNT(*) FROM user_follow
WHERE follower_id = ? AND following_id = ?
```

**`isMutualFollowing(Long userId1, Long userId2)` - 是否互关** 🆕

```sql
SELECT COUNT(*) = 2 FROM (
  SELECT 1 FROM user_follow
  WHERE follower_id = ? AND following_id = ?
  UNION ALL
  SELECT 1 FROM user_follow
  WHERE follower_id = ? AND following_id = ?
) t
```

**`getFollowers(Long userId, int page, int pageSize)`**

```sql
SELECT u.*, us.*,
       EXISTS(SELECT 1 FROM user_follow
              WHERE follower_id = ? AND following_id = u.id) as is_following
FROM user_follow f
JOIN user u ON f.follower_id = u.id
JOIN user_stats us ON u.id = us.user_id
WHERE f.following_id = ?
ORDER BY f.created_at DESC
LIMIT ?, ?
```

**`getFollowing(Long userId, int page, int pageSize)`**

- 类似`getFollowers`，但查询条件相反

#### `UserFollowController.java` - 关注接口

- `POST /api/users/{id}/follow` - 关注用户
- `DELETE /api/users/{id}/follow` - 取消关注
- `GET /api/users/{id}/followers` - 获取粉丝列表
- `GET /api/users/{id}/following` - 获取关注列表
- `GET /api/users/{id}/follow-status` - 获取关注状态 🆕

```json
{
  "isFollowing": true,      // 我是否关注了他
  "isFollower": false,       // 他是否关注了我
  "isMutual": false          // 是否互关
}
```

---

### 4. 用户推荐系统

**时间：** 2小时

#### `UserRecommendationService.java` - 用户推荐服务

**`getRecommendations(Long userId, int limit)`**

**推荐算法：**

```sql
SELECT
  u.id, u.username, u.avatar, u.level, u.bio,
  us.works_count, us.followers_count,
  -- 计算推荐分数
  (
    u.level * 10 +                    -- 等级权重
    us.works_count * 2 +               -- 作品数权重
    us.followers_count * 0.5 +         -- 粉丝数权重
    us.posts_count * 1 +               -- 帖子数权重
    DATEDIFF(NOW(), u.last_active_at)  -- 活跃度（最近活跃的分数高）
  ) as score
FROM user u
JOIN user_stats us ON u.id = us.user_id
WHERE u.id != ?                        -- 排除自己
AND u.id NOT IN (                      -- 排除已关注
  SELECT following_id FROM user_follow WHERE follower_id = ?
)
AND u.id NOT IN (                      -- 排除黑名单 🆕
  SELECT blocked_user_id FROM user_blacklist WHERE user_id = ?
)
AND u.last_active_at > DATE_SUB(NOW(), INTERVAL 30 DAY)  -- 30天内活跃
ORDER BY score DESC, RAND()            -- 分数排序+随机打散
LIMIT ?
```

**`getRecommendationsByInterest(Long userId, int limit)` - 基于兴趣推荐** 🆕

- 查找发布过相同主题作品的用户
- 查找在相同帖子下评论的用户
- 查找玩过相同关键字飞花令的用户

#### `UserRecommendationController.java`

- `GET /api/users/recommendations?limit=10` - 获取推荐诗友
- `GET /api/users/recommendations/interest?limit=10` - 基于兴趣推荐

---

### 5. 通知系统

**时间：** 2小时 🆕

支持关注、点赞、评论、成就等通知

#### `NotificationService.java` - 通知服务

**`sendNotification(Long userId, NotificationType type, String content, String link)`**

```sql
INSERT INTO notification (user_id, type, content, link, is_read)
VALUES (?, ?, ?, ?, 0)
```

**`getNotifications(Long userId, Boolean isRead, int page, int pageSize)`**

- 查询用户的通知列表
- 可筛选已读/未读
- 按时间倒序

**`markAsRead(Long notificationId)`**

- 标记单条通知为已读

**`markAllAsRead(Long userId)`**

- 标记所有通知为已读

**`getUnreadCount(Long userId)`**

- 获取未读通知数量

#### 通知类型枚举 🆕

```java
public enum NotificationType {
    FOLLOW,              // 关注通知
    LIKE_WORK,          // 作品被点赞
    LIKE_POST,          // 帖子被点赞
    COMMENT_WORK,       // 作品被评论
    COMMENT_POST,       // 帖子被评论
    REPLY_COMMENT,      // 评论被回复
    ACHIEVEMENT,        // 成就解锁
    SYSTEM              // 系统通知
}
```

#### `NotificationController.java` - 通知接口

- `GET /api/notifications?isRead=false&page=1` - 获取通知列表
- `PUT /api/notifications/{id}/read` - 标记已读
- `PUT /api/notifications/read-all` - 全部标记已读
- `GET /api/notifications/unread-count` - 未读数量

---

### 6. 成就系统

**时间：** 3.5小时 ⬆️

整合第7天的飞花令成就，构建统一的成就体系

#### `AchievementService.java` - 成就服务（统一入口）

**`getAllAchievements(Long userId)`**

```sql
SELECT
  ac.*,
  ua.unlocked_at,
  CASE
    WHEN ua.id IS NOT NULL THEN 1
    ELSE 0
  END as is_unlocked
FROM achievement_config ac
LEFT JOIN user_achievement ua
  ON ac.id = ua.achievement_id AND ua.user_id = ?
ORDER BY ac.type, ac.level
```

**`getUnlockedAchievements(Long userId)`**

- 查询已解锁的成就
- 按解锁时间倒序

**`checkAndUnlock(Long userId, String achievementCode)`**

- 查询成就配置
- 检查是否已解锁
- 验证解锁条件（调用具体的检查方法）
- 如果满足条件，解锁成就
- 奖励经验值
- 发送通知
- 返回解锁结果

**`unlockAchievement(Long userId, Integer achievementId)`**

```sql
INSERT INTO user_achievement (user_id, achievement_id)
VALUES (?, ?)
ON DUPLICATE KEY UPDATE unlocked_at = NOW()
```

#### 具体成就检查器 🆕

**`CreationAchievementChecker.java` - 创作成就检查器**

```java
public boolean checkFirstWork(Long userId) {
    int count = workMapper.countByUserId(userId);
    return count >= 1;
}

public boolean checkWorkMaster10(Long userId) {
    int count = workMapper.countPublishedByUserId(userId);
    return count >= 10;
}

// ... 其他创作成就
```

**`SocialAchievementChecker.java` - 社交成就检查器**

```java
public boolean checkFirstFollow(Long userId) {
    int count = followMapper.countFollowing(userId);
    return count >= 1;
}

public boolean checkPopular10(Long userId) {
    int count = followMapper.countFollowers(userId);
    return count >= 10;
}

// ... 其他社交成就
```

**`GameAchievementChecker.java` - 游戏成就检查器（复用第7天的逻辑）**

```java
@Autowired
private FlyingFlowerAchievementService flyingFlowerService;

public boolean checkFeihuaFirstWin(Long userId) {
    return flyingFlowerService.checkFirstWin(userId);
}
```

**`ActivityAchievementChecker.java` - 活跃成就检查器**

```java
public boolean checkLoginStreak7(Long userId) {
    LoginStreak streak = loginStreakMapper.selectByUserId(userId);
    return streak != null && streak.getCurrentStreak() >= 7;
}
```

#### 成就触发埋点 🔄

在以下位置调用`achievementService.checkAndUnlock()`：

| 触发点 | 检查的成就 |
|--------|-----------|
| 发布作品后 | `first_work`, `work_master_10`, `work_master_50` |
| 关注用户后 | `first_follow` |
| 新增粉丝后 | `popular_10`, `popular_100` |
| 作品被点赞后 | `like_received_100`, `like_received_1000` |
| 飞花令胜利后 | `feihua_first_win`, `feihua_win_10`, `feihua_win_50` |
| 登录后 | `login_streak_7`, `login_streak_30` |
| 发布帖子后 | `post_count_10`, `post_count_50` |
| 发表评论后 | `comment_count_50`, `comment_count_100` |

#### 成就进度计算 🆕

```java
public AchievementProgressVO getProgress(Long userId, String code) {
    int current = getCurrentValue(userId, code);
    int target = getTargetValue(code);

    return AchievementProgressVO.builder()
        .achievementCode(code)
        .current(current)
        .target(target)
        .progress((current * 100) / target)
        .isCompleted(current >= target)
        .build();
}
```

#### `AchievementController.java` - 成就接口

- `GET /api/achievements` - 获取所有成就
- `GET /api/achievements/unlocked` - 获取已解锁成就
- `GET /api/achievements/{code}/progress` - 获取成就进度

---

### 7. 连续登录系统

**时间：** 1.5小时

#### `LoginStreakService.java` - 连续登录服务

**`recordLogin(Long userId)`**

- 查询`login_streak`表
- 获取今日日期（`yyyy-MM-dd`）
- 判断逻辑：

```java
if (streak == null) {
    // 首次登录
    createNewStreak(userId, 1);
} else if (isToday(streak.getLastLoginDate())) {
    // 今天已登录，不处理
    return streak;
} else if (isYesterday(streak.getLastLoginDate())) {
    // 连续登录
    streak.setCurrentStreak(streak.getCurrentStreak() + 1);
    streak.setLastLoginDate(LocalDate.now());
    if (streak.getCurrentStreak() > streak.getMaxStreak()) {
        streak.setMaxStreak(streak.getCurrentStreak());
    }
} else {
    // 断签
    streak.setCurrentStreak(1);
    streak.setLastLoginDate(LocalDate.now());
}
streakMapper.updateById(streak);
```

- 检查登录成就（7天、30天）
- 返回当前连续天数

**`getLoginStreak(Long userId)`**

- 返回当前连续登录天数
- 返回历史最高天数

#### `@Scheduled`定时任务 🆕

- 每天凌晨1点执行
- 检查所有用户的连续登录状态
- 对于昨天未登录的用户，`current_streak`重置为0

#### 在登录接口中集成

```java
// AuthService.login()
public Result login(...) {
    // ... 原有登录逻辑

    // 记录登录
    loginStreakService.recordLogin(userId);

    return Result.success(token);
}
```

---

### 8. 用户动态记录

**时间：** 1.5小时 🆕

#### `UserActivityService.java` - 用户动态服务

**`recordActivity(Long userId, ActivityType type, Long targetId, String content)`**

```sql
INSERT INTO user_activity (user_id, type, target_id, content)
VALUES (?, ?, ?, ?)
```

**`getUserActivity(Long userId, int page, int pageSize)`**

```sql
SELECT * FROM user_activity
WHERE user_id = ?
ORDER BY created_at DESC
LIMIT ?, ?
```

返回格式：

```json
{
  "id": 1,
  "type": "PUBLISH_WORK",
  "content": "发布了作品《忆江南》",
  "targetId": 123,
  "targetTitle": "忆江南",
  "createdAt": "2025-12-26T10:00:00Z"
}
```

**`getFollowingActivity(Long userId, int page, int pageSize)` - 关注的人的动态**

```sql
SELECT a.* FROM user_activity a
JOIN user_follow f ON a.user_id = f.following_id
WHERE f.follower_id = ?
ORDER BY a.created_at DESC
LIMIT ?, ?
```

#### 动态类型枚举 🆕

```java
public enum ActivityType {
    PUBLISH_WORK,      // 发布作品
    PUBLISH_POST,      // 发布帖子
    COMMENT,           // 发表评论
    LIKE,              // 点赞
    FOLLOW,            // 关注用户
    UNLOCK_ACHIEVEMENT // 解锁成就
}
```

#### 在各个操作中埋点记录动态

- 发布作品：`recordActivity(userId, PUBLISH_WORK, workId, title)`
- 发布帖子：`recordActivity(userId, PUBLISH_POST, postId, title)`
- 解锁成就：`recordActivity(userId, UNLOCK_ACHIEVEMENT, achievementId, name)`

---

### 9. 用户主页

**时间：** 2小时

#### `UserService.java` - 扩展服务

**`getUserProfile(Long userId, Long viewerId)`**

- 查询用户基本信息
- 查询用户统计数据
- 查询关注状态（如果有`viewerId`）
- 查询最新作品（3篇）
- 查询最新帖子（3篇）
- 查询成就展示（已解锁的前6个）
- 查询连续登录天数

返回：

```json
{
  "user": {
    "id": "123",
    "username": "诗词爱好者",
    "avatar": "https://...",
    "level": 5,
    "levelName": "才高八斗",
    "bio": "热爱古典诗词...",
    "location": "杭州",
    "joinDate": "2025-01-01"
  },
  "stats": {
    "worksCount": 15,
    "postsCount": 30,
    "followersCount": 100,
    "followingCount": 50,
    "likesReceived": 500,
    "loginStreak": 7
  },
  "followStatus": {
    "isFollowing": true,
    "isFollower": false,
    "isMutual": false
  },
  "recentWorks": [ /* 最新作品 */ ],
  "recentPosts": [ /* 最新帖子 */ ],
  "achievements": [ /* 成就展示 */ ]
}
```

#### `UserController.java` - 扩展接口

- `GET /api/users/{id}/profile` - 获取用户主页
- `GET /api/users/{id}/activity?page=1&pageSize=20` - 获取用户动态

---

### 10. 黑名单功能

**时间：** 1.5小时

#### `UserBlacklistService.java` - 黑名单服务

**`blockUser(Long userId, Long blockedUserId)`**

- 参数校验（不能拉黑自己）
- 检查是否已拉黑
- 插入黑名单记录

```sql
INSERT INTO user_blacklist (user_id, blocked_user_id)
VALUES (?, ?)
```

**如果互相关注，取消关注**

```java
if (followService.isFollowing(userId, blockedUserId)) {
    followService.unfollowUser(userId, blockedUserId);
}
if (followService.isFollowing(blockedUserId, userId)) {
    followService.unfollowUser(blockedUserId, userId);
}
```

**`unblockUser(Long userId, Long blockedUserId)`**

```sql
DELETE FROM user_blacklist
WHERE user_id = ? AND blocked_user_id = ?
```

**`isBlocked(Long userId, Long targetUserId)`**

```sql
SELECT COUNT(*) FROM user_blacklist
WHERE user_id = ? AND blocked_user_id = ?
```

**`getBlacklist(Long userId, int page, int pageSize)`**

- 查询黑名单列表

#### 黑名单过滤集成 🔄

在以下查询中过滤被拉黑用户：

- 帖子列表：`WHERE post.user_id NOT IN (SELECT blocked_user_id FROM user_blacklist WHERE user_id = ?)`
- 评论列表：同上
- 搜索结果：同上
- 推荐用户：同上（已在推荐算法中实现）
- 飞花令匹配：同上 🆕

#### `UserBlacklistController.java` - 黑名单接口

- `POST /api/users/{id}/block` - 拉黑用户
- `DELETE /api/users/{id}/unblock` - 取消拉黑
- `GET /api/users/me/blacklist?page=1&pageSize=20` - 我的黑名单

---

## ✅ 优化后的验收标准

### 关注功能

- ✅ 可以关注和取消关注用户
- ✅ 不能关注自己
- ✅ 不能关注超过2000人
- ✅ 粉丝数和关注数统计准确
- ✅ 可以查看粉丝列表和关注列表
- ✅ 显示互相关注状态
- ✅ 关注后发送通知

### 推荐系统

- ✅ 可以获取推荐诗友（根据等级、作品数、粉丝数等）
- ✅ 推荐结果不包含自己、已关注、黑名单用户
- ✅ 可以获取基于兴趣的推荐

### 通知系统

- ✅ 可以查看通知列表（关注、点赞、评论等）
- ✅ 可以查看未读通知数量
- ✅ 可以标记通知为已读
- ✅ 可以全部标记为已读

### 成就系统

- ✅ 可以查看所有成就及解锁状态
- ✅ 创作成就正确触发（发布作品）
- ✅ 社交成就正确触发（关注、粉丝、点赞）
- ✅ 游戏成就正确触发（飞花令胜利）
- ✅ 活跃成就正确触发（连续登录、发帖、评论）
- ✅ 成就解锁后发送通知
- ✅ 成就解锁奖励经验值
- ✅ 可以查看成就进度

### 连续登录

- ✅ 连续登录天数统计正确
- ✅ 断签后重新计算（从1开始）
- ✅ 记录历史最高连续天数
- ✅ 连续登录7天/30天解锁成就

### 用户主页

- ✅ 可以查看用户主页（基本信息、统计、作品、帖子、成就）
- ✅ 可以查看用户动态
- ✅ 可以查看关注的人的动态

### 黑名单

- ✅ 可以拉黑用户
- ✅ 拉黑后自动取消关注
- ✅ 黑名单用户的内容被过滤（帖子、评论、搜索）
- ✅ 黑名单用户不出现在推荐中
- ✅ 可以查看黑名单列表
- ✅ 可以取消拉黑

---

## 📝 补充注意事项

### 性能优化

**关注关系查询：**

```sql
-- 添加组合索引
CREATE INDEX idx_follow_relation
ON user_follow(follower_id, following_id);

CREATE INDEX idx_follow_reverse
ON user_follow(following_id, follower_id);
```

**统计字段更新：**

- 使用Redis缓存统计数据
- 每小时同步一次到数据库
- 关键操作实时更新

**通知查询优化：**

```sql
CREATE INDEX idx_notification_user_read
ON notification(user_id, is_read, created_at DESC);
```

### 并发控制

**关注操作加锁：**

```java
String lockKey = "follow:" + followerId + ":" + followingId;
if (redisLock.tryLock(lockKey, 3)) {
    // 执行关注逻辑
}
```

**成就解锁幂等性：**

```sql
-- 使用ON DUPLICATE KEY避免重复解锁
INSERT INTO user_achievement (user_id, achievement_id)
VALUES (?, ?)
ON DUPLICATE KEY UPDATE unlocked_at = unlocked_at
```

### 数据一致性

1. **关注和统计更新必须在同一事务**
2. **黑名单和取消关注必须在同一事务**
3. **成就解锁和经验奖励必须在同一事务**

### 防刷机制

1. **关注频率限制**：1分钟最多关注10人
2. **成就检查去重**：使用Redis记录最近1小时已检查的成就
3. **动态记录限流**：5分钟内相同类型动态只记录一次

### 测试要点

1. 用户A关注用户B，验证双方统计数据正确
2. 用户A取消关注用户B，验证数据回滚
3. 用户A拉黑用户B，验证关注自动取消
4. 连续7天登录，验证成就解锁
5. 中间断签，验证连续天数重置
6. 发布第10篇作品，验证成就解锁
7. 并发100人关注同一用户，验证粉丝数准确

---

## ✅ 验收标准

1. 可以关注和取消关注用户
2. 粉丝数和关注数统计准确
3. 可以获取推荐诗友
4. 可以查看所有成就
5. 成就解锁条件正确触发
6. 成就解锁后发送通知
7. 成就解锁奖励经验值
8. 连续登录天数统计正确
9. 断签后重新计算连续天数
10. 可以查看用户主页
11. 可以拉黑用户

---

## 📝 注意事项

- 关注和成就解锁都需要异步发送通知
- 成就检查要在相关操作后立即调用
- 连续登录判断要考虑时区问题
- 用户主页要考虑隐私设置
- 拉黑后要隐藏对方内容

---

## 🔗 参考文档

- [poem_design.md](./poem_design.md) - 用户关系模块（2.6节）、成就系统（2.7节）
- [poem_system_check.md](./poem_system_check.md) - 用户关系测试用例（第6节）、成就测试用例（第7节）