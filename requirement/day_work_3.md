# 第3天:诗词库模块开发

## 📋 今日目标

完成诗词库模块,包括诗词列表查询、详情展示、每日一诗、收藏管理、搜索功能。

## 🎯 核心任务

### 1. 实体类和Mapper（1.5小时）
- [ ] 创建实体类
  - Poem.java（诗词表）
  - DailyPoem.java（每日一诗表）
  - Collection.java（收藏表）

- [ ] 创建Mapper接口
  - PoemMapper.java
  - DailyPoemMapper.java
  - CollectionMapper.java

- [ ] 创建DTO和VO类
  - PoemQueryRequest.java（诗词查询请求）
  - PoemDetailVO.java（诗词详情返回）
  - PoemListVO.java（诗词列表返回）
  - DailyPoemVO.java（每日一诗返回）

### 2. 诗词列表与筛选（3小时）
- [ ] PoemService.java - 诗词服务
  - getPoemList(PoemQueryRequest request) - 获取诗词列表（分页）
  - getPoemById(Long poemId) - 获取诗词详情
  - increaseViewCount(Long poemId) - 增加浏览数
  - searchPoems(String keyword) - 搜索诗词

- [ ] 实现列表查询功能
  - 支持分页（page, pageSize）
  - 支持按朝代筛选（dynasty）
  - 支持按分类筛选（category）
  - 支持按主题筛选（theme）
  - 支持按作者筛选（author）
  - 支持多条件组合查询
  - 按创建时间倒序排序

- [ ] PoemController.java - 诗词接口
  - GET /api/poems - 获取诗词列表
  - GET /api/poems/{id} - 获取诗词详情

- [ ] 实现详情展示
  - 返回完整诗词信息（title, author, dynasty, content）
  - 返回译文（translation）
  - 返回赏析（appreciation）
  - 返回注释（annotations，JSON格式）
  - 返回收藏状态（isCollected）
  - 增加浏览数（view_count）

### 3. 每日一诗功能（2小时）
- [ ] DailyPoemService.java - 每日一诗服务
  - getDailyPoem() - 获取今日推荐诗词
  - setDailyPoem(Long poemId, String reason) - 设置每日一诗（管理员）

- [ ] 实现缓存逻辑
  - 检查Redis缓存是否存在（key: daily_poem:YYYY-MM-DD）
  - 如果存在，直接返回缓存数据
  - 如果不存在，查询daily_poem表
  - 如果表中也没有，随机选择一首诗词
  - 写入daily_poem表
  - 写入Redis缓存，过期时间24小时

- [ ] DailyPoemController.java - 每日一诗接口
  - GET /api/poems/daily - 获取每日一诗

- [ ] 推荐算法
  - 优先选择经典名作
  - 避免短时间内重复
  - 考虑季节、节日等因素

### 4. 收藏管理（2小时）
- [ ] CollectionService.java - 收藏服务
  - collectPoem(Long userId, Long poemId) - 收藏诗词
  - uncollectPoem(Long userId, Long poemId) - 取消收藏
  - isCollected(Long userId, Long poemId) - 检查是否已收藏
  - getUserCollections(Long userId, String type) - 获取用户收藏列表

- [ ] 实现收藏功能
  - 检查是否已收藏（唯一索引约束）
  - 插入collection记录
  - 触发器自动更新collect_count
  - 检查成就解锁（如"收藏第一位诗词"）

- [ ] CollectionController.java - 收藏接口
  - POST /api/poems/{id}/collect - 收藏诗词
  - DELETE /api/poems/{id}/collect - 取消收藏
  - GET /api/users/me/collections - 获取收藏列表

### 5. 诗词搜索功能（2.5小时）
- [ ] SearchService.java - 搜索服务
  - searchPoems(String keyword) - 搜索诗词
  - saveSearchHistory(Long userId, String keyword, String searchType) - 保存搜索历史
  - getHotSearch() - 获取热门搜索
  - getSearchSuggestions(String keyword) - 搜索建议

- [ ] 实现全文搜索
  - 方案1：MySQL FULLTEXT索引（5.7+）
    ```sql
    SELECT * FROM poem
    WHERE MATCH(title, content, author) AGAINST(? IN NATURAL LANGUAGE MODE)
    ```
  - 方案2：LIKE模糊查询（适用于小数据量）
  - 方案3：使用search_index表（专用搜索表）

- [ ] 搜索功能实现
  - 支持标题、作者、内容搜索
  - 返回结果高亮关键字
  - 记录搜索历史
  - 统计搜索次数（用于热门搜索）

