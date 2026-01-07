# 第2天：用户认证系统开发

## 📋 今日目标

完成用户认证模块，包括手机号登录、JWT Token 管理、用户信息管理。

## 🎯 核心任务


### 1. 实体类和Mapper创建（2小时）
- [ ] 创建实体类
  - User.java（用户表）
  - UserStats.java（用户统计表）
  - SmsCode.java（短信验证码表）
  - LoginHistory.java（登录历史表）

- [ ] 创建Mapper接口
  - UserMapper.java
  - UserStatsMapper.java
  - SmsCodeMapper.java
  - LoginHistoryMapper.java

- [ ] 创建DTO类
  - PhoneLoginRequest.java（手机号登录请求）
  - SendSmsRequest.java（发送短信请求）
  - UpdateUserRequest.java（更新用户信息请求）
  - RegisterByPhoneRequest.java（手机号注册请求）

### 2. 短信验证码服务（2.5小时）
- [ ] SmsService.java - 短信服务
  - sendLoginCode(String phone) - 发送登录验证码
  - sendBindCode(String phone) - 发送绑定验证码
  - verifyCode(String phone, String code, String type) - 验证验证码

- [ ] 实现验证码生成逻辑
  - 6位随机数字
  - 5分钟有效期
  - 60秒发送间隔限制（Redis控制）

- [ ] 集成阿里云短信SDK
  - 配置短信签名和模板
  - 发送短信
  - 错误处理

- [ ] SmsCodeController.java - 短信接口
  - POST /api/auth/sms/send - 发送验证码
  - 限流控制（同一手机号60秒只能发一次）

### 3. 认证服务开发（3小时）
- [ ] AuthService.java - 认证服务
  - loginByPhone(String phone, String code) - 手机号验证码登录
  - registerByPhone(String phone, String code, String username) - 手机号注册
  - refreshToken(String token) - 刷新token
  - logout(String token) - 退出登录

- [ ] 实现新用户自动注册逻辑
  - 验证码验证成功后检查用户是否存在
  - 不存在则自动创建用户
  - 初始化user_stats记录
  - 生成默认昵称

- [ ] JWT Token生成和管理
  - 生成access_token（24小时有效）
  - 生成refresh_token（7天有效）
  - Redis存储token黑名单

- [ ] AuthController.java - 认证接口
  - POST /api/auth/phone/login - 手机号登录
  - POST /api/auth/phone/register - 手机号注册
  - POST /api/auth/refresh - 刷新token
  - POST /api/auth/logout - 退出登录

### 4. 用户信息服务（2小时）
- [ ] UserService.java - 用户服务
  - getUserById(Long userId) - 获取用户信息
  - updateUser(Long userId, UpdateUserRequest request) - 更新用户信息
  - checkUsernameExists(String username) - 检查昵称是否存在
  - updateExp(Long userId, int exp) - 更新经验值
  - checkLevelUp(Long userId) - 检查是否升级
  - initUserStats(Long userId) - 初始化用户统计

- [ ] UserController.java - 用户接口
  - GET /api/users/me - 获取当前用户信息
  - PUT /api/users/me - 更新当前用户信息
  - GET /api/users/{id} - 获取指定用户信息

- [ ] 实现用户等级逻辑
  - 根据exp计算当前等级
  - 查询user_level_config表
  - 计算升级进度百分比

### 5. 登录历史记录（1小时）
- [ ] LoginHistoryService.java - 登录历史服务
  - recordLogin(Long userId, String loginType, String deviceType, String ip) - 记录登录历史

- [ ] 实现功能
  - 记录登录时间、IP、设备信息
  - 记录登录成功/失败状态
  - 从User-Agent中解析设备信息

### 6. 拦截器和过滤器（1.5小时）
- [ ] JwtAuthenticationFilter.java - JWT认证过滤器
  - 从请求头中提取token
  - 验证token有效性
  - 将用户信息存入ThreadLocal

