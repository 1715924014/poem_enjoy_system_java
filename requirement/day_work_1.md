# 第1天：项目初始化与数据库搭建

## 📋 今日目标

完成项目基础环境搭建，创建数据库和所有表结构，配置项目依赖。

## 🎯 核心任务

### 🌅 第1天上午（4小时）

#### 1. 项目初始化（2小时）
**时间：** 9:00 - 11:00

##### 创建 Spring Boot 项目

使用 Spring Initializr 或 IDE 创建：
- 选择 Java 8，Maven
- Spring Boot 版本：2.7.x

##### 配置 pom.xml 依赖

```xml
<!-- 核心依赖 -->
- Spring Boot Starter Web
- Spring Boot Starter WebSocket
- MyBatis Plus 3.5.3.1
- MySQL Connector 8.0+
- Spring Boot Starter Data Redis
- JWT (jjwt 0.9.1)
- Aliyun OSS SDK 3.15.1
- Aliyun SMS SDK
- Lombok
- Hutool（推荐，简化开发）
```

##### 创建标准包结构

```
poetry-forum/
├── src/main/java/com/poetry/forum/
│   ├── PoetryForumApplication.java
│   ├── config/                    # 配置类
│   │   ├── WebSocketConfig.java
│   │   ├── SecurityConfig.java
│   │   ├── OssConfig.java
│   │   └── RedisConfig.java
│   ├── controller/               # 控制器
│   │   ├── AuthController.java
│   │   ├── PoemController.java
│   │   ├── PostController.java
│   │   ├── CommentController.java
│   │   ├── WorkController.java
│   │   ├── FlyingFlowerController.java
│   │   ├── UserController.java
│   │   └── UploadController.java
│   ├── service/                  # 服务层
│   │   ├── AuthService.java
│   │   ├── PoemService.java
│   │   ├── PostService.java
│   │   ├── FlyingFlowerService.java
│   │   ├── LevelService.java
│   │   ├── AchievementService.java
│   │   └── OssService.java
│   ├── mapper/                   # MyBatis Mapper
│   │   ├── UserMapper.java
│   │   ├── PoemMapper.java
│   │   └── ...
│   ├── entity/                   # 实体类
│   │   ├── User.java
│   │   ├── Poem.java
│   │   └── ...
│   ├── dto/                      # 数据传输对象
│   │   ├── request/
│   │   └── response/
│   ├── common/                   # 公共类
│   │   ├── Result.java          # 统一返回结果
│   │   ├── PageResult.java      # 分页结果
│   │   └── Constants.java       # 常量
│   ├── security/                 # 安全相关
│   │   ├── JwtUtil.java
│   │   └── JwtAuthenticationFilter.java
│   ├── exception/                # 异常处理
│   │   ├── GlobalExceptionHandler.java
│   │   └── BusinessException.java
│   └── websocket/                # WebSocket
│       └── FlyingFlowerWebSocketController.java
├── src/main/resources/
│   ├── application.yml
│   ├── application-dev.yml
│   ├── application-prod.yml
│   └── mapper/                   # MyBatis XML
└── pom.xml
```

##### 配置基础 application.yml

```yaml
server:
  port: 8080

spring:
  application:
    name: poetry-forum
  profiles:
    active: dev
```

#### 2. 数据库创建（第一部分：2小时）
**时间：** 11:00 - 13:00

##### 创建数据库

```sql
CREATE DATABASE poetry_society
  DEFAULT CHARSET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE poetry_society;
```

##### 创建用户相关表（优先级最高）

- `user` - 用户表 ✅
- `user_stats` - 用户统计表 ✅
- `user_level_config` - 等级配置表 ✅

##### 创建核心业务表

- `poem` - 诗词表 ✅
- `post` - 帖子表 ✅
- `comment` - 评论表 ✅
- `work` - 作品表 ✅
- `cipai` - 词牌表 ✅

##### 验证表创建

```sql
SHOW TABLES;
DESC user;
```

---

### 🌆 第1天下午（4小时）

#### 3. 数据库创建（第二部分：2小时）
**时间：** 14:00 - 16:00

##### 创建互动关系表

- `user_follow` - 关注关系表 ✅
- `collection` - 收藏表 ✅
- `like_record` - 点赞记录表 ✅

