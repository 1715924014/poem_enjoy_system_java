# 第9天：通知系统与管理功能

## 📋 今日目标

### 1. 通知系统（3.5小时）
- [ ] 创建实体类和Mapper
  - Notification.java（通知表）
  - NotificationMapper.java

- [ ] NotificationService.java - 通知服务
  - createNotification(Long userId, String type, String title, String content) - 创建通知
  - getNotifications(Long userId, Boolean isRead, int page, int pageSize) - 获取通知列表
  - getUnreadCount(Long userId) - 获取未读数量
  - markAsRead(Long userId, Long notificationId) - 标记为已读
  - markAllAsRead(Long userId) - 全部标记为已读
  - deleteNotification(Long userId, Long notificationId) - 删除通知

- [ ] 实现通知类型
  - like: 点赞通知
    * XX点赞了你的帖子/作品/评论
  - comment: 评论通知
    * XX评论了你的帖子
    * XX回复了你的评论
  - follow: 关注通知
    * XX关注了你
  - achievement: 成就通知
    * 恭喜你解锁成就"XX"，获得XX经验
  - system: 系统通知
    * 系统公告、活动通知

- [ ] 实现通知创建
  - 异步创建（使用@Async或消息队列）
  - 包含关联信息（related_type, related_id）
  - 包含发送者信息（sender_id）

- [ ] 实现未读计数
  - 存储到Redis（key: notification:unread:{userId}）
  - 每创建一个通知，计数+1
  - 标记已读时，计数-1
  - 全部已读时，计数清零

- [ ] NotificationController.java - 通知接口
  - GET /api/notifications - 获取通知列表
  - GET /api/notifications/unread-count - 获取未读数量
  - PATCH /api/notifications/{id}/read - 标记为已读
  - PATCH /api/notifications/read-all - 全部标记为已读
  - DELETE /api/notifications/{id} - 删除通知

- [ ] WebSocket实时推送
  - 新通知通过WebSocket实时推送给用户
  - 前端显示红点提示

### 2. 举报管理（2.5小时）
- [ ] 创建实体类和Mapper
  - Report.java（举报表）
  - ReportMapper.java

- [ ] ReportService.java - 举报服务
  - createReport(Long userId, String targetType, Long targetId, String reason, String description) - 创建举报
  - getReports(String status, int page, int pageSize) - 获取举报列表（管理员）
  - handleReport(Long adminId, Long reportId, String action, String note) - 处理举报

- [ ] 实现举报功能
  - targetType: post/comment/work/user
  - reason: spam/abuse/porn/politics/other
  - 支持上传截图证据（images字段，JSON数组）
  - 状态：pending/processing/resolved/rejected

- [ ] 实现举报处理（管理员）
  - action: delete（删除内容）/warn（警告）/ignore（忽略）
  - 更新report状态为resolved
  - 如果是delete，软删除目标内容
  - 记录操作日志
  * 发送通知给举报者和被举报者

- [ ] ReportController.java - 举报接口
  - POST /api/reports - 提交举报
  - GET /api/admin/reports - 获取举报列表（管理员）
  - POST /api/admin/reports/{id}/handle - 处理举报（管理员）

### 3. 管理员功能（2小时）
- [ ] 创建实体类和Mapper
  - Admin.java（管理员表）
  - AdminMapper.java

- [ ] AdminService.java - 管理员服务
  - createAdmin(Long userId, String role) - 创建管理员
  - deleteAdmin(Long userId) - 删除管理员
  - getAdminList(int page, int pageSize) - 获取管理员列表
  - checkPermission(Long userId, String permission) - 检查权限

- [ ] 实现权限管理
  - 角色：super_admin/admin/moderator
  - 权限列表（JSON格式）
    * user_manage: 用户管理
    * content_manage: 内容管理
    * report_handle: 举报处理
    * config_manage: 配置管理

- [ ] AdminController.java - 管理员接口
  - POST /api/admin/admins - 创建管理员
  - DELETE /api/admin/admins/{id} - 删除管理员
  - GET /api/admin/admins - 获取管理员列表

- [ ] 权限拦截器
  - AdminPermissionInterceptor.java
  - 检查用户是否有管理员权限
  - 检查是否有特定操作权限