- [ ] SearchController.java - 搜索接口
  - GET /api/search/poems - 搜索诗词
  - GET /api/search/hot - 获取热门搜索
  - GET /api/search/suggestions - 搜索建议

### 6. 浏览历史记录（1小时）
- [ ] ViewHistoryService.java - 浏览历史服务
  - recordView(Long userId, String targetType, Long targetId) - 记录浏览

- [ ] 实现功能
  - 记录用户浏览的诗词
  - 用于推荐系统
  - 限制保存最近100条记录

### 🌅 第3天上午（4小时）

#### 0. 微信小程序登录（1.5小时）
**时间：** 9:00 - 10:30

##### 补充 WechatConfig 配置类

```java
@Configuration
@ConfigurationProperties(prefix = "wechat")
@Data
public class WechatConfig {
    private String appId;
    private String appSecret;
}
```

##### WechatService.java - 微信服务

```java
@Service
public class WechatService {

    @Autowired
    private WechatConfig wechatConfig;

    @Autowired
    private RestTemplate restTemplate;

    public WechatSession code2Session(String code) {
        String url = String.format(
            "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code",
            wechatConfig.getAppId(),
            wechatConfig.getAppSecret(),
            code
        );

        WechatSessionResponse response = restTemplate.getForObject(url, WechatSessionResponse.class);

        if (response == null || response.getErrcode() != null) {
            throw new BusinessException("微信登录失败：" + response.getErrmsg());
        }

        return new WechatSession(response.getOpenid(), response.getSessionKey());
    }
}
```

##### AuthService 补充微信登录

```java
@Override
@Transactional
public LoginResponse loginByWechat(String code) {
    // 1. 调用微信API获取openid
    WechatSession session = wechatService.code2Session(code);

    // 2. 根据openid查询用户
    User user = userMapper.selectOne(
        new QueryWrapper<User>().eq("openid", session.getOpenid())
    );

    // 3. 不存在则创建新用户
    if (user == null) {
        user = new User();
        user.setOpenid(session.getOpenid());
        user.setUsername("诗友_" + RandomUtil.randomNumbers(6));
        user.setAvatar(getDefaultAvatar());
        user.setLevel(1);
        user.setExp(0);
        userMapper.insert(user);

        // 初始化统计
        UserStats stats = new UserStats();
        stats.setUserId(user.getId());
        userStatsMapper.insert(stats);
    }

    // 4. 生成token
    String accessToken = jwtUtil.generateToken(user.getId());
    String refreshToken = jwtUtil.generateRefreshToken(user.getId());

    return buildLoginResponse(user, accessToken, refreshToken);
}
```

##### AuthController 补充接口

```java
@PostMapping("/wechat/login")
public Result<LoginResponse> loginByWechat(@RequestBody @Valid WechatLoginRequest request) {
    LoginResponse response = authService.loginByWechat(request.getCode());
    return Result.success(response);
}
```

##### 测试微信登录

- 使用微信开发者工具获取测试 code
- 调用接口验证登录流程

#### 1. 诗词数据准备（1小时）
**时间：** 10:30 - 11:30

##### 下载诗词数据

```bash
# 从GitHub下载chinese-poetry项目
git clone https://github.com/chinese-poetry/chinese-poetry.git

# 或使用已整理的数据集
```

##### 编写数据导入脚本

```python
import json
import pymysql

# 连接数据库
conn = pymysql.connect(
    host='localhost',
    user='root',
    password='root',
    database='poetry_society',
    charset='utf8mb4'
)

cursor = conn.cursor()

# 读取唐诗数据
with open('tang_poems.json', 'r', encoding='utf-8') as f:
    poems = json.load(f)

# 批量插入
for poem in poems[:200]:  # 先导入200首测试
    cursor.execute("""
        INSERT INTO poem (title, author, dynasty, content, category, theme, tags)
        VALUES (%s, %s, %s, %s, %s, %s, %s)
    """, (
        poem.get('title'),
        poem.get('author'),
        '唐',
        '\n'.join(poem.get('paragraphs', [])),
        poem.get('category', '五言绝句'),
        poem.get('theme', ''),
        json.dumps(poem.get('tags', []))
    ))

conn.commit()
conn.close()
print(f"成功导入 {len(poems)} 首诗词")
```

##### 验证导入结果

```sql
SELECT COUNT(*) FROM poem;  -- 应该>=200
SELECT * FROM poem LIMIT 10;  -- 检查数据格式
```