##### 创建飞花令表

- `flying_flower_game` - 游戏表 ✅
- `flying_flower_player` - 玩家表 ✅
- `flying_flower_round` - 回合表 ✅
- `flying_flower_leaderboard` - 排行榜表 ✅

##### 创建成就系统表

- `achievement_config` - 成就配置表 ✅
- `user_achievement` - 用户成就表 ✅

##### 创建系统表

- `daily_poem` - 每日一诗表 ✅
- `sms_code` - 短信验证码表 ✅
- `operation_log` - 操作日志表 ✅

##### 验证所有表

```sql
SELECT COUNT(*) FROM information_schema.tables
WHERE table_schema = 'poetry_society';
-- 应该返回 19
```

#### 4. 索引与外键创建（1小时）
**时间：** 16:00 - 17:00

##### 创建所有普通索引

- 用户表：phone, openid
- 诗词表：author, dynasty, category
- 帖子表：user_id, type, status
- 评论表：post_id, user_id
- 等等...

##### 创建组合索引

- 收藏表：(user_id, target_type, target_id)
- 点赞表：(user_id, target_type, target_id)
- 等等...

##### 创建全文索引

```sql
ALTER TABLE poem ADD FULLTEXT INDEX ft_content (title, content, author);
```

##### 创建外键约束（可选，建议开发环境不创建）

```sql
-- 示例
ALTER TABLE user_stats
ADD CONSTRAINT fk_user_stats_user
FOREIGN KEY (user_id) REFERENCES user(id);
```

#### 5. 触发器创建（1小时）
**时间：** 17:00 - 18:00

##### 创建作品相关触发器

```sql
-- 作品插入后更新统计
CREATE TRIGGER after_work_insert ...
-- 作品更新后更新统计
CREATE TRIGGER after_work_update ...
-- 作品删除后更新统计
CREATE TRIGGER after_work_delete ...
```

##### 创建帖子相关触发器

```sql
CREATE TRIGGER after_post_insert ...
```

##### 创建评论相关触发器

```sql
CREATE TRIGGER after_comment_insert ...
CREATE TRIGGER after_comment_insert_update_post ...
```

##### 创建关注相关触发器

```sql
CREATE TRIGGER after_follow_insert ...
CREATE TRIGGER after_follow_delete ...
```

##### 创建点赞和收藏触发器

```sql
CREATE TRIGGER after_like_insert ...
CREATE TRIGGER after_like_delete ...
CREATE TRIGGER after_collection_insert ...
CREATE TRIGGER after_collection_delete ...
```

##### 验证触发器

```sql
SHOW TRIGGERS;
-- 应该显示 10 个触发器

-- 测试触发器
INSERT INTO user_stats (user_id) VALUES (1);
INSERT INTO work (user_id, title, content, status)
VALUES (1, '测试', '内容', 'published');
SELECT * FROM user_stats WHERE user_id = 1;
-- works_count 应该自动更新为 1
```

---

### 🌙 第1天晚上或第2天上午（5.5小时）

#### 6. 实体类与基础代码生成（1.5小时）
**时间：** 19:00 - 20:30 或 第2天 9:00 - 10:30

##### 配置 MyBatis Plus 代码生成器

```java
// 创建 CodeGenerator.java
public class CodeGenerator {
    public static void main(String[] args) {
        FastAutoGenerator.create(url, username, password)
            .globalConfig(builder -> {
                builder.author("YourName")
                       .outputDir(System.getProperty("user.dir") + "/src/main/java");
            })
            .packageConfig(builder -> {
                builder.parent("com.poetry.forum")
                       .entity("entity")
                       .mapper("mapper")
                       .service("service")
                       .serviceImpl("service.impl")
                       .controller("controller");
            })
            .strategyConfig(builder -> {
                builder.addInclude("user", "poem", "post", "work", "comment") // 指定表名
                       .entityBuilder()
                       .enableLombok()
                       .enableTableFieldAnnotation();
            })
            .execute();
    }
}
```

##### 运行代码生成器

- 生成所有 19 张表的 Entity
- 生成所有 Mapper 接口
- 生成基础 Service 接口和实现类

##### 检查生成的代码