### 4. 系统配置管理（1.5小时）
- [ ] SystemConfigService.java - 系统配置服务
  - getConfig(String key) - 获取配置
  - setConfig(String key, String value) - 设置配置
  - getAllConfigs() - 获取所有配置

- [ ] 实现功能
  - 支持动态配置
  - 存储到system_config表
  - 缓存到Redis

- [ ] 预设配置项
  * site_name: 网站名称
  * site_description: 网站描述
  * register_switch: 注册开关
  * upload_max_size: 上传文件大小限制
  * ai_meter_check_switch: AI格律检查开关

- [ ] SystemConfigController.java - 配置接口
  - GET /api/admin/configs - 获取所有配置（管理员）
  - PUT /api/admin/configs - 更新配置（管理员）

### 5. 内容审核（2小时）
- [ ] ContentModerationService.java - 内容审核服务
  - checkSensitiveWord(String content) - 检查敏感词
  - moderateContent(String content) - 内容审核

- [ ] 实现敏感词过滤
  * 查询sensitive_word表
  * level=1: 轻度，替换为***
  * level=2: 中度，提交审核
  * level=3: 重度，拒绝提交

- [ ] 集成第三方审核服务（可选）
  * 阿里云内容安全
  * 腾讯云天御
  * 检测色情、政治、辱骂等内容

- [ ] 在发帖、评论、发布作品时调用审核
  * 审核不通过，返回错误信息
  * 提交人工审核（status=2）

### 6. 数据统计与看板（1.5小时）
- [ ] AdminStatsService.java - 统计服务
  * getDashboardStats() - 获取看板统计数据
  * getUserStats() - 用户统计
  * getContentStats() - 内容统计
  * getGameStats() - 游戏统计

- [ ] 实现统计功能
  * 今日新增用户
  * 总用户数
  * 今日新增帖子
  * 今日新增作品
  * 今日飞花令场次
  * 举报待处理数量

- [ ] AdminController.java - 统计接口
  * GET /api/admin/stats/dashboard - 看板统计
  * GET /api/admin/stats/users - 用户统计
  * GET /api/admin/stats/content - 内容统计

完成通知系统、举报管理、系统管理等功能。

## 🎯 核心任务

### 1. 管理员权限体系

**时间：** 2小时

#### `AdminService.java` - 管理员服务

> 说明：复用`user`表的`role`字段，不新建`Admin`表 🔄

**`setAdminRole(Long userId, String role)`**

```sql
UPDATE user SET role = ? WHERE id = ?
```

`role`可选值：

- `user`: 普通用户
- `moderator`: 版主（可处理举报）
- `admin`: 管理员（可管理内容和用户）
- `super_admin`: 超级管理员（可管理配置和其他管理员）

**`getAdminList(int page, int pageSize)`**

```sql
SELECT u.*, us.* FROM user u
JOIN user_stats us ON u.id = us.user_id
WHERE u.role IN ('moderator', 'admin', 'super_admin')
ORDER BY u.created_at DESC
LIMIT ?, ?
```

**`checkPermission(Long userId, String permission)`**

```java
// 权限映射
Map<String, Set<String>> rolePermissions = Map.of(
    "super_admin", Set.of("*"),  // 所有权限
    "admin", Set.of("user_manage", "content_manage", "report_handle", "stats_view"),
    "moderator", Set.of("report_handle", "content_manage")
);

String userRole = getUserRole(userId);
return rolePermissions.get(userRole).contains(permission)
       || rolePermissions.get(userRole).contains("*");
```

#### `AdminPermissionInterceptor.java` - 权限拦截器 🆕

```java
@Component
public class AdminPermissionInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) {
        // 从token解析userId
        Long userId = JwtUtil.getUserIdFromRequest(request);

        // 检查是否是管理员
        String role = adminService.getUserRole(userId);
        if (!"admin".equals(role) && !"super_admin".equals(role)) {
            throw new ForbiddenException("无管理员权限");
        }

        // 检查具体权限（从注解获取）
        RequirePermission annotation = getAnnotation(handler);
        if (annotation != null) {
            String permission = annotation.value();
            if (!adminService.checkPermission(userId, permission)) {
                throw new ForbiddenException("权限不足");
            }
        }

        return true;
    }
}
```