- [ ] LoginRequiredInterceptor.java - 登录拦截器
  - 配置需要登录的路径
  - 配置白名单路径
  - 验证登录状态

- [ ] 用户上下文
  - UserContext.java - 存储当前登录用户信息
  - UserContextHolder.java - ThreadLocal管理


### 🌅 上午（4小时）

#### 1. 检查和完善实体类（1小时）
**时间：** 9:00 - 10:00

##### 检查第 1 天生成的实体类

- `User.java`（用户表）
- `UserStats.java`（用户统计表）
- `SmsCode.java`（短信验证码表）

##### 补充必要注解

```java
@TableField(fill = FieldFill.INSERT)
private LocalDateTime createdAt;

@TableField(fill = FieldFill.INSERT_UPDATE)
private LocalDateTime updatedAt;

@TableLogic
private Integer deleted;
```

##### 创建 DTO 类

- `request/PhoneLoginRequest.java`
- `request/SendSmsRequest.java`
- `request/UpdateUserRequest.java`
- `response/UserInfoResponse.java`
- `response/LoginResponse.java`

##### 创建自定义异常类

```java
public class AuthException extends BusinessException {
    public AuthException(String message) {
        super(40001, message);
    }
}

public class SmsException extends BusinessException {
    public SmsException(String message) {
        super(40002, message);
    }
}
```

#### 2. 短信验证码服务（2小时）
**时间：** 10:00 - 12:00

##### SmsService.java - 短信服务接口

```java
public interface SmsService {
    // 发送登录验证码
    void sendLoginCode(String phone);

    // 发送绑定验证码
    void sendBindCode(String phone);

    // 验证验证码
    boolean verifyCode(String phone, String code, String type);

    // 检查发送频率
    boolean checkSendLimit(String phone);
}
```

##### SmsServiceImpl.java - 实现类

**核心功能：**
- 生成 6 位随机验证码
- 调用阿里云短信 SDK 发送
- 验证码加密后存入数据库（BCrypt）
- 同时存入 Redis（5 分钟过期）
- 使用 Redis 控制 60 秒发送限制

```java
@Service
public class SmsServiceImpl implements SmsService {

    @Autowired
    private SmsCodeMapper smsCodeMapper;

    @Autowired
    private RedisUtil redisUtil;

    @Override
    public void sendLoginCode(String phone) {
        // 1. 检查发送频率
        String limitKey = "sms:limit:" + phone;
        if (redisUtil.hasKey(limitKey)) {
            throw new SmsException("验证码发送过于频繁，请60秒后再试");
        }

        // 2. 生成验证码
        String code = generateCode();

        // 3. 调用阿里云发送
        sendSmsToAliyun(phone, code);

        // 4. 存储到数据库（加密）
        SmsCode smsCode = new SmsCode();
        smsCode.setPhone(phone);
        smsCode.setCode(BCrypt.hashpw(code, BCrypt.gensalt()));
        smsCode.setType("login");
        smsCode.setExpiredAt(LocalDateTime.now().plusMinutes(5));
        smsCodeMapper.insert(smsCode);

        // 5. 存储到Redis（原文，5分钟）
        String redisKey = "sms:code:" + phone + ":login";
        redisUtil.set(redisKey, code, 300);

        // 6. 设置发送限制（60秒）
        redisUtil.set(limitKey, "1", 60);
    }

    private String generateCode() {
        return String.valueOf((int)((Math.random() * 9 + 1) * 100000));
    }
}
```

##### SmsController.java - 短信接口

```java
@RestController
@RequestMapping("/api/auth/sms")
public class SmsController {

    @Autowired
    private SmsService smsService;

    @PostMapping("/send")
    public Result<Void> sendSms(@RequestBody @Valid SendSmsRequest request) {
        // 验证手机号格式
        if (!PhoneUtil.isValid(request.getPhone())) {
            return Result.error("手机号格式不正确");
        }

        smsService.sendLoginCode(request.getPhone());
        return Result.success(null);
    }
}
```