- 添加 `@TableName` 注解
- 添加 `@TableId(type = IdType.AUTO)` 注解
- 添加 `@TableField` 注解（如有需要）
- 添加 `@TableLogic` 注解（逻辑删除字段）

#### 7. 初始化配置数据（1小时）
**时间：** 20:30 - 21:30 或 第2天 10:30 - 11:30

##### 插入用户等级配置

```sql
INSERT INTO user_level_config (level, name, exp_required, description) VALUES
(1, '初窥门径', 0, '刚刚踏入诗词世界'),
(2, '略有小成', 100, '对诗词有了初步了解'),
(3, '文采斐然', 300, '能够欣赏诗词之美'),
(4, '才高八斗', 600, '诗词造诣颇深'),
(5, '学富五车', 1000, '博览群书，学识渊博'),
(6, '出类拔萃', 1500, '在诗词领域出类拔萃'),
(7, '登堂入室', 2200, '已入诗词殿堂'),
(8, '炉火纯青', 3000, '诗词功力炉火纯青'),
(9, '一代宗师', 4000, '诗词大家，一代宗师'),
(10, '诗仙诗圣', 5500, '诗词巅峰，名垂青史');
```

##### 插入词牌数据（20个常用词牌）

```sql
INSERT INTO cipai (name, word_count, description, pattern) VALUES
('忆江南', 27, '单调，二十七字，五句三平韵', '...'),
('如梦令', 33, '单调，三十三字，七句四仄韵', '...'),
('长相思', 36, '双调，三十六字，前后段各四句，三平韵', '...'),
('浣溪沙', 42, '双调，四十二字，前后段各三句，三平韵', '...'),
('菩萨蛮', 44, '双调，四十四字，前后段各四句，两仄韵', '...'),
('卜算子', 44, '双调，四十四字，前后段各四句，两仄韵', '...');
-- ... 继续插入其他词牌
```

##### 插入基础成就配置

```sql
INSERT INTO achievement_config (code, title, description, icon, type, level, condition_type, condition_value, exp_reward) VALUES
('first_work', '初试笔锋', '发布第一篇作品', 'achievement_1.png', 'creation', 1, 'work_count', 1, 10),
('work_master_10', '笔耕不辍', '发布10篇作品', 'achievement_2.png', 'creation', 2, 'work_count', 10, 50),
('first_post', '初入论坛', '发布第一个帖子', 'achievement_3.png', 'social', 1, 'post_count', 1, 5),
('first_follow', '结交好友', '关注第一位诗友', 'achievement_4.png', 'social', 1, 'follow_count', 1, 5),
('collector_10', '收藏达人', '收藏10首诗词', 'achievement_5.png', 'learning', 1, 'collect_count', 10, 20);
-- ... 继续插入其他成就
```

##### 插入系统配置数据

```sql
INSERT INTO system_config (config_key, config_value, description) VALUES
('daily_poem_update_time', '00:00:00', '每日一诗更新时间'),
('max_upload_size', '5242880', '最大上传文件大小(5MB)'),
('post_title_max_length', '200', '帖子标题最大长度'),
('comment_max_length', '1000', '评论最大长度');
```

#### 8. 项目配置文件（1.5小时）
**时间：** 21:30 - 23:00 或 第2天 11:30 - 13:00

##### 完善 application.yml

```yaml
server:
  port: 8080

spring:
  application:
    name: poetry-forum

  # 数据源配置
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/poetry_society?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: your_password

  # Redis配置
  redis:
    host: localhost
    port: 6379
    password:
    database: 0
    timeout: 5000ms
    lettuce:
      pool:
        max-active: 8
        max-wait: -1ms
        max-idle: 8
        min-idle: 0

  # 文件上传配置
  servlet:
    multipart:
      max-file-size: 5MB
      max-request-size: 10MB

# MyBatis Plus配置
mybatis-plus:
  mapper-locations: classpath:mapper/*.xml
  type-aliases-package: com.poetry.forum.entity
  configuration:
    map-underscore-to-camel-case: true
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
  global-config:
    db-config:
      logic-delete-field: deleted
      logic-delete-value: 1
      logic-not-delete-value: 0

# JWT配置
jwt:
  secret: your-secret-key-must-be-at-least-256-bits-long-for-HS256
  expiration: 86400000  # 24小时

# 阿里云OSS配置（暂时使用占位符）
aliyun:
  oss:
    endpoint: oss-cn-hangzhou.aliyuncs.com
    access-key-id: your-access-key-id
    access-key-secret: your-access-key-secret
    bucket-name: poetry-forum
  sms:
    access-key-id: your-access-key-id
    access-key-secret: your-access-key-secret
    sign-name: 雅韵诗社
    template-code: SMS_123456789

# 微信小程序配置（暂时使用占位符）
wechat:
  app-id: your-app-id
  app-secret: your-app-secret
```