#### `@RequirePermission`注解 🆕

```java
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RequirePermission {
    String value(); // 权限代码：user_manage, content_manage等
}
```

#### `AdminController.java` - 管理员接口

- `POST /api/admin/admins/{id}/role` - 设置用户角色（仅super_admin）
- `GET /api/admin/admins` - 获取管理员列表
- `GET /api/admin/me/permissions` - 获取我的权限列表

---

### 2. 举报管理系统

**时间：** 3小时 ⬆️

#### 创建实体类和Mapper

- `Report.java`（举报表）
- `ReportMapper.java`

#### `ReportService.java` - 举报服务

**`createReport(ReportDTO dto)`**

**参数校验**

- `targetType`: `post`/`comment`/`work`/`user`
- `reason`: `spam`/`abuse`/`porn`/`politics`/`violence`/`other`
- `description`: 50-500字
- `images`: 最多3张截图

**检查重复举报（24小时内同一用户对同一目标只能举报一次）**

```sql
SELECT COUNT(*) FROM report
WHERE user_id = ? AND target_type = ? AND target_id = ?
AND created_at > DATE_SUB(NOW(), INTERVAL 24 HOUR)
```

**插入举报记录**

```sql
INSERT INTO report (user_id, target_type, target_id, reason, description, images, status)
VALUES (?, ?, ?, ?, ?, ?, 'pending')
```

**自动处理逻辑** 🆕

- 查询该目标最近7天的举报次数
- 如果≥5次：自动将内容`status`改为2（待审核）
- 如果≥10次：自动下架（`status=0`）
- 通知被举报者："您的内容因多次被举报已被暂时下架"

**`getReports(ReportQueryDTO query)`**

```sql
SELECT r.*, u1.username as reporter_name, u2.username as target_user_name
FROM report r
LEFT JOIN user u1 ON r.user_id = u1.id
LEFT JOIN user u2 ON r.target_user_id = u2.id  -- 被举报的用户
WHERE (r.status = ? OR ? IS NULL)
AND (r.target_type = ? OR ? IS NULL)
AND (r.reason = ? OR ? IS NULL)
ORDER BY
  CASE WHEN r.status = 'pending' THEN 0 ELSE 1 END,  -- pending优先
  r.created_at DESC
LIMIT ?, ?
```

**`handleReport(Long adminId, Long reportId, HandleReportDTO dto)`**

```java
// dto包含：action, note

@Transactional
public void handleReport(Long adminId, Long reportId, HandleReportDTO dto) {
    Report report = reportMapper.selectById(reportId);

    // 1. 更新举报状态
    report.setStatus(dto.getAction().equals("ignore") ? "rejected" : "resolved");
    report.setHandlerId(adminId);
    report.setHandleNote(dto.getNote());
    report.setHandledAt(LocalDateTime.now());
    reportMapper.updateById(report);

    // 2. 执行对应操作
    switch (dto.getAction()) {
        case "delete":
            deleteContent(report);
            break;
        case "warn":
            warnUser(report);
            break;
        case "ban":
            banUser(report);
            break;
        case "ignore":
            // 不做处理
            break;
    }

    // 3. 记录操作日志
    operationLogService.log(adminId, "HANDLE_REPORT", report.getId());

    // 4. 发送通知
    notificationService.sendNotification(
        report.getUserId(),
        NotificationType.SYSTEM,
        "您的举报已被处理",
        "/reports/" + reportId
    );
}
```

**`deleteContent(Report report)` - 删除内容** 🆕

```java
switch (report.getTargetType()) {
    case "post":
        postService.softDelete(report.getTargetId());
        break;
    case "comment":
        commentService.softDelete(report.getTargetId());
        break;
    case "work":
        workService.softDelete(report.getTargetId());
        break;
    case "user":
        // 禁用用户账号
        userService.disableAccount(report.getTargetUserId(), "违规内容");
        break;
}

// 通知被处理用户
notificationService.sendNotification(
    report.getTargetUserId(),
    NotificationType.SYSTEM,
    "您的内容因违规已被删除",
    null
);
```

