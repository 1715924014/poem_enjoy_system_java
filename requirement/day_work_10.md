# 第10天：系统集成测试与优化

## 📋 今日目标

完成系统集成、定时任务、性能优化、测试、部署准备。

## 🎯 核心任务

### 1. 定时任务开发

**时间：** 2小时

#### `ScheduledTaskService.java` - 定时任务服务

**`dailyPoemScheduler()` - 每日一诗定时任务**

- 每天凌晨0点执行
- 随机选择一首诗词
- 插入或更新`daily_poem`表
- 清除Redis缓存

```java
@Scheduled(cron = "0 0 0 * * ?")
```

**`leaderboardResetScheduler()` - 排行榜重置任务**

- 日榜：每天凌晨0点重置
- 周榜：每周一凌晨0点重置
- 月榜：每月1号凌晨0点重置

**`hotSearchUpdateScheduler()` - 热门搜索统计任务**

- 每小时执行一次
- 统计`search_history`表
- 更新`hot_search`表
- 计算趋势（up/down/new/stable）

**`cleanupExpiredDataScheduler()` - 清理过期数据任务**

- 每天凌晨3点执行
- 删除过期的`sms_code`记录
- 删除30天前的`operation_log`
- 删除30天前的`notification`
- 删除90天前的`search_history`

---

### 2. 性能优化

**时间：** 2.5小时

#### Redis缓存优化

- 用户基本信息缓存（key: `user:{id}`, TTL: 1小时）
- 热门帖子列表缓存（key: `hot_posts`, TTL: 10分钟）
- 每日一诗缓存（key: `daily_poem:{date}`, TTL: 24小时）
- 排行榜缓存（key: `leaderboard:{period}`, TTL: 1小时）
- 通知未读数缓存（key: `notification:unread:{userId}`）

#### 数据库查询优化

- 检查慢查询日志
- 优化N+1查询问题
- 使用JOIN减少查询次数
- 批量查询替代循环查询

#### 分页优化

- 使用游标分页替代offset分页（大数据量场景）
- 示例：`WHERE id > last_id ORDER BY id LIMIT 10`

#### 异步处理

- 通知发送改为异步（`@Async`）
- 成就检查改为异步
- 统计数据更新改为异步

---

### 3. 接口测试

**时间：** 3小时

#### 单元测试

- 测试Service层核心方法
- 使用JUnit + Mockito
- 覆盖率目标：70%+

#### 集成测试

- 使用Postman或JUnit
- 测试所有API接口
- 参考`poem_system_check.md`测试用例

#### 测试场景

- 用户认证流程（登录、注册、刷新token）
- 诗词库功能（列表、详情、收藏、搜索）
- 论坛功能（发帖、评论、点赞）
- 创作功能（发布作品、格律检查）
- 飞花令游戏（创建、提交、排行榜）
- 社交功能（关注、成就）

#### 性能测试

- 使用JMeter
- 模拟100并发用户
- 测试接口响应时间
- 目标：平均响应时间 < 200ms

---

### 4. 安全加固

**时间：** 1.5小时

#### SQL注入防护

- 使用MyBatis Plus预编译
- 禁止拼接SQL

#### XSS防护

- 前端输入过滤
- 后端输出转义
- 使用HttpOnly Cookie

#### 接口限流

- 使用Redis + Lua实现
- 同一用户1分钟最多100次请求
- 同一IP 1分钟最多200次请求

#### 敏感信息加密

- 手机号脱敏显示
- Token签名密钥存放在配置中心
- 数据库密码加密存储

---

### 5. 日志系统

**时间：** 1小时

#### 日志配置

- 使用Logback
- 区分环境（dev/test/prod）
- 日志级别：INFO/ERROR

#### 日志格式

- 时间戳
- 线程ID
- 类名
- 日志级别
- 日志内容
- 耗时长

#### 关键操作日志

- 用户登录/登出
- 内容发布/删除
- 管理员操作
- 异常错误

---

### 6. 部署准备

**时间：** 2小时

#### 环境配置

- `application-dev.yml`（开发环境）
- `application-test.yml`（测试环境）
- `application-prod.yml`（生产环境）

#### Docker容器化

- 编写Dockerfile
- 构建Docker镜像
- docker-compose.yml编排

#### 数据库准备

- 导出建表SQL
- 导出初始化数据（词牌、成就配置、等级配置）
- 准备数据库备份脚本