#### 3. 认证服务开发（第一部分：1小时）
**时间：** 13:00 - 14:00

##### UserContext.java - 用户上下文

```java
public class UserContext {
    private static final ThreadLocal<Long> userIdHolder = new ThreadLocal<>();

    public static void setUserId(Long userId) {
        userIdHolder.set(userId);
    }

    public static Long getUserId() {
        return userIdHolder.get();
    }

    public static void clear() {
        userIdHolder.remove();
    }
}
```

---

### 🌆 下午（4小时）

#### 3. 认证服务开发（第二部分：2小时）
**时间：** 14:00 - 16:00

##### AuthService.java - 认证服务接口

```java
public interface AuthService {
    // 手机号登录
    LoginResponse loginByPhone(String phone, String code);

    // 刷新token
    LoginResponse refreshToken(String refreshToken);

    // 退出登录
    void logout(String token);
}
```

##### AuthServiceImpl.java - 实现类

```java
@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserStatsMapper userStatsMapper;

    @Autowired
    private SmsService smsService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RedisUtil redisUtil;

    @Override
    @Transactional
    public LoginResponse loginByPhone(String phone, String code) {
        // 1. 验证验证码
        if (!smsService.verifyCode(phone, code, "login")) {
            throw new AuthException("验证码错误或已过期");
        }

        // 2. 查询用户
        User user = userMapper.selectOne(
            new QueryWrapper<User>().eq("phone", phone)
        );

        // 3. 如果用户不存在，自动注册
        if (user == null) {
            user = registerNewUser(phone);
        }

        // 4. 生成token
        String accessToken = jwtUtil.generateToken(user.getId());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId());

        // 5. 存储refresh_token到Redis（7天）
        redisUtil.set("refresh_token:" + user.getId(), refreshToken, 7 * 24 * 3600);

        // 6. 返回登录信息
        return buildLoginResponse(user, accessToken, refreshToken);
    }

    private User registerNewUser(String phone) {
        // 创建用户
        User user = new User();
        user.setPhone(phone);
        user.setUsername("诗友_" + generateRandomSuffix());
        user.setAvatar(getDefaultAvatar());
        user.setLevel(1);
        user.setExp(0);
        userMapper.insert(user);

        // 初始化统计
        UserStats stats = new UserStats();
        stats.setUserId(user.getId());
        userStatsMapper.insert(stats);

        return user;
    }
}
```

##### AuthController.java - 认证接口

```java
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/phone/login")
    public Result<LoginResponse> loginByPhone(@RequestBody @Valid PhoneLoginRequest request) {
        LoginResponse response = authService.loginByPhone(
            request.getPhone(),
            request.getCode()
        );
        return Result.success(response);
    }

    @PostMapping("/refresh")
    public Result<LoginResponse> refreshToken(@RequestHeader("Refresh-Token") String refreshToken) {
        LoginResponse response = authService.refreshToken(refreshToken);
        return Result.success(response);
    }

    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader("Authorization") String token) {
        authService.logout(token);
        return Result.success(null);
    }
}
```

#### 4. 用户信息服务（1.5小时）
**时间：** 16:00 - 17:30

##### UserService.java - 用户服务

```java
public interface UserService {
    // 获取用户信息
    UserInfoResponse getUserInfo(Long userId);

    // 更新用户信息
    void updateUser(Long userId, UpdateUserRequest request);

    // 更新经验值
    void addExp(Long userId, int exp, String reason);

    // 检查并升级
    void checkAndLevelUp(Long userId);
}
```

##### UserServiceImpl.java