**`warnUser(Report report)` - 警告用户** 🆕

```java
// 增加警告次数
userService.incrementWarningCount(report.getTargetUserId());

// 发送警告通知
notificationService.sendNotification(
    report.getTargetUserId(),
    NotificationType.SYSTEM,
    "您的行为违反社区规则，已被警告",
    null
);

// 如果警告次数≥3，自动禁用账号7天
int warningCount = userService.getWarningCount(report.getTargetUserId());
if (warningCount >= 3) {
    userService.banAccount(report.getTargetUserId(), 7, "累计3次警告");
}
```

**`banUser(Report report)` - 封禁用户** 🆕

```java
// 封禁账号
userService.banAccount(report.getTargetUserId(), 30, "违反社区规则");

// 下架该用户所有内容
postService.hideAllByUser(report.getTargetUserId());
workService.hideAllByUser(report.getTargetUserId());
commentService.hideAllByUser(report.getTargetUserId());
```

#### `ReportController.java` - 举报接口

- `POST /api/reports` - 提交举报
- `GET /api/admin/reports?status=pending&page=1` - 获取举报列表（管理员）
- `POST /api/admin/reports/{id}/handle` - 处理举报（管理员）
- `GET /api/admin/reports/stats` - 举报统计（管理员）

---

### 3. 内容审核系统

**时间：** 3小时 ⬆️

#### 创建敏感词表 🆕

```sql
CREATE TABLE IF NOT EXISTS sensitive_word (
  id INT PRIMARY KEY AUTO_INCREMENT,
  word VARCHAR(50) NOT NULL COMMENT '敏感词',
  level TINYINT NOT NULL COMMENT '级别：1轻度 2中度 3重度',
  category VARCHAR(20) COMMENT '分类：politics/porn/abuse',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_word (word)
) COMMENT '敏感词表';

-- 初始化一些敏感词
INSERT INTO sensitive_word (word, level, category) VALUES
('政治敏感词1', 3, 'politics'),
('色情词1', 3, 'porn'),
('辱骂词1', 2, 'abuse');
```

#### `SensitiveWordService.java` - 敏感词服务 🆕

**`loadSensitiveWords()` - 加载敏感词到内存**

```java
// 使用DFA算法（确定有限状态自动机）
private Map<String, Map> sensitiveWordMap = new HashMap<>();

@PostConstruct
public void init() {
    List<SensitiveWord> words = sensitiveWordMapper.selectList(null);
    for (SensitiveWord word : words) {
        addWord(word.getWord(), word.getLevel());
    }
}
```

**`checkContent(String content)` - 检查内容**

```java
public CheckResult check(String content) {
    List<MatchedWord> matches = new ArrayList<>();
    int maxLevel = 0;

    for (int i = 0; i < content.length(); i++) {
        int length = checkWord(content, i);
        if (length > 0) {
            String word = content.substring(i, i + length);
            int level = getWordLevel(word);
            matches.add(new MatchedWord(word, level, i));
            maxLevel = Math.max(maxLevel, level);
            i += length - 1;
        }
    }

    return new CheckResult(maxLevel, matches);
}
```

**`filterContent(String content)` - 过滤敏感词**

```java
public String filter(String content) {
    CheckResult result = check(content);

    for (MatchedWord match : result.getMatches()) {
        if (match.getLevel() <= 2) {  // 只过滤轻度和中度
            String replacement = "*".repeat(match.getWord().length());
            content = content.replace(match.getWord(), replacement);
        }
    }

    return content;
}
```

#### `ContentModerationService.java` - 内容审核服务

**`moderateContent(String content, String type)`**