#### 部署文档

- 环境要求（JDK 1.8+, MySQL 5.7+, Redis 5.0+）
- 配置说明
- 启动步骤
- 常见问题

---

### 7. 代码整理

**时间：** 1小时

#### 代码规范

- 统一代码风格（使用Alibaba Java Coding Guidelines）
- 删除注释代码
- 删除未使用的import
- 统一异常处理

#### 文档完善

- API接口文档（使用Swagger/Knife4j）
- 数据库字典
- 核心业务流程说明

#### 版本管理

- 打Tag：v1.0.0
- 编写Release Notes

---

### 8. 定时任务整合与补充 🆕

**时间：** 2小时

#### `ScheduledTaskConfig.java` - 定时任务配置

```java
@Configuration
@EnableScheduling
public class ScheduledTaskConfig {

    @Bean
    public TaskScheduler taskScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(10);
        scheduler.setThreadNamePrefix("scheduled-");
        scheduler.initialize();
        return scheduler;
    }
}
```

#### 补充缺失的定时任务

**`updateUserActiveStatus()` - 更新用户活跃状态**

```java
@Scheduled(cron = "0 */10 * * * ?")  // 每10分钟
public void updateUserActiveStatus() {
    // 将10分钟内有操作的用户标记为活跃
    userService.updateActiveUsers();
}
```

**`calculateHotPosts()` - 计算热门帖子**

```java
@Scheduled(cron = "0 */5 * * * ?")  // 每5分钟
public void calculateHotPosts() {
    // 热度 = (点赞数*2 + 评论数*3 + 浏览数*0.1) / (发布时间距今小时数 + 2)^1.5
    postService.calculateHotScore();

    // 更新Redis缓存
    List<Post> hotPosts = postService.getTopHotPosts(50);
    redisTemplate.opsForValue().set("hot_posts", hotPosts, 10, TimeUnit.MINUTES);
}
```

**`preCalculateStats()` - 预计算统计数据**

```java
@Scheduled(cron = "0 0 * * * ?")  // 每小时
public void preCalculateStats() {
    // 预计算今日统计
    adminStatsService.calculateTodayStats();

    // 预计算用户等级分布
    adminStatsService.calculateLevelDistribution();
}
```

**`backupDatabase()` - 数据库备份**

```java
@Scheduled(cron = "0 0 2 * * ?")  // 每天凌晨2点
public void backupDatabase() {
    // 执行mysqldump命令
    String backupPath = "/data/backup/poetry_db_" + LocalDate.now() + ".sql";
    backupService.dumpDatabase(backupPath);

    // 上传到OSS
    ossService.uploadFile(backupPath, "backup/");

    // 删除30天前的备份
    backupService.cleanOldBackups(30);
}
```

#### 分布式锁保证任务唯一执行

```java
@Scheduled(cron = "0 0 0 * * ?")
public void dailyPoemScheduler() {
    String lockKey = "scheduled:daily_poem";

    if (redisLock.tryLock(lockKey, 60)) {
        try {
            // 执行任务
            poemService.generateDailyPoem();
        } finally {
            redisLock.unlock(lockKey);
        }
    }
}
```

#### 定时任务监控

```java
@Component
public class ScheduledTaskMonitor {

    @Autowired
    private NotificationService notificationService;

    public void onTaskSuccess(String taskName) {
        log.info("定时任务执行成功: {}", taskName);
        redisTemplate.opsForValue().set(
            "task:last_success:" + taskName,
            System.currentTimeMillis()
        );
    }

    public void onTaskFailed(String taskName, Exception e) {
        log.error("定时任务执行失败: {}", taskName, e);

        // 发送告警通知给管理员
        notificationService.sendAlertToAdmin(
            "定时任务失败: " + taskName,
            e.getMessage()
        );
    }

    // 检查定时任务是否正常运行
    @Scheduled(cron = "0 */30 * * * ?")  // 每30分钟检查一次
    public void checkTaskHealth() {
        List<String> tasks = Arrays.asList("daily_poem", "leaderboard_reset");

        for (String task : tasks) {
            Long lastSuccess = (Long) redisTemplate.opsForValue().get("task:last_success:" + task);
            if (lastSuccess == null || System.currentTimeMillis() - lastSuccess > 86400000) {
                // 超过24小时未成功执行
                notificationService.sendAlertToAdmin(
                    "定时任务异常: " + task,
                    "超过24小时未成功执行"
                );
            }
        }
    }
}
```