##### 创建 application-dev.yml（开发环境）

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/poetry_society?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: root

logging:
  level:
    com.poetry.forum: debug
```

##### 创建 application-prod.yml（生产环境）

```yaml
spring:
  datasource:
    url: jdbc:mysql://your-production-host:3306/poetry_society
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}

logging:
  level:
    com.poetry.forum: info
```

#### 9. 配置类开发（1.5小时）
**时间：** 23:00 - 00:30 或 第2天 14:00 - 15:30

##### MybatisPlusConfig.java

```java
@Configuration
@MapperScan("com.poetry.forum.mapper")
public class MybatisPlusConfig {

    // 分页插件
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }

    // 自动填充
    @Bean
    public MetaObjectHandler metaObjectHandler() {
        return new MyMetaObjectHandler();
    }
}

// 自动填充处理器
public class MyMetaObjectHandler implements MetaObjectHandler {
    @Override
    public void insertFill(MetaObject metaObject) {
        this.strictInsertFill(metaObject, "createdAt", LocalDateTime.class, LocalDateTime.now());
        this.strictInsertFill(metaObject, "updatedAt", LocalDateTime.class, LocalDateTime.now());
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        this.strictUpdateFill(metaObject, "updatedAt", LocalDateTime.class, LocalDateTime.now());
    }
}
```

##### RedisConfig.java

```java
@Configuration
public class RedisConfig {

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);

        // 使用Jackson序列化
        Jackson2JsonRedisSerializer<Object> serializer = new Jackson2JsonRedisSerializer<>(Object.class);
        ObjectMapper mapper = new ObjectMapper();
        mapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
        mapper.activateDefaultTyping(LaissezFaireSubTypeValidator.instance, ObjectMapper.DefaultTyping.NON_FINAL);
        serializer.setObjectMapper(mapper);

        // String序列化
        StringRedisSerializer stringSerializer = new StringRedisSerializer();

        template.setKeySerializer(stringSerializer);
        template.setHashKeySerializer(stringSerializer);
        template.setValueSerializer(serializer);
        template.setHashValueSerializer(serializer);

        template.afterPropertiesSet();
        return template;
    }
}
```

##### WebMvcConfig.java（CORS配置）

```java
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
```

##### WebSocketConfig.java（基础配置）

```java
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic", "/queue");
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*")
                .withSockJS();
    }
}
```

#### 10. 基础工具类开发（1小时）
**时间：** 00:30 - 01:30 或 第2天 15:30 - 16:30

##### Result.java - 统一返回结果

```java
@Data
public class Result<T> {
    private Integer code;
    private String message;
    private T data;
    private Long timestamp;

    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("success");
        result.setData(data);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }

    public static <T> Result<T> error(String message) {
        Result<T> result = new Result<>();
        result.setCode(500);
        result.setMessage(message);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }

    public static <T> Result<T> error(Integer code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }
}
```

##### PageResult.java - 分页结果

```java
@Data
public class PageResult<T> {
    private List<T> records;
    private Long total;
    private Long current;
    private Long size;