```java
public ModerationResult moderate(String content, String type) {
    // 1. 敏感词检查
    CheckResult sensitiveResult = sensitiveWordService.check(content);

    if (sensitiveResult.getMaxLevel() >= 3) {
        // 重度敏感词，直接拒绝
        return ModerationResult.reject("内容包含违规词汇");
    }

    if (sensitiveResult.getMaxLevel() == 2) {
        // 中度敏感词，提交人工审核
        return ModerationResult.review("内容需要人工审核");
    }

    // 2. 第三方审核（可选）🆕
    if (enableThirdPartyCheck) {
        ThirdPartyResult thirdResult = aliyunContentSecurity.check(content);
        if (!thirdResult.isPass()) {
            return ModerationResult.review(thirdResult.getReason());
        }
    }

    // 3. 规则检查
    if (content.length() > 10000) {
        return ModerationResult.reject("内容过长");
    }

    if (hasRepetitiveContent(content)) {
        return ModerationResult.review("疑似垃圾内容");
    }

    return ModerationResult.pass();
}
```

**`hasRepetitiveContent(String content)` - 检测重复内容** 🆕

```java
// 简单实现：检测相同字符连续出现
int maxRepeat = 0;
char lastChar = 0;
int currentRepeat = 0;

for (char c : content.toCharArray()) {
    if (c == lastChar) {
        currentRepeat++;
        maxRepeat = Math.max(maxRepeat, currentRepeat);
    } else {
        currentRepeat = 1;
        lastChar = c;
    }
}

return maxRepeat > 10;  // 相同字符连续超过10次
```

#### 集成到业务逻辑 🔄

```java
// PostService.createPost()
public Post createPost(CreatePostDTO dto) {
    // 审核内容
    ModerationResult result = contentModerationService.moderate(
        dto.getTitle() + dto.getContent(),
        "post"
    );

    if (result.getStatus() == ModerationStatus.REJECTED) {
        throw new BusinessException(result.getReason());
    }

    Post post = new Post();
    // ... 设置字段

    if (result.getStatus() == ModerationStatus.REVIEW) {
        post.setStatus(2);  // 待审核
        post.setReviewReason(result.getReason());
    } else {
        post.setStatus(1);  // 正常
    }

    postMapper.insert(post);
    return post;
}
```

#### 人工审核接口 🆕

- `GET /api/admin/review/pending?type=post&page=1` - 待审核内容列表
- `POST /api/admin/review/{id}/approve` - 审核通过
- `POST /api/admin/review/{id}/reject` - 审核拒绝

---

### 4. 系统配置管理

**时间：** 2小时

#### 创建系统配置表 🆕

```sql
CREATE TABLE IF NOT EXISTS system_config (
  id INT PRIMARY KEY AUTO_INCREMENT,
  config_key VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键',
  config_value TEXT COMMENT '配置值',
  description VARCHAR(200) COMMENT '配置说明',
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  updated_by BIGINT COMMENT '更新人ID',
  KEY idx_key (config_key)
) COMMENT '系统配置表';
```

#### `SystemConfigService.java` - 系统配置服务

**`getConfig(String key, String defaultValue)`**

```java
// 1. 先从Redis缓存获取
String cacheKey = "config:" + key;
String value = redisTemplate.opsForValue().get(cacheKey);

if (value != null) {
    return value;
}

// 2. 从数据库查询
SystemConfig config = configMapper.selectByKey(key);
if (config == null) {
    return defaultValue;
}

// 3. 写入缓存（永久有效）
redisTemplate.opsForValue().set(cacheKey, config.getConfigValue());

return config.getConfigValue();
```

**`setConfig(String key, String value, Long userId)`**

```java
@Transactional
public void setConfig(String key, String value, Long userId) {
    // 1. 更新数据库
    SystemConfig config = configMapper.selectByKey(key);
    if (config == null) {
        config = new SystemConfig();
        config.setConfigKey(key);
        config.setConfigValue(value);
        config.setUpdatedBy(userId);
        configMapper.insert(config);
    } else {
        config.setConfigValue(value);
        config.setUpdatedBy(userId);
        configMapper.updateById(config);
    }

    // 2. 更新Redis缓存
    String cacheKey = "config:" + key;
    redisTemplate.opsForValue().set(cacheKey, value);

    // 3. 发布配置变更事件（用于通知其他服务器节点）🆕
    redisTemplate.convertAndSend("config:change", key);

    // 4. 记录配置变更日志
    operationLogService.log(userId, "UPDATE_CONFIG", key, value);
}
```

**`getAllConfigs()`**