---

### 9. 缓存策略优化 🆕

**时间：** 2小时

#### `CacheService.java` - 统一缓存服务

```java
@Service
public class CacheService {

    @Autowired
    private RedisTemplate redisTemplate;

    // 通用缓存方法
    public <T> T getOrSet(String key, Supplier<T> loader, long timeout, TimeUnit unit) {
        T value = (T) redisTemplate.opsForValue().get(key);
        if (value != null) {
            return value;
        }

        value = loader.get();
        if (value != null) {
            redisTemplate.opsForValue().set(key, value, timeout, unit);
        }

        return value;
    }
}
```

#### 缓存预热

```java
@Component
public class CacheWarmup {

    @PostConstruct
    public void warmup() {
        log.info("开始缓存预热...");

        // 预热热门帖子
        postService.getHotPosts(50);

        // 预热每日一诗
        poemService.getDailyPoem();

        // 预热排行榜
        leaderboardService.getLeaderboard("daily", 50);

        // 预热系统配置
        systemConfigService.getAllConfigs();

        log.info("缓存预热完成");
    }
}
```

#### 缓存监控

```java
@Component
public class CacheMonitor {

    private final AtomicLong hits = new AtomicLong(0);
    private final AtomicLong misses = new AtomicLong(0);

    public void recordHit() {
        hits.incrementAndGet();
    }

    public void recordMiss() {
        misses.incrementAndGet();
    }

    public double getHitRate() {
        long totalHits = hits.get();
        long totalMisses = misses.get();
        long total = totalHits + totalMisses;

        return total == 0 ? 0 : (double) totalHits / total;
    }

    @Scheduled(cron = "0 */5 * * * ?")  // 每5分钟
    public void reportCacheStats() {
        double hitRate = getHitRate();
        log.info("缓存命中率: {}%", String.format("%.2f", hitRate * 100));

        if (hitRate < 0.8) {
            log.warn("缓存命中率过低: {}%", String.format("%.2f", hitRate * 100));
        }
    }
}
```

#### 缓存更新策略 🔄

```java
// 主动更新（Write Through）
public void updatePost(Post post) {
    postMapper.updateById(post);
    String cacheKey = "post:" + post.getId();
    redisTemplate.opsForValue().set(cacheKey, post, 1, TimeUnit.HOURS);
}

// 延迟双删
public void deletePost(Long postId) {
    String cacheKey = "post:" + postId;

    // 第一次删除缓存
    redisTemplate.delete(cacheKey);

    // 删除数据库
    postMapper.deleteById(postId);

    // 延迟500ms再删除一次（防止主从延迟导致脏数据）
    CompletableFuture.runAsync(() -> {
        try {
            Thread.sleep(500);
            redisTemplate.delete(cacheKey);
        } catch (InterruptedException e) {
            log.error("延迟双删失败", e);
        }
    });
}
```

---

### 10. 数据库性能优化 🆕

**时间：** 2小时

#### 慢查询分析

```sql
-- 开启慢查询日志
SET GLOBAL slow_query_log = 'ON';
SET GLOBAL long_query_time = 1;  -- 超过1秒的查询

-- 查看慢查询
SELECT * FROM mysql.slow_log ORDER BY query_time DESC LIMIT 10;
```

#### 索引优化检查清单

```sql
-- 检查未使用的索引
SELECT * FROM sys.schema_unused_indexes;

-- 检查重复索引
SELECT * FROM sys.schema_redundant_indexes;

-- 添加缺失的索引
CREATE INDEX idx_post_hot_score ON post(hot_score DESC, created_at DESC);
CREATE INDEX idx_user_active ON user(last_active_at DESC);
CREATE INDEX idx_comment_post_time ON comment(post_id, created_at DESC);
```

#### 查询优化 🔄

**优化前（N+1问题）：**

```java
List<Post> posts = postMapper.selectList(null);
for (Post post : posts) {
    User user = userMapper.selectById(post.getUserId());  // N次查询
    post.setAuthor(user);
}
```

**优化后（JOIN查询）：**

```java
List<PostVO> posts = postMapper.selectPostsWithAuthor();  // 1次查询
```

```sql
SELECT p.*, u.username, u.avatar
FROM post p
JOIN user u ON p.user_id = u.id
LIMIT ?, ?
```

#### 分页优化 🆕