#### 2. 检查实体类（0.5小时）
**时间：** 11:30 - 12:00

##### 检查 Poem 实体类

```java
@Data
@TableName("poem")
public class Poem {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;
    private String author;
    private String dynasty;

    @TableField(value = "content", jdbcType = JdbcType.LONGTEXT)
    private String content;

    private String category;
    private String theme;

    // annotations是JSON字段，需要特殊处理
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Annotation> annotations;

    private Integer viewCount;
    private Integer collectCount;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}

// 注释对象
@Data
public class Annotation {
    private String word;      // 词语
    private String meaning;   // 解释
}
```

##### 创建 DTO 和 VO

- `PoemQueryRequest.java`
- `PoemDetailVO.java`
- `PoemListVO.java`
- `DailyPoemVO.java`

---

### 🌆 第3天下午（4小时）

#### 3. 诗词列表与详情（2.5小时）
**时间：** 14:00 - 16:30

##### PoemService.java - 诗词服务

```java
public interface PoemService {
    // 获取诗词列表
    PageResult<PoemListVO> getPoemList(PoemQueryRequest request);

    // 获取诗词详情
    PoemDetailVO getPoemById(Long poemId);

    // 增加浏览数
    void increaseViewCount(Long poemId);
}
```

##### PoemServiceImpl.java - 实现类

```java
@Service
public class PoemServiceImpl implements PoemService {

    @Autowired
    private PoemMapper poemMapper;

    @Autowired
    private CollectionMapper collectionMapper;

    @Autowired
    private RedisUtil redisUtil;

    @Override
    public PageResult<PoemListVO> getPoemList(PoemQueryRequest request) {
        // 1. 构建查询条件
        QueryWrapper<Poem> wrapper = new QueryWrapper<>();

        // 朝代筛选
        if (StrUtil.isNotBlank(request.getDynasty())) {
            wrapper.eq("dynasty", request.getDynasty());
        }

        // 分类筛选
        if (StrUtil.isNotBlank(request.getCategory())) {
            wrapper.eq("category", request.getCategory());
        }

        // 主题筛选
        if (StrUtil.isNotBlank(request.getTheme())) {
            wrapper.eq("theme", request.getTheme());
        }

        // 作者筛选
        if (StrUtil.isNotBlank(request.getAuthor())) {
            wrapper.eq("author", request.getAuthor());
        }

        // 关键词搜索（简单LIKE）
        if (StrUtil.isNotBlank(request.getSearch())) {
            wrapper.and(w -> w
                .like("title", request.getSearch())
                .or().like("content", request.getSearch())
                .or().like("author", request.getSearch())
            );
        }

        // 排序
        wrapper.orderByDesc("created_at");

        // 2. 分页查询
        Page<Poem> page = new Page<>(request.getPage(), request.getPageSize());
        Page<Poem> result = poemMapper.selectPage(page, wrapper);

        // 3. 转换为VO
        List<PoemListVO> voList = result.getRecords().stream()
            .map(this::convertToPoemListVO)
            .collect(Collectors.toList());

        return PageResult.of(voList, result.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public PoemDetailVO getPoemById(Long poemId) {
        // 1. 查询诗词
        Poem poem = poemMapper.selectById(poemId);
        if (poem == null) {
            throw new BusinessException("诗词不存在");
        }

        // 2. 异步增加浏览数
        CompletableFuture.runAsync(() -> increaseViewCount(poemId));

        // 3. 转换为VO
        PoemDetailVO vo = convertToPoemDetailVO(poem);

        // 4. 查询收藏状态（如果用户已登录）
        Long userId = UserContext.getUserId();
        if (userId != null) {
            boolean isCollected = collectionMapper.exists(
                new QueryWrapper<Collection>()
                    .eq("user_id", userId)
                    .eq("target_type", "poem")
                    .eq("target_id", poemId)
            );
            vo.setCollected(isCollected);
        }

        return vo;
    }

    @Override
    @Async
    public void increaseViewCount(Long poemId) {
        poemMapper.incrementViewCount(poemId);
    }
}
```

##### PoemMapper.xml - 增加浏览数的 SQL

```xml
<update id="incrementViewCount">
    UPDATE poem
    SET view_count = view_count + 1
    WHERE id = #{poemId}
</update>
```

##### PoemController.java - 诗词接口