```sql
SELECT * FROM system_config ORDER BY config_key
```

#### `@RedisMessageListener`监听配置变更 🆕

```java
@Component
public class ConfigChangeListener {

    @Autowired
    private SystemConfigService configService;

    @RedisMessageListener(channel = "config:change")
    public void onConfigChange(String configKey) {
        // 重新加载配置到本地缓存
        configService.reloadConfig(configKey);

        // 触发应用层的配置刷新
        applicationContext.publishEvent(new ConfigChangeEvent(configKey));
    }
}
```

#### 预设配置项初始化 🆕

```sql
INSERT INTO system_config (config_key, config_value, description) VALUES
('site_name', '雅韵诗社', '网站名称'),
('site_description', '中华诗词交流平台', '网站描述'),
('register_enabled', 'true', '注册开关'),
('upload_max_size', '5242880', '上传文件大小限制（字节）'),
('ai_meter_check_enabled', 'true', 'AI格律检查开关'),
('comment_enabled', 'true', '评论功能开关'),
('daily_post_limit', '10', '每日发帖数量限制'),
('min_level_to_post', '1', '发帖最低等级要求');
```

#### `SystemConfigController.java` - 配置接口

- `GET /api/admin/configs` - 获取所有配置（管理员）
- `PUT /api/admin/configs` - 批量更新配置（管理员）
- `GET /api/configs/public` - 获取公开配置（无需登录）

---

### 5. 操作日志系统

**时间：** 1.5小时 🆕

#### `OperationLogService.java` - 操作日志服务

**`log(Long userId, String operationType, Object... params)`**

```java
@Async
public void log(Long userId, String operationType, Object... params) {
    OperationLog log = new OperationLog();
    log.setUserId(userId);
    log.setOperationType(operationType);
    log.setOperationParams(JSON.toJSONString(params));
    log.setIpAddress(RequestUtil.getIpAddress());
    log.setUserAgent(RequestUtil.getUserAgent());

    operationLogMapper.insert(log);
}
```

**`queryLogs(LogQueryDTO query)`**

- 支持按用户、类型、时间范围查询
- 分页返回

#### 重要操作日志类型 🆕

```java
public enum OperationType {
    // 用户操作
    USER_LOGIN,
    USER_REGISTER,
    USER_UPDATE_INFO,
    USER_CHANGE_ROLE,

    // 内容操作
    CREATE_POST,
    DELETE_POST,
    CREATE_WORK,
    DELETE_WORK,

    // 管理操作
    HANDLE_REPORT,
    BAN_USER,
    DELETE_CONTENT,
    UPDATE_CONFIG,

    // 敏感操作
    EXPORT_DATA,
    BATCH_DELETE
}
```

#### `@OperationLog`注解 🆕

```java
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface OperationLog {
    String value();  // 操作类型
    boolean sensitive() default false;  // 是否敏感操作
}

// AOP拦截器
@Aspect
@Component
public class OperationLogAspect {

    @Around("@annotation(operationLog)")
    public Object around(ProceedingJoinPoint pjp, OperationLog operationLog) {
        Long userId = getCurrentUserId();
        Object result = pjp.proceed();

        // 记录日志
        operationLogService.log(userId, operationLog.value(), pjp.getArgs());

        return result;
    }
}
```

#### `OperationLogController.java` - 日志接口

- `GET /api/admin/logs?type=HANDLE_REPORT&userId=123&page=1` - 查询日志

---

### 6. 数据统计看板

**时间：** 2.5小时

#### `AdminStatsService.java` - 统计服务

**`getDashboardStats()`**