**深分页优化（游标分页）：**

```java
// 传统分页（性能差）
SELECT * FROM post ORDER BY id LIMIT 10000, 20;

// 游标分页（性能好）
SELECT * FROM post WHERE id > ? ORDER BY id LIMIT 20;
```

---

### 11. 系统化测试 🆕

**时间：** 3.5小时 ⬆️

#### 单元测试

```java
@SpringBootTest
@RunWith(SpringRunner.class)
public class UserServiceTest {

    @Autowired
    private UserService userService;

    @MockBean
    private UserMapper userMapper;

    @Test
    public void testFollowUser() {
        // Arrange
        Long followerId = 1L;
        Long followingId = 2L;
        when(userMapper.selectById(followingId)).thenReturn(new User());

        // Act
        userService.followUser(followerId, followingId);

        // Assert
        verify(userMapper, times(1)).insert(any(UserFollow.class));
    }
}
```

#### 集成测试清单

参考`poem_system_check.md`，逐项测试：

| 模块 | 测试场景 | 预期结果 |
|------|---------|---------|
| 认证 | 手机号登录 | 返回token |
| 认证 | 微信登录 | 返回token |
| 诗词库 | 获取列表 | 返回20条数据 |
| 诗词库 | 搜索"春" | 返回包含"春"的诗词 |
| 论坛 | 发布帖子 | 创建成功 |
| 论坛 | 点赞帖子 | 点赞数+1 |
| 创作 | 发布作品 | 创建成功 |
| 创作 | AI格律检查 | 返回检查结果 |
| 飞花令 | 创建AI游戏 | 返回游戏ID |
| 飞花令 | 提交诗句 | 验证通过 |
| 关注 | 关注用户 | 粉丝数+1 |
| 成就 | 发布第1篇作品 | 解锁成就 |

#### 并发测试

```java
@Test
public void testConcurrentFollow() throws InterruptedException {
    int threadCount = 100;
    CountDownLatch latch = new CountDownLatch(threadCount);

    for (int i = 0; i < threadCount; i++) {
        new Thread(() -> {
            try {
                userService.followUser(1L, 2L);
            } finally {
                latch.countDown();
            }
        }).start();
    }

    latch.await();

    // 验证粉丝数只增加1（而不是100）
    UserStats stats = userStatsMapper.selectByUserId(2L);
    assertEquals(1, stats.getFollowersCount());
}
```

#### 性能测试

使用JMeter编写测试计划：

```xml
<testplan>
  <threads num="100" rampup="10" duration="60"/>
  <requests>
    <request name="获取热门帖子" url="/api/posts?sort=hot"/>
    <request name="获取诗词列表" url="/api/poems?page=1"/>
    <request name="搜索诗词" url="/api/poems/search?q=春"/>
  </requests>
  <assertions>
    <responseTime max="200"/>  <!-- 响应时间<200ms -->
    <successRate min="99"/>     <!-- 成功率>99% -->
  </assertions>
</testplan>
```

**性能指标要求：**

- 平均响应时间：<200ms
- 95分位响应时间：<500ms
- 99分位响应时间：<1000ms
- 并发100用户时，TPS>500
- 错误率：<1%

---

### 12. 安全加固 ⬆️

**时间：** 2.5小时

#### 接口限流 🆕

```java
@Aspect
@Component
public class RateLimitAspect {

    @Autowired
    private RedisTemplate redisTemplate;

    @Around("@annotation(rateLimit)")
    public Object around(ProceedingJoinPoint pjp, RateLimit rateLimit) {
        String key = getRateLimitKey(pjp, rateLimit);

        // Lua脚本实现滑动窗口限流
        String luaScript =
            "local key = KEYS[1] " +
            "local limit = tonumber(ARGV[1]) " +
            "local window = tonumber(ARGV[2]) " +
            "local current = redis.call('incr', key) " +
            "if current == 1 then " +
            "    redis.call('expire', key, window) " +
            "end " +
            "if current > limit then " +
            "    return 0 " +
            "end " +
            "return 1";

        Long result = (Long) redisTemplate.execute(
            RedisScript.of(luaScript, Long.class),
            Collections.singletonList(key),
            rateLimit.limit(),
            rateLimit.window()
        );

        if (result == 0) {
            throw new RateLimitException("请求过于频繁，请稍后再试");
        }

        return pjp.proceed();
    }
}

// 使用示例
@RateLimit(limit = 10, window = 60)  // 1分钟最多10次
@PostMapping("/posts")
public Result createPost(@RequestBody CreatePostDTO dto) {
    // ...
}
```