```java
@RestController
@RequestMapping("/api/poems")
public class PoemController {

    @Autowired
    private PoemService poemService;

    @GetMapping
    public Result<PageResult<PoemListVO>> getPoemList(@Valid PoemQueryRequest request) {
        PageResult<PoemListVO> result = poemService.getPoemList(request);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<PoemDetailVO> getPoemById(@PathVariable Long id) {
        PoemDetailVO vo = poemService.getPoemById(id);
        return Result.success(vo);
    }
}
```

#### 4. 每日一诗功能（1.5小时）
**时间：** 16:30 - 18:00

##### DailyPoemService.java

```java
public interface DailyPoemService {
    // 获取今日推荐
    DailyPoemVO getDailyPoem();

    // 设置每日一诗（管理员）
    void setDailyPoem(Long poemId, String reason);
}
```

##### DailyPoemServiceImpl.java

```java
@Service
public class DailyPoemServiceImpl implements DailyPoemService {

    @Autowired
    private DailyPoemMapper dailyPoemMapper;

    @Autowired
    private PoemMapper poemMapper;

    @Autowired
    private RedisUtil redisUtil;

    @Override
    public DailyPoemVO getDailyPoem() {
        String today = LocalDate.now().toString();
        String cacheKey = "daily_poem:" + today;

        // 1. 先从Redis获取
        DailyPoemVO cached = (DailyPoemVO) redisUtil.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        // 2. 查询数据库
        DailyPoem dailyPoem = dailyPoemMapper.selectOne(
            new QueryWrapper<DailyPoem>().eq("display_date", today)
        );

        // 3. 如果没有，随机选择一首
        if (dailyPoem == null) {
            dailyPoem = selectRandomPoem(today);
        }

        // 4. 查询诗词详情
        Poem poem = poemMapper.selectById(dailyPoem.getPoemId());

        // 5. 组装VO
        DailyPoemVO vo = new DailyPoemVO();
        vo.setPoem(poem);
        vo.setReason(dailyPoem.getReason());
        vo.setDisplayDate(dailyPoem.getDisplayDate());

        // 6. 缓存到Redis（24小时）
        redisUtil.set(cacheKey, vo, 86400);

        return vo;
    }

    private DailyPoem selectRandomPoem(String date) {
        // 简单随机选择
        List<Poem> poems = poemMapper.selectList(
            new QueryWrapper<Poem>()
                .orderByAsc("RAND()")
                .last("LIMIT 1")
        );

        if (poems.isEmpty()) {
            throw new BusinessException("暂无诗词数据");
        }

        DailyPoem dailyPoem = new DailyPoem();
        dailyPoem.setPoemId(poems.get(0).getId());
        dailyPoem.setDisplayDate(LocalDate.parse(date));
        dailyPoem.setReason("今日为您推荐这首经典诗词");

        dailyPoemMapper.insert(dailyPoem);

        return dailyPoem;
    }
}
```

##### DailyPoemController.java

```java
@RestController
@RequestMapping("/api/poems")
public class DailyPoemController {

    @Autowired
    private DailyPoemService dailyPoemService;

    @GetMapping("/daily")
    public Result<DailyPoemVO> getDailyPoem() {
        DailyPoemVO vo = dailyPoemService.getDailyPoem();
        return Result.success(vo);
    }
}
```

---

### 🌙 第3天晚上或第4天上午（4小时）

#### 5. 收藏管理（2小时）
**时间：** 19:00 - 21:00 或 第4天 9:00 - 11:00

##### CollectionService.java

```java
public interface CollectionService {
    // 收藏诗词
    void collectPoem(Long userId, Long poemId);

    // 取消收藏
    void uncollectPoem(Long userId, Long poemId);

    // 检查是否已收藏
    boolean isCollected(Long userId, Long poemId);

    // 获取用户收藏列表
    PageResult<PoemListVO> getUserCollections(Long userId, Integer page, Integer pageSize);
}
```

##### CollectionServiceImpl.java

