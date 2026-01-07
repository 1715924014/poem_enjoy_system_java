package com.poetry.forum.common;

/**
 * 系统常量定义
 *
 * @author Poetry Forum Team
 * @since 2025-12-29
 */
public class Constants {

    /**
     * Redis Key 前缀
     */
    public static final String REDIS_KEY_PREFIX = "poetry:";

    /**
     * 用户 Session 前缀
     */
    public static final String USER_SESSION_PREFIX = REDIS_KEY_PREFIX + "session:";

    /**
     * 验证码前缀
     */
    public static final String SMS_CODE_PREFIX = REDIS_KEY_PREFIX + "sms:";

    /**
     * 每日一诗缓存 Key
     */
    public static final String DAILY_POEM_KEY = REDIS_KEY_PREFIX + "daily:poem";

    /**
     * 词牌列表缓存 Key
     */
    public static final String CIPAI_LIST_KEY = REDIS_KEY_PREFIX + "cipai:list";

    /**
     * 用户信息缓存 Key
     */
    public static final String USER_INFO_PREFIX = REDIS_KEY_PREFIX + "user:info:";

    /**
     * 排行榜缓存 Key 前缀
     */
    public static final String LEADERBOARD_PREFIX = REDIS_KEY_PREFIX + "leaderboard:";

    /**
     * JWT Token Header Key
     */
    public static final String TOKEN_HEADER = "Authorization";

    /**
     * JWT Token 前缀
     */
    public static final String TOKEN_PREFIX = "Bearer ";

    /**
     * 用户等级枚举
     */
    public static final int[] USER_LEVELS = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10};

    /**
     * 默认头像
     */
    public static final String DEFAULT_AVATAR = "https://your-oss.com/default-avatar.png";

    /**
     * 文件上传大小限制(5MB)
     */
    public static final long MAX_UPLOAD_SIZE = 5 * 1024 * 1024;

    /**
     * 帖子类型枚举
     */
    public interface PostType {
        String DISCUSSION = "discussion";      // 主题讨论
        String APPRECIATION = "appreciation";  // 诗词赏析
        String CREATION = "creation";          // 创作分享
    }

    /**
     * 帖子状态枚举
     */
    public interface PostStatus {
        int DELETED = 0;      // 删除
        int NORMAL = 1;       // 正常
        int REVIEWING = 2;    // 审核中
    }

    /**
     * 作品状态枚举
     */
    public interface WorkStatus {
        String DRAFT = "draft";          // 草稿
        String PUBLISHED = "published";  // 已发布
    }

    /**
     * 收藏类型枚举
     */
    public interface CollectionType {
        String POEM = "poem";    // 诗词
        String POST = "post";    // 帖子
        String WORK = "work";    // 作品
    }

    /**
     * 点赞类型枚举
     */
    public interface LikeType {
        String POST = "post";        // 帖子
        String COMMENT = "comment";  // 评论
        String WORK = "work";        // 作品
    }

    /**
     * 通知类型枚举
     */
    public interface NotificationType {
        String LIKE = "like";          // 点赞
        String COMMENT = "comment";    // 评论
        String FOLLOW = "follow";      // 关注
        String SYSTEM = "system";      // 系统
        String ACHIEVEMENT = "achievement";  // 成就
    }

    /**
     * 飞花令游戏模式
     */
    public interface FlyingFlowerMode {
        String AI = "ai";      // 人机对战
        String PVP = "pvp";    // 玩家对战
    }

    /**
     * 飞花令游戏状态
     */
    public interface FlyingFlowerStatus {
        String WAITING = "waiting";    // 等待
        String PLAYING = "playing";    // 进行中
        String FINISHED = "finished";  // 已结束
    }

    /**
     * 排行榜周期
     */
    public interface LeaderboardPeriod {
        String DAILY = "daily";    // 日榜
        String WEEKLY = "weekly";  // 周榜
        String MONTHLY = "monthly"; // 月榜
        String ALL = "all";        // 总榜
    }

    /**
     * 用户状态
     */
    public interface UserStatus {
        int DISABLED = 0;  // 禁用
        int NORMAL = 1;    // 正常
    }

    /**
     * 性别
     */
    public interface Gender {
        int UNKNOWN = 0;  // 未知
        int MALE = 1;     // 男
        int FEMALE = 2;   // 女
    }

    /**
     * 登录方式
     */
    public interface LoginType {
        String WECHAT = "wechat";  // 微信
        String PHONE = "phone";    // 手机
    }

    /**
     * 敏感词级别
     */
    public interface SensitiveWordLevel {
        int LIGHT = 1;    // 轻度(替换)
        int MEDIUM = 2;   // 中度(审核)
        int HEAVY = 3;    // 重度(拒绝)
    }

    /**
     * 成就类型
     */
    public interface AchievementType {
        String CREATION = "creation";  // 创作
        String SOCIAL = "social";      // 社交
        String GAME = "game";          // 游戏
        String ACTIVITY = "activity";  // 活跃
    }

    private Constants() {
        throw new UnsupportedOperationException("Constants class cannot be instantiated");
    }
}