    public static <T> PageResult<T> of(IPage<T> page) {
        PageResult<T> result = new PageResult<>();
        result.setRecords(page.getRecords());
        result.setTotal(page.getTotal());
        result.setCurrent(page.getCurrent());
        result.setSize(page.getSize());
        return result;
    }
}
```

##### JwtUtil.java - JWT工具类

```java
@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private Long expiration;

    public String generateToken(Long userId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        return Jwts.builder()
                .setClaims(claims)
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(SignatureAlgorithm.HS256, secret)
                .compact();
    }

    public Long getUserIdFromToken(String token) {
        Claims claims = Jwts.parser()
                .setSigningKey(secret)
                .parseClaimsJws(token)
                .getBody();
        return Long.valueOf(claims.get("userId").toString());
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser().setSigningKey(secret).parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
```

##### RedisUtil.java - Redis工具类

```java
@Component
public class RedisUtil {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    public void set(String key, Object value) {
        redisTemplate.opsForValue().set(key, value);
    }

    public void set(String key, Object value, long timeout) {
        redisTemplate.opsForValue().set(key, value, timeout, TimeUnit.SECONDS);
    }

    public Object get(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    public void delete(String key) {
        redisTemplate.delete(key);
    }

    public boolean hasKey(String key) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }
}
```

##### BusinessException.java - 业务异常

```java
public class BusinessException extends RuntimeException {
    private Integer code;

    public BusinessException(String message) {
        super(message);
        this.code = 500;
    }

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    public Integer getCode() {
        return code;
    }
}
```

##### GlobalExceptionHandler.java - 全局异常处理

```java
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public Result<?> handleBusinessException(BusinessException e) {
        log.error("业务异常：", e);
        return Result.error(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public Result<?> handleException(Exception e) {
        log.error("系统异常：", e);
        return Result.error("系统异常，请稍后重试");
    }
}
```

---

## ✅ 验收标准（详细版）

### 数据库验收

```sql
-- 1. 检查表数量
SELECT COUNT(*) FROM information_schema.tables
WHERE table_schema = 'poetry_society';
-- 期望：19

-- 2. 检查触发器数量
SELECT COUNT(*) FROM information_schema.triggers
WHERE trigger_schema = 'poetry_society';
-- 期望：10

-- 3. 检查索引
SHOW INDEX FROM poem;
SHOW INDEX FROM post;

-- 4. 测试触发器（作品统计）
INSERT INTO user (phone, password) VALUES ('13800138000', 'test123');
SET @user_id = LAST_INSERT_ID();
INSERT INTO user_stats (user_id) VALUES (@user_id);
INSERT INTO work (user_id, title, content, status)
VALUES (@user_id, '测试作品', '测试内容', 'published');
SELECT works_count FROM user_stats WHERE user_id = @user_id;
-- 期望：works_count = 1

-- 5. 检查初始数据
SELECT COUNT(*) FROM user_level_config; -- 期望：10
SELECT COUNT(*) FROM cipai; -- 期望：20左右
SELECT COUNT(*) FROM achievement_config; -- 期望：5+
```

### 项目启动验收

```bash
# 1. 项目能正常启动
mvn spring-boot:run

# 2. 检查控制台输出
# 应该看到：
# - MyBatis Plus 加载成功
# - Redis 连接成功
# - 所有Mapper接口注册成功
# - 端口8080监听成功

# 3. 测试数据库连接
curl http://localhost:8080/actuator/health
# 或访问任意一个简单的测试接口
```

### 代码生成验收

```bash
# 检查生成的文件
src/main/java/com/poetry/forum/entity/  # 应有19个实体类
src/main/java/com/poetry/forum/mapper/  # 应有19个Mapper接口
src/main/java/com/poetry/forum/service/ # 应有19个Service接口
src/main/java/com/poetry/forum/service/impl/ # 应有19个ServiceImpl类
```

### 配置验收

- `application.yml` 加载正常
- 可以连接到 MySQL 数据库
- 可以连接到 Redis
- JWT 配置正确（secret 长度>=256位）
- 跨域配置生效

---

## 📝 注意事项

### MySQL 版本要求

- 必须使用 MySQL 5.7+
- 推荐 MySQL 8.0+（更好的全文索引支持）

### 字符集设置

- 数据库字符集：`utf8mb4`
- 排序规则：`utf8mb4_unicode_ci`

### 触发器测试

- 每创建一个触发器都要立即测试
- 避免后期发现问题难以排查

### 代码生成器

- 生成后要检查字段映射是否正确
- 特别注意日期字段的类型（LocalDateTime）
- 检查逻辑删除字段配置

### 配置文件安全

- 敏感信息（密码、密钥）不要提交到 Git
- 使用环境变量或配置中心

---

## 🔗 参考文档

- [poem_database.md](./poem_database.md) - 完整数据库设计
- [poem_design.md](./poem_design.md) - 技术栈说明