#### XSS防护 🆕

```java
@Component
public class XssFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) {
        XssHttpServletRequestWrapper wrapper = new XssHttpServletRequestWrapper((HttpServletRequest) request);
        chain.doFilter(wrapper, response);
    }
}

public class XssHttpServletRequestWrapper extends HttpServletRequestWrapper {

    @Override
    public String getParameter(String name) {
        String value = super.getParameter(name);
        return cleanXSS(value);
    }

    private String cleanXSS(String value) {
        if (value == null) {
            return null;
        }

        value = value.replaceAll("<", "&lt;").replaceAll(">", "&gt;");
        value = value.replaceAll("\\(", "&#40;").replaceAll("\\)", "&#41;");
        value = value.replaceAll("'", "&#39;");
        value = value.replaceAll("eval\\((.*)\\)", "");
        value = value.replaceAll("[\\\"\\\'][\\s]*javascript:(.*)[\\\"\\\']", "\"\"");
        value = value.replaceAll("script", "");

        return value;
    }
}
```

#### CSRF防护 🆕

```java
@Configuration
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http.csrf()
            .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
            .and()
            .authorizeRequests()
            .antMatchers("/api/auth/**").permitAll()
            .anyRequest().authenticated();
    }
}
```

#### 文件上传安全 🆕

```java
public void validateUploadFile(MultipartFile file) {
    // 1. 检查文件大小
    if (file.getSize() > 5 * 1024 * 1024) {
        throw new BusinessException("文件大小不能超过5MB");
    }

    // 2. 检查文件类型（白名单）
    String contentType = file.getContentType();
    List<String> allowedTypes = Arrays.asList("image/jpeg", "image/png", "image/gif");
    if (!allowedTypes.contains(contentType)) {
        throw new BusinessException("不支持的文件类型");
    }

    // 3. 检查文件扩展名
    String filename = file.getOriginalFilename();
    String ext = filename.substring(filename.lastIndexOf(".")).toLowerCase();
    if (!Arrays.asList(".jpg", ".jpeg", ".png", ".gif").contains(ext)) {
        throw new BusinessException("不支持的文件扩展名");
    }

    // 4. 检查文件内容（防止文件伪造）
    try {
        BufferedImage image = ImageIO.read(file.getInputStream());
        if (image == null) {
            throw new BusinessException("文件内容异常");
        }
    } catch (IOException e) {
        throw new BusinessException("文件读取失败");
    }
}
```

#### 密码强度验证 🆕

```java
public boolean isStrongPassword(String password) {
    // 至少8位，包含大小写字母、数字、特殊字符
    String regex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";
    return password.matches(regex);
}
```

#### 防重放攻击 🆕

```java
@Aspect
@Component
public class ReplayAttackAspect {

    @Around("@annotation(preventReplay)")
    public Object around(ProceedingJoinPoint pjp, PreventReplay preventReplay) {
        String timestamp = request.getHeader("X-Timestamp");
        String nonce = request.getHeader("X-Nonce");
        String sign = request.getHeader("X-Sign");

        // 1. 检查时间戳（5分钟内有效）
        long requestTime = Long.parseLong(timestamp);
        if (Math.abs(System.currentTimeMillis() - requestTime) > 300000) {
            throw new SecurityException("请求已过期");
        }

        // 2. 检查nonce是否已使用
        String nonceKey = "nonce:" + nonce;
        if (redisTemplate.hasKey(nonceKey)) {
            throw new SecurityException("重复请求");
        }

        // 3. 验证签名
        String expectedSign = calculateSign(timestamp, nonce, requestBody);
        if (!expectedSign.equals(sign)) {
            throw new SecurityException("签名验证失败");
        }

        // 4. 记录nonce（5分钟过期）
        redisTemplate.opsForValue().set(nonceKey, "1", 5, TimeUnit.MINUTES);

        return pjp.proceed();
    }
}
```

---

### 13. 监控与告警 🆕

**时间：** 2小时

#### Spring Boot Actuator集成

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
```

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
    endpoint:
      health:
        show-details: always
```

#### 自定义健康检查