```java
@Service
public class UserServiceImpl implements UserService {

    @Override
    public UserInfoResponse getUserInfo(Long userId) {
        // 1. 先从Redis缓存获取
        String cacheKey = "user:info:" + userId;
        UserInfoResponse cached = (UserInfoResponse) redisUtil.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        // 2. 查询数据库
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        UserStats stats = userStatsMapper.selectOne(
            new QueryWrapper<UserStats>().eq("user_id", userId)
        );

        // 3. 查询等级信息
        UserLevelConfig levelConfig = levelConfigMapper.selectOne(
            new QueryWrapper<UserLevelConfig>().eq("level", user.getLevel())
        );

        UserLevelConfig nextLevel = levelConfigMapper.selectOne(
            new QueryWrapper<UserLevelConfig>().eq("level", user.getLevel() + 1)
        );

        // 4. 组装返回数据
        UserInfoResponse response = new UserInfoResponse();
        BeanUtils.copyProperties(user, response);
        response.setStats(stats);
        response.setLevelName(levelConfig.getName());
        response.setNextLevelExp(nextLevel != null ? nextLevel.getExpRequired() : null);

        // 5. 缓存1小时
        redisUtil.set(cacheKey, response, 3600);

        return response;
    }

    @Override
    @Transactional
    public void addExp(Long userId, int exp, String reason) {
        // 1. 更新经验值
        User user = userMapper.selectById(userId);
        user.setExp(user.getExp() + exp);
        userMapper.updateById(user);

        // 2. 检查升级
        checkAndLevelUp(userId);

        // 3. 清除缓存
        redisUtil.delete("user:info:" + userId);

        // 4. 记录日志
        log.info("用户 {} 获得 {} 经验值，原因：{}", userId, exp, reason);
    }

    @Override
    public void checkAndLevelUp(Long userId) {
        User user = userMapper.selectById(userId);

        // 查询下一等级要求
        UserLevelConfig nextLevel = levelConfigMapper.selectOne(
            new QueryWrapper<UserLevelConfig>()
                .eq("level", user.getLevel() + 1)
        );

        // 检查是否达到升级条件
        if (nextLevel != null && user.getExp() >= nextLevel.getExpRequired()) {
            user.setLevel(user.getLevel() + 1);
            userMapper.updateById(user);

            // 发布升级事件（可选）
            applicationEventPublisher.publishEvent(
                new LevelUpEvent(userId, user.getLevel())
            );
        }
    }
}
```

##### UserController.java

```java
@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/me")
    public Result<UserInfoResponse> getMyInfo() {
        Long userId = UserContext.getUserId();
        UserInfoResponse response = userService.getUserInfo(userId);
        return Result.success(response);
    }

    @PutMapping("/me")
    public Result<Void> updateMyInfo(@RequestBody @Valid UpdateUserRequest request) {
        Long userId = UserContext.getUserId();
        userService.updateUser(userId, request);
        return Result.success(null);
    }

    @GetMapping("/{id}")
    public Result<UserInfoResponse> getUserInfo(@PathVariable Long id) {
        UserInfoResponse response = userService.getUserInfo(id);
        return Result.success(response);
    }
}
```

#### 5. JWT 拦截器开发（0.5小时）
**时间：** 17:30 - 18:00

##### JwtAuthenticationFilter.java

```java
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RedisUtil redisUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                   HttpServletResponse response,
                                   FilterChain filterChain) throws ServletException, IOException {

        String token = extractToken(request);

        if (token != null) {
            try {
                // 1. 验证token
                if (!jwtUtil.validateToken(token)) {
                    throw new AuthException("Token无效");
                }

                // 2. 检查黑名单
                if (redisUtil.hasKey("token:blacklist:" + token)) {
                    throw new AuthException("Token已失效");
                }

                // 3. 解析用户ID
                Long userId = jwtUtil.getUserIdFromToken(token);

                // 4. 存入上下文
                UserContext.setUserId(userId);

            } catch (Exception e) {
                log.error("Token验证失败", e);
            }
        }

        try {
            filterChain.doFilter(request, response);
        } finally {
            UserContext.clear();
        }
    }

    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }
}
```

##### 配置过滤器