```java
@Service
public class CollectionServiceImpl implements CollectionService {

    @Autowired
    private CollectionMapper collectionMapper;

    @Autowired
    private PoemMapper poemMapper;

    @Override
    @Transactional
    public void collectPoem(Long userId, Long poemId) {
        // 1. 检查诗词是否存在
        Poem poem = poemMapper.selectById(poemId);
        if (poem == null) {
            throw new BusinessException("诗词不存在");
        }

        // 2. 检查是否已收藏
        if (isCollected(userId, poemId)) {
            throw new BusinessException("已经收藏过了");
        }

        // 3. 插入收藏记录
        Collection collection = new Collection();
        collection.setUserId(userId);
        collection.setTargetType("poem");
        collection.setTargetId(poemId);
        collectionMapper.insert(collection);

        // 触发器会自动更新poem表的collect_count

        // 4. 清除缓存
        redisUtil.delete("user:collections:" + userId);
    }

    @Override
    @Transactional
    public void uncollectPoem(Long userId, Long poemId) {
        collectionMapper.delete(
            new QueryWrapper<Collection>()
                .eq("user_id", userId)
                .eq("target_type", "poem")
                .eq("target_id", poemId)
        );

        // 触发器会自动更新collect_count

        redisUtil.delete("user:collections:" + userId);
    }

    @Override
    public boolean isCollected(Long userId, Long poemId) {
        return collectionMapper.exists(
            new QueryWrapper<Collection>()
                .eq("user_id", userId)
                .eq("target_type", "poem")
                .eq("target_id", poemId)
        );
    }
}
```

##### CollectionController.java

```java
@RestController
@RequestMapping("/api/poems")
public class CollectionController {

    @Autowired
    private CollectionService collectionService;

    @PostMapping("/{id}/collect")
    public Result<Void> collectPoem(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        collectionService.collectPoem(userId, id);
        return Result.success(null);
    }

    @DeleteMapping("/{id}/collect")
    public Result<Void> uncollectPoem(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        collectionService.uncollectPoem(userId, id);
        return Result.success(null);
    }
}

// 在UserController中添加
@GetMapping("/me/collections")
public Result<PageResult<PoemListVO>> getMyCollections(
        @RequestParam(defaultValue = "1") Integer page,
        @RequestParam(defaultValue = "20") Integer pageSize) {
    Long userId = UserContext.getUserId();
    PageResult<PoemListVO> result = collectionService.getUserCollections(userId, page, pageSize);
    return Result.success(result);
}
```

#### 6. 基础搜索功能（1小时）
**时间：** 21:00 - 22:00 或 第4天 11:00 - 12:00

##### 在 PoemService 中添加搜索方法

```java
public interface PoemService {
    // ... 已有方法

    // 搜索诗词（基础版）
    PageResult<PoemListVO> searchPoems(String keyword, Integer page, Integer pageSize);
}
```

##### 实现搜索（使用 LIKE）

```java
@Override
public PageResult<PoemListVO> searchPoems(String keyword, Integer page, Integer pageSize) {
    if (StrUtil.isBlank(keyword)) {
        throw new BusinessException("搜索关键词不能为空");
    }

    // 使用LIKE模糊查询（简单但够用）
    QueryWrapper<Poem> wrapper = new QueryWrapper<>();
    wrapper.and(w -> w
        .like("title", keyword)
        .or().like("content", keyword)
        .or().like("author", keyword)
    );

    wrapper.orderByDesc("collect_count", "view_count");  // 按热度排序

    Page<Poem> pageObj = new Page<>(page, pageSize);
    Page<Poem> result = poemMapper.selectPage(pageObj, wrapper);

    List<PoemListVO> voList = result.getRecords().stream()
        .map(this::convertToPoemListVO)
        .collect(Collectors.toList());

    return PageResult.of(voList, result.getTotal(), page, pageSize);
}
```

##### SearchController.java

```java
@RestController
@RequestMapping("/api/search")
public class SearchController {

    @Autowired
    private PoemService poemService;

    @GetMapping("/poems")
    public Result<PageResult<PoemListVO>> searchPoems(
            @RequestParam String q,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize) {

        PageResult<PoemListVO> result = poemService.searchPoems(q, page, pageSize);
        return Result.success(result);
    }
}
```

#### 7. 单元测试（1小时）
**时间：** 22:00 - 23:00 或 第4天 13:00 - 14:00

##### PoemServiceTest.java

```java
@SpringBootTest
public class PoemServiceTest {

    @Autowired
    private PoemService poemService;

    @Test
    public void testGetPoemList() {
        PoemQueryRequest request = new PoemQueryRequest();
        request.setPage(1);
        request.setPageSize(10);
        request.setDynasty("唐");

        PageResult<PoemListVO> result = poemService.getPoemList(request);

        assertNotNull(result);
        assertTrue(result.getTotal() > 0);
    }

    @Test
    public void testGetPoemById() {
        PoemDetailVO vo = poemService.getPoemById(1L);
        assertNotNull(vo);
        assertNotNull(vo.getTitle());
    }

    @Test
    public void testSearchPoems() {
        PageResult<PoemListVO> result = poemService.searchPoems("春", 1, 10);
        assertNotNull(result);
    }
}
```