```java
@Component
public class DatabaseHealthIndicator implements HealthIndicator {

    @Autowired
    private DataSource dataSource;

    @Override
    public Health health() {
        try (Connection conn = dataSource.getConnection()) {
            if (conn.isValid(1)) {
                return Health.up().withDetail("database", "MySQL").build();
            }
        } catch (Exception e) {
            return Health.down().withException(e).build();
        }
        return Health.down().build();
    }
}
```

#### Prometheus指标暴露

```java
@Component
public class CustomMetrics {

    private final Counter postCreateCounter;
    private final Gauge activeUsersGauge;
    private final Timer apiResponseTimer;

    public CustomMetrics(MeterRegistry registry) {
        this.postCreateCounter = registry.counter("posts.created.total");
        this.activeUsersGauge = registry.gauge("users.active", Collections.emptyList(), this, c -> getActiveUserCount());
        this.apiResponseTimer = registry.timer("api.response.time");
    }

    public void recordPostCreated() {
        postCreateCounter.increment();
    }
}
```

#### 告警规则配置

```yaml
# Prometheus告警规则
groups:
  - name: application_alerts
    rules:
      - alert: HighErrorRate
        expr: rate(http_requests_total{status=~"5.."}[5m]) > 0.05
        for: 5m
        annotations:
          summary: "服务器错误率过高"

      - alert: SlowResponse
        expr: histogram_quantile(0.95, api_response_time_seconds) > 1
        for: 5m
        annotations:
          summary: "API响应时间过慢"

      - alert: HighMemoryUsage
        expr: jvm_memory_used_bytes / jvm_memory_max_bytes > 0.9
        for: 5m
        annotations:
          summary: "内存使用率过高"
```

---

### 14. Docker部署 ⬆️

**时间：** 2.5小时

#### Dockerfile编写 🆕

```dockerfile
# 多阶段构建
FROM maven:3.8-jdk-8 AS builder
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

FROM openjdk:8-jre-alpine
WORKDIR /app

# 安装必要工具
RUN apk add --no-cache tzdata curl

# 设置时区
ENV TZ=Asia/Shanghai

# 复制jar包
COPY --from=builder /app/target/poetry-forum.jar app.jar

# 健康检查
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

# 启动参数
ENTRYPOINT ["java", "-Xms512m", "-Xmx1024m", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]

EXPOSE 8080
```

#### docker-compose.yml编排 🆕

```yaml
version: '3.8'

services:
  mysql:
    image: mysql:5.7
    container_name: poetry-mysql
    environment:
      MYSQL_ROOT_PASSWORD: ${MYSQL_ROOT_PASSWORD}
      MYSQL_DATABASE: poetry_db
      TZ: Asia/Shanghai
    volumes:
      - mysql-data:/var/lib/mysql
      - ./init.sql:/docker-entrypoint-initdb.d/init.sql
    ports:
      - "3306:3306"
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      interval: 10s
      timeout: 5s
      retries: 5

  redis:
    image: redis:6-alpine
    container_name: poetry-redis
    volumes:
      - redis-data:/data
    ports:
      - "6379:6379"
    command: redis-server --appendonly yes

  app:
    build: .
    container_name: poetry-app
    environment:
      SPRING_PROFILES_ACTIVE: prod
      DB_HOST: mysql
      DB_PORT: 3306
      REDIS_HOST: redis
      REDIS_PORT: 6379
    ports:
      - "8080:8080"
    depends_on:
      mysql:
        condition: service_healthy
      redis:
        condition: service_started
    volumes:
      - app-logs:/app/logs
    restart: unless-stopped

  nginx:
    image: nginx:alpine
    container_name: poetry-nginx
    ports:
      - "80:80"
      - "443:443"
    volumes:
      - ./nginx.conf:/etc/nginx/nginx.conf
      - nginx-logs:/var/log/nginx
    depends_on:
      - app
    restart: unless-stopped

volumes:
  mysql-data:
  redis-data:
  app-logs:
  nginx-logs:
```

#### Nginx配置 🆕

```nginx
upstream backend {
    server app:8080;
}

server {
    listen 80;
    server_name your-domain.com;

    # 限流配置
    limit_req_zone $binary_remote_addr zone=api_limit:10m rate=10r/s;

    location /api/ {
        limit_req zone=api_limit burst=20 nodelay;

        proxy_pass http://backend;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;

        # 超时设置
        proxy_connect_timeout 60s;
        proxy_send_timeout 60s;
        proxy_read_timeout 60s;
    }

    location /ws/ {
        proxy_pass http://backend;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
    }

    location / {
        root /usr/share/nginx/html;
        try_files $uri $uri/ /index.html;
    }
}
```