```java
@Configuration
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtFilter() {
        FilterRegistrationBean<JwtAuthenticationFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(jwtAuthenticationFilter);
        registrationBean.addUrlPatterns("/api/*");
        registrationBean.setOrder(1);
        return registrationBean;
    }
}
```

---

## ✅ 验收标准

### 功能验收

```bash
# 1. 发送短信验证码
curl -X POST http://localhost:8080/api/auth/sms/send \
  -H "Content-Type: application/json" \
  -d '{"phone":"13800138000"}'
# 期望：{"code":200,"message":"success"}

# 2. 60秒内重复发送（应该失败）
curl -X POST http://localhost:8080/api/auth/sms/send \
  -H "Content-Type: application/json" \
  -d '{"phone":"13800138000"}'
# 期望：{"code":40002,"message":"验证码发送过于频繁"}

# 3. 手机号登录（新用户自动注册）
curl -X POST http://localhost:8080/api/auth/phone/login \
  -H "Content-Type: application/json" \
  -d '{"phone":"13800138000","code":"123456"}'
# 期望：返回token和用户信息

# 4. 获取当前用户信息
curl -X GET http://localhost:8080/api/users/me \
  -H "Authorization: Bearer {token}"
# 期望：返回用户信息、等级、经验值等

# 5. 更新用户信息
curl -X PUT http://localhost:8080/api/users/me \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{"username":"新昵称","bio":"个人简介"}'
# 期望：更新成功

# 6. 测试token过期
# 修改JWT过期时间为10秒，等待过期后请求
curl -X GET http://localhost:8080/api/users/me \
  -H "Authorization: Bearer {expired_token}"
# 期望：401 Unauthorized

# 7. 刷新token
curl -X POST http://localhost:8080/api/auth/refresh \
  -H "Refresh-Token: {refresh_token}"
# 期望：返回新的access_token
```

### 数据库验收

```sql
-- 1. 检查新用户创建
SELECT * FROM user WHERE phone = '13800138000';
-- 应该有记录，username格式为"诗友_123456"

-- 2. 检查用户统计初始化
SELECT * FROM user_stats WHERE user_id = (SELECT id FROM user WHERE phone = '13800138000');
-- 应该有记录，所有计数字段为0

-- 3. 检查短信验证码记录
SELECT * FROM sms_code WHERE phone = '13800138000' ORDER BY created_at DESC LIMIT 1;
-- 应该有记录，code字段是加密的

-- 4. 检查等级配置
SELECT * FROM user_level_config ORDER BY level;
-- 应该有10条记录
```

### Redis 验收

```bash
# 1. 检查验证码缓存
redis-cli GET "sms:code:13800138000:login"
# 应该返回6位验证码

# 2. 检查发送限制
redis-cli GET "sms:limit:13800138000"
# 应该返回"1"，TTL约60秒

# 3. 检查refresh_token
redis-cli GET "refresh_token:1"
# 应该返回refresh_token，TTL约7天

# 4. 检查用户信息缓存
redis-cli GET "user:info:1"
# 应该返回序列化的用户信息
```

---

## 📝 注意事项

### 安全相关

- **验证码加密**：数据库中的验证码必须用 BCrypt 加密
- **Token 签名**：JWT secret 必须至少 256 位
- **密码传输**：如果支持密码登录，前端传输时需加密
- **防重放攻击**：可以在 token 中加入 nonce

### 性能优化

- **Redis 缓存**：用户信息、等级配置等热点数据缓存 1 小时
- **数据库索引**：确保 `phone`、`openid` 字段有索引
- **异步操作**：发送短信可以改为异步

### 代码规范

- **参数校验**：使用 `@Valid` 和 `@Validated`
- **日志记录**：关键操作（登录、注册）必须记录日志
- **异常处理**：统一使用自定义异常

---

## 🔗 参考文档

- [poem_design.md](./poem_design.md) - 认证模块（2.1节）
- [poem_system_check.md](./poem_system_check.md) - 认证模块测试用例（第1节）