```java
public DashboardStatsVO getDashboard() {
    // 今日数据
    LocalDate today = LocalDate.now();
    int todayUsers = userMapper.countByDate(today);
    int todayPosts = postMapper.countByDate(today);
    int todayWorks = workMapper.countByDate(today);
    int todayGames = gameMapper.countByDate(today);

    // 总数据
    int totalUsers = userMapper.count();
    int totalPosts = postMapper.count();
    int totalWorks = workMapper.count();
    int totalGames = gameMapper.count();

    // 待处理数据
    int pendingReports = reportMapper.countByStatus("pending");
    int pendingReviews = getReviewPendingCount();

    // 活跃数据
    int activeUsers = userMapper.countActiveInDays(7);  // 7天内活跃

    return DashboardStatsVO.builder()
        .todayUsers(todayUsers)
        .todayPosts(todayPosts)
        .todayWorks(todayWorks)
        .todayGames(todayGames)
        .totalUsers(totalUsers)
        .totalPosts(totalPosts)
        .totalWorks(totalWorks)
        .totalGames(totalGames)
        .pendingReports(pendingReports)
        .pendingReviews(pendingReviews)
        .activeUsers(activeUsers)
        .build();
}
```

**`getUserStatsChart(String period)` - 用户增长图表** 🆕

```java
public List<ChartDataPoint> getUserStatsChart(String period) {
    // period: week/month/year
    LocalDate endDate = LocalDate.now();
    LocalDate startDate = getStartDate(period);

    List<ChartDataPoint> data = new ArrayList<>();
    for (LocalDate date = startDate; date.isBefore(endDate); date = date.plusDays(1)) {
        int count = userMapper.countByDate(date);
        data.add(new ChartDataPoint(date.toString(), count));
    }

    return data;
}
```

**`getContentStatsChart(String period)` - 内容发布图表**

**`getGameStatsChart(String period)` - 游戏场次图表**

**`getUserLevelDistribution()` - 用户等级分布** 🆕

```sql
SELECT level, COUNT(*) as count
FROM user
GROUP BY level
ORDER BY level
```

**`getPopularKeywords(int limit)` - 热门关键字** 🆕

```sql
SELECT keyword, COUNT(*) as count
FROM flying_flower_game
WHERE created_at > DATE_SUB(NOW(), INTERVAL 30 DAY)
GROUP BY keyword
ORDER BY count DESC
LIMIT ?
```

**`getActiveUsers(int limit)` - 活跃用户排行** 🆕

```sql
SELECT u.*,
       (SELECT COUNT(*) FROM post WHERE user_id = u.id AND created_at > DATE_SUB(NOW(), INTERVAL 7 DAY)) as post_count,
       (SELECT COUNT(*) FROM work WHERE user_id = u.id AND created_at > DATE_SUB(NOW(), INTERVAL 7 DAY)) as work_count,
       (SELECT COUNT(*) FROM comment WHERE user_id = u.id AND created_at > DATE_SUB(NOW(), INTERVAL 7 DAY)) as comment_count
FROM user u
WHERE u.last_active_at > DATE_SUB(NOW(), INTERVAL 7 DAY)
ORDER BY (post_count + work_count + comment_count) DESC
LIMIT ?
```

#### 统计数据缓存策略 🆕

```java
// 看板统计缓存5分钟
@Cacheable(value = "dashboard_stats", key = "'all'", unless = "#result == null")
public DashboardStatsVO getDashboard() { ... }

// 图表数据缓存1小时
@Cacheable(value = "chart_data", key = "#period", unless = "#result == null")
public List<ChartDataPoint> getUserStatsChart(String period) { ... }
```

#### `AdminStatsController.java` - 统计接口

- `GET /api/admin/stats/dashboard` - 看板统计
- `GET /api/admin/stats/users/chart?period=month` - 用户增长图表
- `GET /api/admin/stats/content/chart?period=week` - 内容发布图表
- `GET /api/admin/stats/users/level-distribution` - 用户等级分布
- `GET /api/admin/stats/keywords/popular?limit=10` - 热门关键字
- `GET /api/admin/stats/users/active?limit=20` - 活跃用户排行

---

## ✅ 优化后的验收标准

### 管理员权限

- ✅ 可以设置用户为管理员/版主
- ✅ 管理员接口有权限拦截
- ✅ 不同角色的权限正确区分（super_admin > admin > moderator）
- ✅ 普通用户无法访问管理接口

### 举报系统

- ✅ 可以提交举报（帖子、评论、作品、用户）
- ✅ 24小时内重复举报被拦截
- ✅ 同一内容被举报5次自动待审核
- ✅ 同一内容被举报10次自动下架
- ✅ 管理员可以查看举报列表（按pending优先排序）
- ✅ 管理员可以处理举报（删除/警告/封禁/忽略）
- ✅ 处理后发送通知给举报者和被举报者
- ✅ 用户累计3次警告自动封禁7天