#### 数据库初始化脚本 🆕

```sql
-- init.sql
USE poetry_db;

-- 导入表结构
SOURCE /docker-entrypoint-initdb.d/schema.sql;

-- 导入初始数据
SOURCE /docker-entrypoint-initdb.d/data.sql;

-- 创建索引
SOURCE /docker-entrypoint-initdb.d/indexes.sql;
```

---

### 15. 部署文档与运维 🆕

**时间：** 1.5小时

#### 部署文档编写

**README.md：**

```markdown
# 雅韵诗社 - 部署文档

## 环境要求
- Docker 20+
- Docker Compose 1.29+
- 4GB+ RAM
- 20GB+ Disk

## 快速开始

1. 克隆代码
```bash
git clone https://github.com/your-repo/poetry-forum.git
cd poetry-forum
```

2. 配置环境变量
```bash
cp .env.example .env
# 编辑.env文件，设置数据库密码、OSS密钥等
```

3. 启动服务
```bash
docker-compose up -d
```

4. 检查状态
```bash
docker-compose ps
curl http://localhost:8080/actuator/health
```

## 配置说明

### 数据库配置
- 主机：mysql（容器内）
- 端口：3306
- 数据库：poetry_db

### Redis配置
- 主机：redis（容器内）
- 端口：6379

### 日志目录
- 应用日志：./logs/app/
- Nginx日志：./logs/nginx/

## 常见问题

### 1. 数据库连接失败
检查MySQL容器是否启动：`docker-compose logs mysql`

### 2. 内存不足
调整docker-compose.yml中的内存限制

### 3. 端口冲突
修改docker-compose.yml中的端口映射
```

#### 运维脚本

**deploy.sh - 部署脚本：**

```bash
#!/bin/bash
set -e

echo "开始部署..."

# 1. 备份数据库
echo "备份数据库..."
docker-compose exec -T mysql mysqldump -uroot -p$MYSQL_ROOT_PASSWORD poetry_db > backup_$(date +%Y%m%d_%H%M%S).sql

# 2. 拉取最新代码
echo "拉取最新代码..."
git pull origin main

# 3. 重新构建镜像
echo "构建镜像..."
docker-compose build --no-cache app

# 4. 滚动更新（零停机）
echo "滚动更新..."
docker-compose up -d --no-deps --build app

# 5. 等待健康检查
echo "等待服务就绪..."
for i in {1..30}; do
    if curl -f http://localhost:8080/actuator/health > /dev/null 2>&1; then
        echo "服务已就绪"
        break
    fi
    echo "等待中... ($i/30)"
    sleep 2
done

# 6. 清理旧镜像
echo "清理旧镜像..."
docker image prune -f

echo "部署完成！"
```

**rollback.sh - 回滚脚本：**

```bash
#!/bin/bash
set -e

if [ -z "$1" ]; then
    echo "请指定要回滚到的版本tag，例如：./rollback.sh v1.0.0"
    exit 1
fi

VERSION=$1

echo "回滚到版本: $VERSION"

# 1. 切换到指定版本
git checkout $VERSION

# 2. 重新部署
./deploy.sh

echo "回滚完成！"
```

---

### 16. API文档与代码整理 🆕

**时间：** 1小时

#### Knife4j (Swagger增强版) 集成

```xml
<dependency>
    <groupId>com.github.xiaoymin</groupId>
    <artifactId>knife4j-spring-boot-starter</artifactId>
    <version>3.0.3</version>
</dependency>
```

```java
@Configuration
@EnableKnife4j
public class Knife4jConfig {

    @Bean
    public Docket api() {
        return new Docket(DocumentationType.OAS_30)
            .apiInfo(apiInfo())
            .select()
            .apis(RequestHandlerSelectors.basePackage("com.poetry.forum.controller"))
            .paths(PathSelectors.any())
            .build();
    }

    private ApiInfo apiInfo() {
        return new ApiInfoBuilder()
            .title("雅韵诗社API文档")
            .description("中华诗词交流平台后端接口")
            .version("1.0.0")
            .build();
    }
}
```

#### 接口文档注解完善 🔄