##### CollectionServiceTest.java

```java
@SpringBootTest
public class CollectionServiceTest {

    @Autowired
    private CollectionService collectionService;

    @Test
    @Transactional
    public void testCollectAndUncollect() {
        Long userId = 1L;
        Long poemId = 1L;

        // 收藏
        collectionService.collectPoem(userId, poemId);
        assertTrue(collectionService.isCollected(userId, poemId));

        // 取消收藏
        collectionService.uncollectPoem(userId, poemId);
        assertFalse(collectionService.isCollected(userId, poemId));
    }
}
```

---

## ✅ 验收标准

### API 测试

```bash
# 1. 获取诗词列表
curl "http://localhost:8080/api/poems?page=1&pageSize=10"
# 期望：返回10首诗词

# 2. 按朝代筛选
curl "http://localhost:8080/api/poems?dynasty=唐&page=1&pageSize=10"
# 期望：返回唐朝诗词

# 3. 获取诗词详情
curl "http://localhost:8080/api/poems/1"
# 期望：返回完整诗词信息，包括译文、注释

# 4. 获取每日一诗
curl "http://localhost:8080/api/poems/daily"
# 期望：返回今日推荐诗词

# 5. 收藏诗词
curl -X POST "http://localhost:8080/api/poems/1/collect" \
  -H "Authorization: Bearer {token}"
# 期望：收藏成功

# 6. 取消收藏
curl -X DELETE "http://localhost:8080/api/poems/1/collect" \
  -H "Authorization: Bearer {token}"
# 期望：取消成功

# 7. 获取收藏列表
curl "http://localhost:8080/api/users/me/collections?page=1&pageSize=10" \
  -H "Authorization: Bearer {token}"
# 期望：返回用户收藏的诗词

# 8. 搜索诗词
curl "http://localhost:8080/api/search/poems?q=春&page=1&pageSize=10"
# 期望：返回包含"春"的诗词
```

### 数据库验证

```sql
-- 1. 检查诗词数量
SELECT COUNT(*) FROM poem;
-- 应该>=200

-- 2. 检查浏览数增加
SELECT view_count FROM poem WHERE id = 1;
-- 多次访问详情页后，view_count应该增加

-- 3. 检查收藏记录
SELECT * FROM collection WHERE user_id = 1 AND target_type = 'poem';
-- 应该有收藏记录

-- 4. 检查触发器（收藏计数）
SELECT collect_count FROM poem WHERE id = 1;
-- 收藏后，collect_count应该+1

-- 5. 检查每日一诗
SELECT * FROM daily_poem WHERE display_date = CURDATE();
-- 应该有今天的记录
```

### Redis 验证

```bash
# 1. 检查每日一诗缓存
redis-cli GET "daily_poem:2025-12-29"
# 应该返回序列化的DailyPoemVO

# 2. 检查缓存过期时间
redis-cli TTL "daily_poem:2025-12-29"
# 应该约为86400秒（24小时）
```

---

## 📝 注意事项

### 数据相关

1. **诗词数据质量**：确保导入的数据中 `title`、`author`、`content` 不为空
2. **JSON 字段处理**：`annotations` 和 `tags` 字段需要配置 `JacksonTypeHandler`
3. **文本长度**：`content` 字段使用 `LONGTEXT` 类型

### 性能优化

1. **浏览数更新**：使用异步方式更新，避免阻塞请求
2. **缓存策略**：每日一诗缓存 24 小时，用户信息缓存 1 小时
3. **数据库索引**：确保 `dynasty`、`category`、`author` 字段有索引


**建议**：
- 第3天上午+下午（8小时）：微信登录 + 数据导入 + 诗词功能
- 第3天晚上或第4天上午（3小时）：收藏 + 搜索 + 测试

---

## 💡 完成后的成果

完成第3天工作后,你应该拥有：

✅ 微信小程序登录功能
✅ 200+ 首诗词数据
✅ 诗词列表（支持筛选和分页）
✅ 诗词详情（包含译文和注释）
✅ 每日一诗（带 Redis 缓存）
✅ 收藏功能（支持收藏和取消）
✅ 基础搜索（标题、作者、内容）
✅ 浏览数自动统计

---

## 🔗 参考文档

- [poem_design.md](./poem_design.md) - 诗词库模块（2.2节）
- [poem_system_check.md](./poem_system_check.md) - 诗词库模块测试用例（第2节）