### 内容审核

- ✅ 发帖时自动检查敏感词
- ✅ 轻度敏感词自动替换为***
- ✅ 中度敏感词提交人工审核
- ✅ 重度敏感词直接拒绝提交
- ✅ 管理员可以查看待审核内容列表
- ✅ 管理员可以审核通过/拒绝内容
- ✅ 敏感词库可以动态添加/修改

### 系统配置

- ✅ 可以查看所有系统配置
- ✅ 可以修改配置（仅super_admin）
- ✅ 配置修改后实时生效（热更新）
- ✅ 配置变更记录到操作日志
- ✅ 配置变更通知所有服务器节点（分布式环境）

### 操作日志

- ✅ 所有敏感操作自动记录日志
- ✅ 可以按用户、类型、时间查询日志
- ✅ 日志包含IP地址和User-Agent
- ✅ 日志异步写入不阻塞主流程

### 数据统计

- ✅ 可以查看看板统计（今日数据、总数据、待处理数据）
- ✅ 可以查看用户增长图表（周/月/年）
- ✅ 可以查看内容发布图表
- ✅ 可以查看游戏场次图表
- ✅ 可以查看用户等级分布
- ✅ 可以查看热门关键字Top10
- ✅ 可以查看活跃用户排行
- ✅ 统计数据有缓存，查询性能良好

---

## 📝 补充注意事项

### 性能优化

**举报查询优化：**

```sql
CREATE INDEX idx_report_status_time
ON report(status, created_at DESC);
```

**统计数据缓存：**

- 看板数据缓存5分钟
- 图表数据缓存1小时
- 使用Redis存储

**敏感词检查优化：**

- 使用DFA算法，时间复杂度O(n)
- 敏感词库加载到内存
- 支持动态刷新

### 安全防护

**权限防护：**

- 所有管理接口必须经过`@RequirePermission`校验
- 记录所有管理操作日志
- 敏感操作二次验证（输入密码）

**恶意举报防护：**

- 24小时内重复举报限制
- 举报失败次数过多封禁举报权限
- IP级别的举报频率限制

**数据导出防护：**

- 导出操作记录详细日志
- 大数据量分批导出
- 导出文件添加水印

### 审核效率

**自动审核：**

- 5人举报→待审核
- 10人举报→自动下架
- 减轻人工审核压力

**审核优先级：**

- 被举报次数多的优先
- 重度敏感词内容优先
- 新用户内容优先

**审核工具：**

- 批量审核功能
- 快捷操作按钮
- 审核历史记录

### 测试要点

1. 设置用户为管理员，验证权限生效
2. 普通用户访问管理接口，验证被拦截
3. 提交举报，验证通知发送
4. 同一内容举报10次，验证自动下架
5. 发布包含敏感词的帖子，验证审核流程
6. 修改系统配置，验证热更新生效
7. 处理举报，验证操作日志记录
8. 查看统计看板，验证数据准确性

---

## ✅ 验收标准

1. 点赞、评论、关注时创建通知
2. 成就解锁时发送通知
3. 可以获取通知列表（分页）
4. 未读数量准确
5. 标记已读功能正常
6. WebSocket实时推送通知
7. 可以提交举报
8. 管理员可以处理举报
9. 管理员权限控制正常
10. 可以动态修改系统配置
11. 敏感词过滤功能正常
12. 可以查看数据统计看板

---

## 📝 注意事项

- 通知创建要异步处理，避免阻塞主流程
- 未读计数要保证准确性
- WebSocket推送失败要有降级方案（轮询）
- 举报处理要记录详细日志
- 管理员权限要严格校验
- 敏感词库要定期更新
- 统计数据要考虑缓存

---

## 🔗 参考文档

- [poem_design.md](./poem_design.md) - 通知系统（2.8节）、管理功能（2.9节）
- [poem_system_check.md](./poem_system_check.md) - 通知系统测试用例（第8节）、管理功能测试用例（第9节）