```java
@Api(tags = "用户管理")
@RestController
@RequestMapping("/api/users")
public class UserController {

    @ApiOperation(value = "获取用户信息", notes = "根据用户ID获取详细信息")
    @ApiImplicitParam(name = "id", value = "用户ID", required = true)
    @GetMapping("/{id}")
    public Result<UserVO> getUser(@PathVariable Long id) {
        // ...
    }
}
```

#### 代码规范检查 🆕

```xml
<!-- Alibaba Java Coding Guidelines -->
<plugin>
    <groupId>com.alibaba.p3c</groupId>
    <artifactId>p3c-pmd</artifactId>
    <version>2.1.1</version>
</plugin>
```

#### 代码整理清单 🆕

- [ ] 删除所有注释代码
- [ ] 删除未使用的import
- [ ] 统一代码格式（IDEA格式化）
- [ ] 补充缺失的注释
- [ ] 统一异常处理
- [ ] 统一日志输出格式

---

## ✅ 优化后的验收标准

### 定时任务

- ✅ 每日一诗定时生成
- ✅ 排行榜按时重置（日/周/月）
- ✅ 热门帖子每5分钟更新
- ✅ 过期数据每天清理
- ✅ 数据库每天自动备份
- ✅ 定时任务失败有告警通知

### 缓存优化

- ✅ 缓存命中率>80%
- ✅ 热点数据有缓存
- ✅ 缓存更新策略正确（延迟双删）
- ✅ 服务启动时缓存预热

### 性能优化

- ✅ 无N+1查询问题
- ✅ 深分页使用游标分页
- ✅ 慢查询<1秒
- ✅ 平均响应时间<200ms
- ✅ 95分位响应时间<500ms
- ✅ 并发100用户，TPS>500

### 测试

- ✅ 单元测试覆盖率>70%
- ✅ 所有接口测试通过
- ✅ 并发测试无数据不一致
- ✅ 压力测试达标

### 安全

- ✅ 接口有限流保护（100次/分钟）
- ✅ XSS防护生效
- ✅ CSRF防护生效
- ✅ 文件上传有安全校验
- ✅ 密码强度验证
- ✅ 防重放攻击

### 监控

- ✅ 健康检查端点可用
- ✅ Prometheus指标暴露
- ✅ 自定义业务指标监控
- ✅ 告警规则配置正确

### 部署

- ✅ Docker镜像构建成功
- ✅ docker-compose启动成功
- ✅ 数据库自动初始化
- ✅ Nginx反向代理配置正确
- ✅ 健康检查通过
- ✅ 日志正常输出

### 文档

- ✅ API文档完整（Swagger/Knife4j）
- ✅ 部署文档清晰
- ✅ 运维脚本可用
- ✅ 代码注释完善

---

## 📝 最终交付清单

### 代码

- [ ] 源代码（Git仓库）
- [ ] 分支：main（生产）、develop（开发）
- [ ] Tag：v1.0.0

### 文档

- [ ] README.md（项目介绍）
- [ ] DEPLOY.md（部署文档）
- [ ] API.md（接口文档或Swagger链接）
- [ ] DATABASE.md（数据库设计文档）

### 脚本

- [ ] deploy.sh（部署脚本）
- [ ] rollback.sh（回滚脚本）
- [ ] backup.sh（备份脚本）

### Docker

- [ ] Dockerfile
- [ ] docker-compose.yml
- [ ] nginx.conf

### 数据库

- [ ] schema.sql（表结构）
- [ ] data.sql（初始数据）
- [ ] indexes.sql（索引）

### 测试

- [ ] 单元测试代码
- [ ] 集成测试用例
- [ ] JMeter测试计划

---

## ✅ 验收标准

1. 所有定时任务正常执行
2. 缓存命中率 > 80%
3. 所有接口测试通过
4. 性能测试达标（响应时间 < 200ms）
5. 无SQL注入、XSS漏洞
6. 日志正常输出
7. 可以通过Docker部署
8. API文档完整

---

## 📝 注意事项

- 定时任务要考虑分布式环境（使用分布式锁）
- 缓存要有过期时间，避免内存溢出
- 异步任务要注意异常处理
- 测试要覆盖正常场景和异常场景
- 部署前要做好数据备份
- 生产环境要关闭Swagger文档

---

## 🔗 参考文档

- [poem_design.md](./poem_design.md) - 完整设计文档
- [poem_system_check.md](./poem_system_check.md) - 完整测试用例
- [poem_database.md](./poem_database.md) - 数据库设计