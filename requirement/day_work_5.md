# 第5天:创作模块开发

## 📋 今日目标

完成创作模块的核心功能: 作品发布、草稿管理、词牌管理、AI格律检查。

---

## ⏰ 时间安排总览

- **上午**: 9:00 - 13:00 (4小时) - 实体类 + 作品管理
- **下午**: 14:00 - 18:00 (4小时) - 词牌 + AI格律检查
- **晚上**: 19:00 - 21:00 (2小时) - 点赞收藏 + 测试

---

## 🎯 核心任务

### 1. 实体类和Mapper（1小时）
- [ ] 创建实体类
  - Work.java（作品表）
  - Cipai.java（词牌表）

- [ ] 创建Mapper接口
  - WorkMapper.java
  - CipaiMapper.java

- [ ] 创建DTO和VO类
  - CreateWorkRequest.java（创建作品请求）
  - WorkDetailVO.java（作品详情返回）
  - WorkListVO.java（作品列表返回）
  - CipaiVO.java（词牌返回）

### 2. 作品发布与管理（3小时）
- [ ] WorkService.java - 作品服务
  - createWork(Long userId, CreateWorkRequest request) - 创建作品
  - updateWork(Long userId, Long workId, CreateWorkRequest request) - 更新作品
  - deleteWork(Long userId, Long workId) - 删除作品
  - publishWork(Long userId, Long workId) - 发布草稿
  - getWorkById(Long workId) - 获取作品详情
  - getWorkList(Long userId, String status, int page, int pageSize) - 获取作品列表
  - getUserWorks(Long userId, int page, int pageSize) - 获取用户作品

- [ ] 实现作品创建
  - 支持草稿状态（status=draft）
  - 支持直接发布（status=published）
  - 草稿不更新统计，不增加经验值
  - 发布时触发器更新user_stats.works_count
  - 发布时用户经验值+10
  - 检查成就解锁（如"发布第一篇作品"）

- [ ] 实现作品发布
  - 从草稿变为已发布
  - 更新published_at时间
  - 触发器自动更新works_count
  - 用户经验值+10

- [ ] 实现作品列表查询
  - 支持按状态筛选（draft/published）
  - 支持按用户查询
  - 支持按词牌筛选
  - 支持分页
  - 按published_at倒序排序

- [ ] WorkController.java - 作品接口
  - POST /api/works - 创建作品
  - PUT /api/works/{id} - 更新作品
  - DELETE /api/works/{id} - 删除作品
  - POST /api/works/{id}/publish - 发布作品
  - GET /api/works/{id} - 获取作品详情
  - GET /api/works - 获取作品列表
  - GET /api/users/{userId}/works - 获取用户作品

### 3. 词牌管理（2小时）
- [ ] CipaiService.java - 词牌服务
  - getCipaiList() - 获取所有词牌
  - getCipaiByName(String name) - 根据词牌名获取详情
  - getCipaiById(Integer id) - 根据ID获取词牌详情
  - searchCipai(String keyword) - 搜索词牌

- [ ] 实现功能
  - 返回词牌名、别名、格律模式
  - 返回字数、描述、示例
  - 支持模糊搜索

- [ ] CipaiController.java - 词牌接口
  - GET /api/cipai - 获取词牌列表
  - GET /api/cipai/{id} - 获取词牌详情
  - GET /api/cipai/search - 搜索词牌

### 4. AI格律检查功能（3小时）
- [ ] MeterCheckService.java - 格律检查服务
  - checkMeter(String content, String cipai) - 检查格律

- [ ] 实现格律检查逻辑
  - 方案1：调用AI API（推荐）
    - 集成大语言模型API（如通义千问、文心一言）
    - 构造prompt检查格律
    - 解析AI返回结果

  - 方案2：规则引擎
    - 建立词牌格律规则库
    - 平仄模式匹配
    - 韵脚检查
    - 字数统计

- [ ] 返回结果格式
  ```json
  {
    "passed": true/false,
    "score": 95,
    "suggestions": [
      "第三句平仄不符",
      "韵脚需要调整"
    ],
    "analysis": "整体格律正确，个别字可优化"
  }
  ```

- [ ] MeterCheckController.java - 格律检查接口
  - POST /api/works/check-meter - 格律检查（无需登录）

### 5. 作品点赞和收藏（1.5小时）
- [ ] 扩展LikeService和CollectionService
  - 支持target_type=work
  - 点赞作品
  - 收藏作品
  - 触发器自动更新计数

- [ ] WorkController.java - 扩展接口
  - POST /api/works/{id}/like - 点赞作品
  - DELETE /api/works/{id}/like - 取消点赞
  - POST /api/works/{id}/collect - 收藏作品
  - DELETE /api/works/{id}/collect - 取消收藏

### 6. 作品评论（1.5小时）
- [ ] 作品评论功能
  - 复用CommentService
  - 支持对作品发表评论
  - 触发器自动更新work.comment_count

- [ ] WorkController.java - 评论接口
  - POST /api/works/{workId}/comments - 发表评论
  - GET /api/works/{workId}/comments - 获取评论列表

### 7. 作品分享（1小时）
- [ ] ShareService.java - 分享服务
  - recordShare(Long userId, String targetType, Long targetId, String platform) - 记录分享
  - getShareCount(String targetType, Long targetId) - 获取分享数

- [ ] 实现功能
  - 记录分享平台（微信/朋友圈/微博/链接）
  - 统计分享次数

- [ ] ShareController.java - 分享接口
  - POST /api/works/{id}/share - 分享作品

### 🌅 上午任务（4小时）

#### 1. 实体类和 Mapper（1小时）
**时间:** 9:00 - 10:00

##### ✅ Work 实体类

```java
@Data
@TableName("work")
public class Work {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;          // 作者ID
    private String title;         // 标题(1-100字符)

    @TableField(jdbcType = JdbcType.TEXT)
    private String content;       // 作品内容

    private String cipai;         // 词牌名
    private String status;        // 状态: draft草稿/published已发布

    // 统计字段
    private Integer likeCount;
    private Integer commentCount;
    private Integer collectCount;
    private Integer viewCount;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    private LocalDateTime publishedAt;  // 发布时间
}
```

##### ✅ Cipai 实体类

```java
@Data
@TableName("cipai")
public class Cipai {
    @TableId(type = IdType.AUTO)
    private Integer id;

    private String name;          // 词牌名(如"水调歌头")
    private String alias;         // 别名
    private Integer wordCount;    // 字数

    @TableField(jdbcType = JdbcType.TEXT)
    private String description;   // 词牌描述

    @TableField(jdbcType = JdbcType.TEXT)
    private String pattern;       // 格律模式(平仄)

    @TableField(jdbcType = JdbcType.TEXT)
    private String example;       // 示例词作

    private String author;        // 示例作者

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
```

##### ✅ Mapper 接口

```java
@Mapper
public interface WorkMapper extends BaseMapper<Work> {
    // 增加浏览数
    void incrementViewCount(@Param("workId") Long workId);

    // 查询用户的作品数(已发布)
    int countPublishedWorks(@Param("userId") Long userId);
}

@Mapper
public interface CipaiMapper extends BaseMapper<Cipai> {
    // 模糊搜索词牌
    List<Cipai> searchByKeyword(@Param("keyword") String keyword);
}
```

##### ✅ DTO 和 VO 类

```java
// 创建作品请求
@Data
public class CreateWorkRequest {
    @NotBlank(message = "标题不能为空")
    @Length(min = 1, max = 100, message = "标题长度1-100字符")
    private String title;

    @NotBlank(message = "内容不能为空")
    @Length(min = 1, max = 5000, message = "内容长度1-5000字符")
    private String content;

    private String cipai;         // 词牌名(可选)

    @Pattern(regexp = "draft|published", message = "状态只能是draft或published")
    private String status;        // draft草稿/published发布
}

// 作品详情VO
@Data
public class WorkDetailVO {
    private Long id;
    private String title;
    private String content;
    private String cipai;
    private String status;

    // 作者信息
    private AuthorVO author;

    // 统计信息
    private Integer likeCount;
    private Integer commentCount;
    private Integer collectCount;
    private Integer viewCount;

    // 用户交互状态
    private Boolean isLiked;
    private Boolean isCollected;

    private LocalDateTime createdAt;
    private LocalDateTime publishedAt;
}

// 作品列表VO
@Data
public class WorkListVO {
    private Long id;
    private String title;
    private String contentPreview;  // 内容预览(前100字)
    private String cipai;
    private String status;
    private AuthorVO author;
    private Integer likeCount;
    private Integer commentCount;
    private LocalDateTime publishedAt;
}

// 词牌VO
@Data
public class CipaiVO {
    private Integer id;
    private String name;
    private String alias;
    private Integer wordCount;
    private String description;
    private String pattern;
    private String example;
    private String author;
}
```

---

#### 2. 作品发布与管理（3小时）
**时间:** 10:00 - 13:00

##### ✅ WorkService.java - 服务接口

```java
public interface WorkService {
    /**
     * 创建作品(草稿或直接发布)
     */
    WorkDetailVO createWork(Long userId, CreateWorkRequest request);

    /**
     * 更新作品
     */
    WorkDetailVO updateWork(Long userId, Long workId, CreateWorkRequest request);

    /**
     * 删除作品(物理删除)
     */
    void deleteWork(Long userId, Long workId);

    /**
     * 发布草稿
     */
    WorkDetailVO publishWork(Long userId, Long workId);

    /**
     * 获取作品详情
     */
    WorkDetailVO getWorkById(Long workId);

    /**
     * 获取用户作品列表
     */
    PageResult<WorkListVO> getWorkList(Long userId, String status, Integer page, Integer pageSize);

    /**
     * 获取公开作品列表(已发布)
     */
    PageResult<WorkListVO> getPublicWorks(Integer page, Integer pageSize);
}
```

##### ✅ WorkServiceImpl.java - 核心实现

```java
@Service
@Slf4j
public class WorkServiceImpl implements WorkService {

    @Autowired
    private WorkMapper workMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserStatsMapper userStatsMapper;

    @Autowired
    private LikeRecordMapper likeRecordMapper;

    @Autowired
    private CollectionMapper collectionMapper;

    @Autowired
    private LevelService levelService;

    @Autowired
    private AchievementService achievementService;

    @Autowired
    private RedisUtil redisUtil;

    @Override
    @Transactional
    public WorkDetailVO createWork(Long userId, CreateWorkRequest request) {
        // 1. 创建作品对象
        Work work = new Work();
        work.setUserId(userId);
        work.setTitle(request.getTitle());
        work.setContent(request.getContent());
        work.setCipai(request.getCipai());
        work.setStatus(StrUtil.isBlank(request.getStatus()) ? "draft" : request.getStatus());
        work.setLikeCount(0);
        work.setCommentCount(0);
        work.setCollectCount(0);
        work.setViewCount(0);

        // 2. 如果是直接发布,设置发布时间
        if ("published".equals(work.getStatus())) {
            work.setPublishedAt(LocalDateTime.now());
        }

        workMapper.insert(work);

        // 3. 如果是发布状态,更新统计和经验值
        if ("published".equals(work.getStatus())) {
            handlePublish(userId, work.getId());
        }

        return getWorkById(work.getId());
    }

    @Override
    @Transactional
    public WorkDetailVO updateWork(Long userId, Long workId, CreateWorkRequest request) {
        // 1. 查询作品
        Work work = workMapper.selectById(workId);
        if (work == null) {
            throw new BusinessException("作品不存在");
        }

        // 2. 权限验证
        if (!work.getUserId().equals(userId)) {
            throw new BusinessException("只能编辑自己的作品");
        }

        // 3. 记录旧状态
        String oldStatus = work.getStatus();

        // 4. 更新字段
        work.setTitle(request.getTitle());
        work.setContent(request.getContent());
        work.setCipai(request.getCipai());

        // 5. 处理状态变更
        String newStatus = StrUtil.isBlank(request.getStatus()) ? oldStatus : request.getStatus();
        work.setStatus(newStatus);

        // 从草稿变为发布
        if ("draft".equals(oldStatus) && "published".equals(newStatus)) {
            work.setPublishedAt(LocalDateTime.now());
            handlePublish(userId, workId);
        }

        workMapper.updateById(work);

        // 6. 清除缓存
        redisUtil.delete("work:" + workId);

        return getWorkById(workId);
    }

    @Override
    @Transactional
    public void deleteWork(Long userId, Long workId) {
        // 1. 查询作品
        Work work = workMapper.selectById(workId);
        if (work == null) {
            throw new BusinessException("作品不存在");
        }

        // 2. 权限验证
        if (!work.getUserId().equals(userId)) {
            throw new BusinessException("只能删除自己的作品");
        }

        // 3. 物理删除
        workMapper.deleteById(workId);

        // 4. 如果是已发布作品,更新统计
        if ("published".equals(work.getStatus())) {
            userStatsMapper.decrementWorksCount(userId);
        }

        // 5. 清除缓存
        redisUtil.delete("work:" + workId);

        log.info("用户{}删除作品{}", userId, workId);
    }

    @Override
    @Transactional
    public WorkDetailVO publishWork(Long userId, Long workId) {
        // 1. 查询作品
        Work work = workMapper.selectById(workId);
        if (work == null) {
            throw new BusinessException("作品不存在");
        }

        // 2. 权限验证
        if (!work.getUserId().equals(userId)) {
            throw new BusinessException("只能发布自己的作品");
        }

        // 3. 验证状态
        if ("published".equals(work.getStatus())) {
            throw new BusinessException("作品已发布");
        }

        // 4. 更新状态
        work.setStatus("published");
        work.setPublishedAt(LocalDateTime.now());
        workMapper.updateById(work);

        // 5. 处理发布逻辑
        handlePublish(userId, workId);

        return getWorkById(workId);
    }

    @Override
    public WorkDetailVO getWorkById(Long workId) {
        // 1. 尝试从缓存获取
        String cacheKey = "work:" + workId;
        WorkDetailVO cached = (WorkDetailVO) redisUtil.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        // 2. 查询数据库
        Work work = workMapper.selectById(workId);
        if (work == null) {
            throw new BusinessException("作品不存在");
        }

        // 3. 查询作者信息
        User author = userMapper.selectById(work.getUserId());

        // 4. 异步增加浏览数
        if ("published".equals(work.getStatus())) {
            CompletableFuture.runAsync(() -> workMapper.incrementViewCount(workId));
        }

        // 5. 转换为VO
        WorkDetailVO vo = convertToDetailVO(work, author);

        // 6. 查询当前用户的交互状态
        Long userId = UserContext.getUserId();
        if (userId != null) {
            vo.setIsLiked(isLiked(userId, workId));
            vo.setIsCollected(isCollected(userId, workId));
        }

        // 7. 缓存1小时
        redisUtil.set(cacheKey, vo, 3600);

        return vo;
    }

    @Override
    public PageResult<WorkListVO> getWorkList(Long userId, String status, Integer page, Integer pageSize) {
        // 1. 构建查询条件
        QueryWrapper<Work> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);

        // 状态筛选
        if (StrUtil.isNotBlank(status)) {
            wrapper.eq("status", status);
        }

        // 排序: 草稿按更新时间,已发布按发布时间
        if ("draft".equals(status)) {
            wrapper.orderByDesc("updated_at");
        } else {
            wrapper.orderByDesc("published_at", "created_at");
        }

        // 2. 分页查询
        Page<Work> pageObj = new Page<>(page, pageSize);
        Page<Work> result = workMapper.selectPage(pageObj, wrapper);

        // 3. 查询作者信息(批量)
        User author = userMapper.selectById(userId);

        // 4. 转换为VO
        List<WorkListVO> voList = result.getRecords().stream()
            .map(work -> convertToListVO(work, author))
            .collect(Collectors.toList());

        return PageResult.of(voList, result.getTotal(), page, pageSize);
    }

    @Override
    public PageResult<WorkListVO> getPublicWorks(Integer page, Integer pageSize) {
        // 只查询已发布的作品
        QueryWrapper<Work> wrapper = new QueryWrapper<>();
        wrapper.eq("status", "published");
        wrapper.orderByDesc("published_at");

        Page<Work> pageObj = new Page<>(page, pageSize);
        Page<Work> result = workMapper.selectPage(pageObj, wrapper);

        // 批量查询作者
        List<Long> userIds = result.getRecords().stream()
            .map(Work::getUserId)
            .distinct()
            .collect(Collectors.toList());

        Map<Long, User> userMap = new HashMap<>();
        if (!userIds.isEmpty()) {
            List<User> users = userMapper.selectBatchIds(userIds);
            userMap = users.stream()
                .collect(Collectors.toMap(User::getId, u -> u));
        }

        // 转换为VO
        Map<Long, User> finalUserMap = userMap;
        List<WorkListVO> voList = result.getRecords().stream()
            .map(work -> convertToListVO(work, finalUserMap.get(work.getUserId())))
            .collect(Collectors.toList());

        return PageResult.of(voList, result.getTotal(), page, pageSize);
    }

    // ========== 私有方法 ==========

    /**
     * 处理作品发布逻辑
     */
    private void handlePublish(Long userId, Long workId) {
        // 1. 更新用户统计
        userStatsMapper.incrementWorksCount(userId);

        // 2. 增加经验值
        levelService.addExp(userId, 10, "发布作品");

        // 3. 异步检查成就
        CompletableFuture.runAsync(() -> {
            int worksCount = workMapper.countPublishedWorks(userId);
            achievementService.checkAndUnlock(userId, "work_count", worksCount);
        });
    }

    private WorkDetailVO convertToDetailVO(Work work, User author) {
        WorkDetailVO vo = new WorkDetailVO();
        BeanUtils.copyProperties(work, vo);

        // 作者信息
        if (author != null) {
            vo.setAuthor(new AuthorVO(
                author.getId(),
                author.getUsername(),
                author.getAvatar(),
                author.getLevel()
            ));
        }

        return vo;
    }

    private WorkListVO convertToListVO(Work work, User author) {
        WorkListVO vo = new WorkListVO();
        BeanUtils.copyProperties(work, vo);

        // 作者信息
        if (author != null) {
            vo.setAuthor(new AuthorVO(
                author.getId(),
                author.getUsername(),
                author.getAvatar(),
                author.getLevel()
            ));
        }

        // 内容预览(前100字)
        if (StrUtil.isNotBlank(work.getContent()) && work.getContent().length() > 100) {
            vo.setContentPreview(work.getContent().substring(0, 100) + "...");
        } else {
            vo.setContentPreview(work.getContent());
        }

        return vo;
    }

    private boolean isLiked(Long userId, Long workId) {
        return likeRecordMapper.exists(
            new QueryWrapper<LikeRecord>()
                .eq("user_id", userId)
                .eq("target_type", "work")
                .eq("target_id", workId)
        );
    }

    private boolean isCollected(Long userId, Long workId) {
        return collectionMapper.exists(
            new QueryWrapper<Collection>()
                .eq("user_id", userId)
                .eq("target_type", "work")
                .eq("target_id", workId)
        );
    }
}
```

##### ✅ WorkController.java - 接口层

```java
@RestController
@RequestMapping("/api/works")
@Slf4j
public class WorkController {

    @Autowired
    private WorkService workService;

    /**
     * 创建作品
     */
    @PostMapping
    public Result<WorkDetailVO> createWork(@RequestBody @Valid CreateWorkRequest request) {
        Long userId = UserContext.getUserId();
        WorkDetailVO vo = workService.createWork(userId, request);
        return Result.success(vo);
    }

    /**
     * 更新作品
     */
    @PutMapping("/{id}")
    public Result<WorkDetailVO> updateWork(
            @PathVariable Long id,
            @RequestBody @Valid CreateWorkRequest request) {
        Long userId = UserContext.getUserId();
        WorkDetailVO vo = workService.updateWork(userId, id, request);
        return Result.success(vo);
    }

    /**
     * 删除作品
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteWork(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        workService.deleteWork(userId, id);
        return Result.success(null);
    }

    /**
     * 发布草稿
     */
    @PostMapping("/{id}/publish")
    public Result<WorkDetailVO> publishWork(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        WorkDetailVO vo = workService.publishWork(userId, id);
        return Result.success(vo);
    }

    /**
     * 获取作品详情
     */
    @GetMapping("/{id}")
    public Result<WorkDetailVO> getWorkById(@PathVariable Long id) {
        WorkDetailVO vo = workService.getWorkById(id);
        return Result.success(vo);
    }

    /**
     * 获取当前用户的作品列表
     */
    @GetMapping
    public Result<PageResult<WorkListVO>> getMyWorks(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        Long userId = UserContext.getUserId();
        PageResult<WorkListVO> result = workService.getWorkList(userId, status, page, pageSize);
        return Result.success(result);
    }

    /**
     * 获取指定用户的作品列表(只返回已发布)
     */
    @GetMapping("/user/{userId}")
    public Result<PageResult<WorkListVO>> getUserWorks(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        PageResult<WorkListVO> result = workService.getWorkList(userId, "published", page, pageSize);
        return Result.success(result);
    }

    /**
     * 获取公开作品列表
     */
    @GetMapping("/public")
    public Result<PageResult<WorkListVO>> getPublicWorks(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        PageResult<WorkListVO> result = workService.getPublicWorks(page, pageSize);
        return Result.success(result);
    }
}
```

---

### 🌆 下午任务（4小时）

#### 3. 词牌管理（1.5小时）
**时间:** 14:00 - 15:30

##### ✅ 词牌数据准备

**创建词牌初始数据SQL:**

```sql
INSERT INTO cipai (name, alias, word_count, description, pattern, example, author) VALUES
('水调歌头', '元会曲', 95, '词牌名,又名"元会曲""凯歌""台城游"等。以苏轼《水调歌头·明月几时有》为正体。',
'仄仄平平仄,平仄仄平平。平平仄仄平仄,仄仄仄平平。',
'明月几时有?把酒问青天。不知天上宫阙,今夕是何年。', '苏轼'),

('念奴娇', '百字令', 100, '词牌名,又名"百字令""酹江月"等。以苏轼《念奴娇·赤壁怀古》为代表作。',
'平平仄仄,仄平平、仄仄平平仄仄。',
'大江东去,浪淘尽,千古风流人物。', '苏轼'),

('沁园春', NULL, 114, '词牌名,相传为东汉明帝女沁水公主园,后来被外戚窦宪仗势夺取,有人作诗咏其事,此调因此得名。',
'仄仄平平,仄仄平平,仄仄平平。',
'北国风光,千里冰封,万里雪飘。', '毛泽东'),

('蝶恋花', '鹊踏枝', 60, '词牌名,又名"鹊踏枝""凤栖梧"等。',
'仄仄平平平仄仄,仄仄平平,仄仄平平仄。',
'槛菊愁烟兰泣露,罗幕轻寒,燕子双飞去。', '晏殊'),

('满江红', NULL, 93, '词牌名,以柳永《满江红·暮雨初收》和岳飞《满江红·怒发冲冠》最为著名。',
'仄仄平平,仄平仄、平平仄仄。',
'怒发冲冠,凭栏处、潇潇雨歇。', '岳飞');
```

##### ✅ CipaiService.java - 服务实现

```java
@Service
@Slf4j
public class CipaiServiceImpl implements CipaiService {

    @Autowired
    private CipaiMapper cipaiMapper;

    @Autowired
    private RedisUtil redisUtil;

    @Override
    public List<CipaiVO> getCipaiList() {
        // 1. 尝试从缓存获取
        String cacheKey = "cipai:list:all";
        List<CipaiVO> cached = (List<CipaiVO>) redisUtil.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        // 2. 查询数据库
        List<Cipai> cipaiList = cipaiMapper.selectList(
            new QueryWrapper<Cipai>().orderByAsc("name")
        );

        // 3. 转换为VO
        List<CipaiVO> voList = cipaiList.stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());

        // 4. 缓存24小时(词牌数据很少变化)
        redisUtil.set(cacheKey, voList, 86400);

        return voList;
    }

    @Override
    public CipaiVO getCipaiById(Integer id) {
        Cipai cipai = cipaiMapper.selectById(id);
        if (cipai == null) {
            throw new BusinessException("词牌不存在");
        }
        return convertToVO(cipai);
    }

    @Override
    public CipaiVO getCipaiByName(String name) {
        Cipai cipai = cipaiMapper.selectOne(
            new QueryWrapper<Cipai>().eq("name", name)
        );
        if (cipai == null) {
            throw new BusinessException("词牌不存在");
        }
        return convertToVO(cipai);
    }

    @Override
    public List<CipaiVO> searchCipai(String keyword) {
        if (StrUtil.isBlank(keyword)) {
            return getCipaiList();
        }

        // 搜索词牌名或别名
        List<Cipai> cipaiList = cipaiMapper.selectList(
            new QueryWrapper<Cipai>()
                .like("name", keyword)
                .or()
                .like("alias", keyword)
        );

        return cipaiList.stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
    }

    private CipaiVO convertToVO(Cipai cipai) {
        CipaiVO vo = new CipaiVO();
        BeanUtils.copyProperties(cipai, vo);
        return vo;
    }
}
```

##### ✅ CipaiController.java

```java
@RestController
@RequestMapping("/api/cipai")
@Slf4j
public class CipaiController {

    @Autowired
    private CipaiService cipaiService;

    /**
     * 获取所有词牌
     */
    @GetMapping
    public Result<List<CipaiVO>> getCipaiList() {
        List<CipaiVO> list = cipaiService.getCipaiList();
        return Result.success(list);
    }

    /**
     * 获取词牌详情
     */
    @GetMapping("/{id}")
    public Result<CipaiVO> getCipaiById(@PathVariable Integer id) {
        CipaiVO vo = cipaiService.getCipaiById(id);
        return Result.success(vo);
    }

    /**
     * 搜索词牌
     */
    @GetMapping("/search")
    public Result<List<CipaiVO>> searchCipai(@RequestParam String q) {
        List<CipaiVO> list = cipaiService.searchCipai(q);
        return Result.success(list);
    }
}
```

---

#### 4. AI格律检查功能（2.5小时）⚠️ 重点
**时间:** 15:30 - 18:00

##### ✅ MeterCheckService.java - 服务接口

```java
public interface MeterCheckService {
    /**
     * 检查格律
     * @param content 作品内容
     * @param cipai 词牌名(可选)
     * @return 格律检查结果
     */
    MeterCheckResult checkMeter(String content, String cipai);
}
```

##### ✅ MeterCheckResult.java - 返回结果

```java
@Data
public class MeterCheckResult {
    private Boolean passed;        // 是否通过
    private Integer score;         // 得分(0-100)
    private String analysis;       // 整体分析

    private List<MeterSuggestion> suggestions;  // 具体建议

    @Data
    public static class MeterSuggestion {
        private Integer line;      // 行号
        private String issue;      // 问题描述
        private String suggestion; // 改进建议
    }
}
```

##### ✅ MeterCheckServiceImpl.java - AI实现方案

```java
@Service
@Slf4j
public class MeterCheckServiceImpl implements MeterCheckService {

    @Value("${ai.api.url}")
    private String aiApiUrl;

    @Value("${ai.api.key}")
    private String aiApiKey;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private CipaiService cipaiService;

    @Override
    public MeterCheckResult checkMeter(String content, String cipai) {
        // 1. 参数验证
        if (StrUtil.isBlank(content)) {
            throw new BusinessException("作品内容不能为空");
        }

        // 2. 获取词牌信息(如果有)
        String cipaiPattern = null;
        if (StrUtil.isNotBlank(cipai)) {
            try {
                CipaiVO cipaiVO = cipaiService.getCipaiByName(cipai);
                cipaiPattern = cipaiVO.getPattern();
            } catch (Exception e) {
                log.warn("获取词牌信息失败：{}", cipai);
            }
        }

        // 3. 构造prompt
        String prompt = buildPrompt(content, cipai, cipaiPattern);

        // 4. 调用AI API
        try {
            String aiResponse = callAiApi(prompt);
            return parseAiResponse(aiResponse);
        } catch (Exception e) {
            log.error("AI格律检查失败", e);
            // 降级为基础规则检查
            return basicMeterCheck(content);
        }
    }

    /**
     * 构造AI prompt
     */
    private String buildPrompt(String content, String cipai, String pattern) {
        StringBuilder sb = new StringBuilder();
        sb.append("请你作为一位资深的诗词专家,对以下词作进行格律检查:\n\n");
        sb.append("【作品内容】\n");
        sb.append(content).append("\n\n");

        if (StrUtil.isNotBlank(cipai)) {
            sb.append("【词牌名】").append(cipai).append("\n");
            if (StrUtil.isNotBlank(pattern)) {
                sb.append("【格律要求】").append(pattern).append("\n");
            }
            sb.append("\n");
        }

        sb.append("请从以下几个方面进行分析:\n");
        sb.append("1. 平仄是否符合要求\n");
        sb.append("2. 韵脚是否正确\n");
        sb.append("3. 对仗是否工整(如适用)\n");
        sb.append("4. 字数是否符合词牌要求\n");
        sb.append("5. 意境和用词是否恰当\n\n");

        sb.append("请以JSON格式返回结果,格式如下:\n");
        sb.append("{\n");
        sb.append("  \"passed\": true/false,\n");
        sb.append("  \"score\": 0-100,\n");
        sb.append("  \"analysis\": \"整体分析文字\",\n");
        sb.append("  \"suggestions\": [\n");
        sb.append("    {\"line\": 1, \"issue\": \"问题描述\", \"suggestion\": \"改进建议\"}\n");
        sb.append("  ]\n");
        sb.append("}\n");

        return sb.toString();
    }

    /**
     * 调用AI API(以通义千问为例)
     */
    private String callAiApi(String prompt) {
        // 构建请求
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", "qwen-plus");

        Map<String, Object> input = new HashMap<>();
        input.put("messages", Arrays.asList(
            Map.of("role", "user", "content", prompt)
        ));
        requestBody.put("input", input);

        Map<String, Object> parameters = new HashMap<>();
        parameters.put("result_format", "message");
        requestBody.put("parameters", parameters);

        // 设置请求头
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + aiApiKey);

        // 发送请求
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
        ResponseEntity<String> response = restTemplate.postForEntity(
            aiApiUrl, entity, String.class
        );

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new BusinessException("AI API调用失败");
        }

        // 解析响应
        JSONObject jsonResponse = JSONUtil.parseObj(response.getBody());
        return jsonResponse.getByPath("output.choices[0].message.content", String.class);
    }

    /**
     * 解析AI返回结果
     */
    private MeterCheckResult parseAiResponse(String aiResponse) {
        try {
            // 提取JSON(AI可能返回带前后缀的文本)
            String jsonStr = extractJson(aiResponse);

            JSONObject json = JSONUtil.parseObj(jsonStr);

            MeterCheckResult result = new MeterCheckResult();
            result.setPassed(json.getBool("passed", false));
            result.setScore(json.getInt("score", 0));
            result.setAnalysis(json.getStr("analysis", ""));

            // 解析建议列表
            JSONArray suggestionsArray = json.getJSONArray("suggestions");
            if (suggestionsArray != null) {
                List<MeterCheckResult.MeterSuggestion> suggestions = new ArrayList<>();
                for (int i = 0; i < suggestionsArray.size(); i++) {
                    JSONObject suggestionJson = suggestionsArray.getJSONObject(i);
                    MeterCheckResult.MeterSuggestion suggestion =
                        new MeterCheckResult.MeterSuggestion();
                    suggestion.setLine(suggestionJson.getInt("line", 0));
                    suggestion.setIssue(suggestionJson.getStr("issue", ""));
                    suggestion.setSuggestion(suggestionJson.getStr("suggestion", ""));
                    suggestions.add(suggestion);
                }
                result.setSuggestions(suggestions);
            } else {
                result.setSuggestions(new ArrayList<>());
            }

            return result;

        } catch (Exception e) {
            log.error("解析AI响应失败：{}", aiResponse, e);
            throw new BusinessException("格律检查结果解析失败");
        }
    }

    /**
     * 从文本中提取JSON
     */
    private String extractJson(String text) {
        // 查找第一个 { 和最后一个 }
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');

        if (start >= 0 && end > start) {
            return text.substring(start, end + 1);
        }

        return text;
    }

    /**
     * 基础规则检查(降级方案)
     */
    private MeterCheckResult basicMeterCheck(String content) {
        MeterCheckResult result = new MeterCheckResult();
        result.setSuggestions(new ArrayList<>());

        // 简单的字数和行数检查
        String[] lines = content.split("\n");
        int totalChars = content.replace("\n", "").replace(" ", "").length();

        // 基础评分
        int score = 60;  // 基础分

        // 检查每行字数
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) continue;

            int lineLength = line.length();

            // 检查标点符号使用
            if (line.matches(".*[，。！？、；：].*")) {
                score += 5;
            }
        }

        // 检查总字数(常见词牌字数范围)
        if (totalChars >= 40 && totalChars <= 120) {
            score += 10;
        }

        result.setScore(Math.min(score, 100));
        result.setPassed(score >= 70);
        result.setAnalysis("基础格律检查通过。建议使用AI深度检查以获得更准确的结果。");

        return result;
    }
}
```

##### ✅ 配置文件添加AI配置

```yaml
# application.yml
ai:
  api:
    url: https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation
    key: ${AI_API_KEY}  # 从环境变量读取,避免泄露
```

##### ✅ MeterCheckController.java

```java
@RestController
@RequestMapping("/api/works")
@Slf4j
public class MeterCheckController {

    @Autowired
    private MeterCheckService meterCheckService;

    /**
     * 格律检查(无需登录)
     */
    @PostMapping("/check-meter")
    public Result<MeterCheckResult> checkMeter(@RequestBody @Valid MeterCheckRequest request) {
        MeterCheckResult result = meterCheckService.checkMeter(
            request.getContent(),
            request.getCipai()
        );
        return Result.success(result);
    }
}

// 请求DTO
@Data
class MeterCheckRequest {
    @NotBlank(message = "作品内容不能为空")
    private String content;

    private String cipai;  // 词牌名(可选)
}
```

---

### 🌙 晚上任务（2小时）

#### 5. 点赞和收藏功能（1小时）
**时间:** 19:00 - 20:00

##### ✅ 扩展 LikeService(第4天已实现)

在 WorkController 中添加点赞接口:

```java
@RestController
@RequestMapping("/api/works")
public class WorkController {

    @Autowired
    private LikeService likeService;

    @Autowired
    private CollectionService collectionService;

    // ... 其他方法 ...

    /**
     * 点赞作品
     */
    @PostMapping("/{id}/like")
    public Result<Void> likeWork(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        likeService.like(userId, "work", id);
        return Result.success(null);
    }

    /**
     * 取消点赞
     */
    @DeleteMapping("/{id}/like")
    public Result<Void> unlikeWork(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        likeService.unlike(userId, "work", id);
        return Result.success(null);
    }

    /**
     * 收藏作品
     */
    @PostMapping("/{id}/collect")
    public Result<Void> collectWork(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        collectionService.collect(userId, "work", id);
        return Result.success(null);
    }

    /**
     * 取消收藏
     */
    @DeleteMapping("/{id}/collect")
    public Result<Void> uncollectWork(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        collectionService.uncollect(userId, "work", id);
        return Result.success(null);
    }
}
```

##### ✅ 扩展 CollectionService

```java
public interface CollectionService {
    // 通用收藏方法
    void collect(Long userId, String targetType, Long targetId);
    void uncollect(Long userId, String targetType, Long targetId);
    boolean isCollected(Long userId, String targetType, Long targetId);
}

@Service
public class CollectionServiceImpl implements CollectionService {

    @Autowired
    private CollectionMapper collectionMapper;

    @Autowired
    private PoemMapper poemMapper;

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private WorkMapper workMapper;

    @Override
    @Transactional
    public void collect(Long userId, String targetType, Long targetId) {
        // 1. 验证目标类型
        if (!isValidTargetType(targetType)) {
            throw new BusinessException("不支持的收藏类型");
        }

        // 2. 验证目标是否存在
        validateTargetExists(targetType, targetId);

        // 3. 检查是否已收藏
        if (isCollected(userId, targetType, targetId)) {
            log.info("用户{}已收藏{}#{}", userId, targetType, targetId);
            return;
        }

        // 4. 插入收藏记录
        Collection collection = new Collection();
        collection.setUserId(userId);
        collection.setTargetType(targetType);
        collection.setTargetId(targetId);

        collectionMapper.insert(collection);

        // 5. 触发器会自动更新collect_count
    }

    @Override
    @Transactional
    public void uncollect(Long userId, String targetType, Long targetId) {
        collectionMapper.delete(
            new QueryWrapper<Collection>()
                .eq("user_id", userId)
                .eq("target_type", targetType)
                .eq("target_id", targetId)
        );

        // 触发器会自动更新计数
    }

    @Override
    public boolean isCollected(Long userId, String targetType, Long targetId) {
        return collectionMapper.exists(
            new QueryWrapper<Collection>()
                .eq("user_id", userId)
                .eq("target_type", targetType)
                .eq("target_id", targetId)
        );
    }

    private boolean isValidTargetType(String targetType) {
        return "poem".equals(targetType)
            || "post".equals(targetType)
            || "work".equals(targetType);
    }

    private void validateTargetExists(String targetType, Long targetId) {
        boolean exists = false;

        switch (targetType) {
            case "poem":
                exists = poemMapper.selectById(targetId) != null;
                break;
            case "post":
                Post post = postMapper.selectById(targetId);
                exists = post != null && post.getStatus() == 1;
                break;
            case "work":
                Work work = workMapper.selectById(targetId);
                exists = work != null && "published".equals(work.getStatus());
                break;
        }

        if (!exists) {
            throw new BusinessException("收藏对象不存在");
        }
    }
}
```

---

#### 6. 单元测试（1小时）
**时间:** 20:00 - 21:00

##### ✅ WorkServiceTest.java

```java
@SpringBootTest
@Transactional
public class WorkServiceTest {

    @Autowired
    private WorkService workService;

    @Test
    public void testCreateDraft() {
        // 创建草稿
        CreateWorkRequest request = new CreateWorkRequest();
        request.setTitle("测试作品");
        request.setContent("春江潮水连海平,\n海上明月共潮生。");
        request.setCipai("自由体");
        request.setStatus("draft");

        WorkDetailVO vo = workService.createWork(1L, request);

        assertNotNull(vo);
        assertEquals("draft", vo.getStatus());
        assertNull(vo.getPublishedAt());
    }

    @Test
    public void testPublishWork() {
        // 创建草稿
        CreateWorkRequest request = new CreateWorkRequest();
        request.setTitle("测试作品");
        request.setContent("春江潮水连海平,\n海上明月共潮生。");
        request.setStatus("draft");

        WorkDetailVO draft = workService.createWork(1L, request);

        // 发布草稿
        WorkDetailVO published = workService.publishWork(1L, draft.getId());

        assertEquals("published", published.getStatus());
        assertNotNull(published.getPublishedAt());
    }

    @Test
    public void testDirectPublish() {
        // 直接发布
        CreateWorkRequest request = new CreateWorkRequest();
        request.setTitle("测试作品");
        request.setContent("春江潮水连海平,\n海上明月共潮生。");
        request.setStatus("published");

        WorkDetailVO vo = workService.createWork(1L, request);

        assertEquals("published", vo.getStatus());
        assertNotNull(vo.getPublishedAt());
    }

    @Test
    public void testGetWorkList() {
        PageResult<WorkListVO> result = workService.getWorkList(1L, null, 1, 10);
        assertNotNull(result);
    }
}
```

##### ✅ CipaiServiceTest.java

```java
@SpringBootTest
public class CipaiServiceTest {

    @Autowired
    private CipaiService cipaiService;

    @Test
    public void testGetCipaiList() {
        List<CipaiVO> list = cipaiService.getCipaiList();
        assertNotNull(list);
        assertTrue(list.size() > 0);
    }

    @Test
    public void testSearchCipai() {
        List<CipaiVO> list = cipaiService.searchCipai("水调");
        assertNotNull(list);
        assertTrue(list.stream().anyMatch(c -> c.getName().contains("水调歌头")));
    }
}
```

##### ✅ MeterCheckServiceTest.java

```java
@SpringBootTest
public class MeterCheckServiceTest {

    @Autowired
    private MeterCheckService meterCheckService;

    @Test
    public void testCheckMeter() {
        String content = "明月几时有?把酒问青天。\n" +
                        "不知天上宫阙,今夕是何年。";

        MeterCheckResult result = meterCheckService.checkMeter(content, "水调歌头");

        assertNotNull(result);
        assertNotNull(result.getScore());
        assertTrue(result.getScore() >= 0 && result.getScore() <= 100);
    }
}
```

---

## ✅ 验收标准

### API 测试清单

```bash
# ========== 作品管理 ==========

# 1. 创建草稿
curl -X POST "http://localhost:8080/api/works" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "忆江南",
    "content": "江南好,风景旧曾谙。\n日出江花红胜火,春来江水绿如蓝。\n能不忆江南?",
    "cipai": "忆江南",
    "status": "draft"
  }'
# 期望: 返回作品详情, status=draft

# 2. 直接发布
curl -X POST "http://localhost:8080/api/works" \
  -H "Authorization: Bearer {token}" \
  -d '{
    "title": "水调歌头",
    "content": "明月几时有?把酒问青天...",
    "cipai": "水调歌头",
    "status": "published"
  }'
# 期望: status=published, publishedAt有值

# 3. 发布草稿
curl -X POST "http://localhost:8080/api/works/1/publish" \
  -H "Authorization: Bearer {token}"
# 期望: 草稿变为已发布

# 4. 获取我的作品列表
curl "http://localhost:8080/api/works?status=draft&page=1" \
  -H "Authorization: Bearer {token}"
# 期望: 只返回草稿

# 5. 获取公开作品列表
curl "http://localhost:8080/api/works/public?page=1"
# 期望: 返回所有已发布作品

# 6. 更新作品
curl -X PUT "http://localhost:8080/api/works/1" \
  -H "Authorization: Bearer {token}" \
  -d '{"title":"修改后的标题","content":"修改后的内容","status":"published"}'
# 期望: 更新成功

# 7. 删除作品
curl -X DELETE "http://localhost:8080/api/works/1" \
  -H "Authorization: Bearer {token}"
# 期望: 物理删除成功


# ========== 词牌管理 ==========

# 8. 获取词牌列表
curl "http://localhost:8080/api/cipai"
# 期望: 返回所有词牌

# 9. 搜索词牌
curl "http://localhost:8080/api/cipai/search?q=水调"
# 期望: 返回包含"水调"的词牌

# 10. 获取词牌详情
curl "http://localhost:8080/api/cipai/1"
# 期望: 返回词牌详细信息


# ========== AI格律检查 ==========

# 11. 格律检查
curl -X POST "http://localhost:8080/api/works/check-meter" \
  -H "Content-Type: application/json" \
  -d '{
    "content": "明月几时有?把酒问青天。\n不知天上宫阙,今夕是何年。",
    "cipai": "水调歌头"
  }'
# 期望: 返回格律检查结果


# ========== 点赞和收藏 ==========

# 12. 点赞作品
curl -X POST "http://localhost:8080/api/works/1/like" \
  -H "Authorization: Bearer {token}"
# 期望: 点赞成功

# 13. 收藏作品
curl -X POST "http://localhost:8080/api/works/1/collect" \
  -H "Authorization: Bearer {token}"
# 期望: 收藏成功

# 14. 取消点赞
curl -X DELETE "http://localhost:8080/api/works/1/like" \
  -H "Authorization: Bearer {token}"
# 期望: 取消成功

# 15. 取消收藏
curl -X DELETE "http://localhost:8080/api/works/1/collect" \
  -H "Authorization: Bearer {token}"
# 期望: 取消成功
```

### 数据库验证

```sql
-- 1. 检查作品状态
SELECT id, title, status, published_at FROM work;
-- draft: published_at=NULL
-- published: published_at有值

-- 2. 检查统计字段
SELECT like_count, collect_count, comment_count FROM work WHERE id = 1;
-- 应该准确统计

-- 3. 检查用户作品数
SELECT works_count FROM user_stats WHERE user_id = 1;
-- 只统计published状态的作品

-- 4. 检查词牌数据
SELECT COUNT(*) FROM cipai;
-- 应该有至少5条初始数据

-- 5. 检查收藏记录
SELECT * FROM collection WHERE target_type = 'work';
-- 应该有收藏记录
```

### Redis 验证

```bash
# 1. 检查作品详情缓存
redis-cli GET "work:1"
# 应该返回序列化的WorkDetailVO

# 2. 检查词牌列表缓存
redis-cli GET "cipai:list:all"
# 应该返回词牌列表

# 3. 检查缓存TTL
redis-cli TTL "work:1"
# 应该约为3600秒(1小时)

redis-cli TTL "cipai:list:all"
# 应该约为86400秒(24小时)
```

---

## 📝 重点注意事项

### 1. 草稿与发布的区别 ⚠️

| 特性 | 草稿(draft) | 已发布(published) |
|------|------------|-----------------|
| published_at | NULL | 有值 |
| 更新统计 | ❌ 不更新 | ✅ 更新 |
| 增加经验 | ❌ 不增加 | ✅ +10 exp |
| 公开可见 | ❌ 仅作者 | ✅ 所有人 |
| 删除方式 | 物理删除 | 物理删除 |

### 2. AI格律检查关键点

**方案选择:**
- ✅ **推荐**: 集成AI API(通义千问/文心一言)
- ⚠️ **备选**: 基础规则引擎(降级方案)

**API选择建议:**
```
1. 通义千问(阿里云)
   - 优点: 中文理解好, 诗词专业性强
   - 费用: 按tokens计费, 约0.002元/千tokens

2. 文心一言(百度)
   - 优点: 免费额度多, 响应快
   - 缺点: 需要备案

3. ChatGPT(OpenAI)
   - 优点: 能力最强
   - 缺点: 需要海外服务器, 成本高
```

**重要提醒:**
- API Key 绝不能硬编码, 使用环境变量
- 设置超时时间(建议10秒)
- 实现降级方案(API失败时返回基础检查)
- 限制请求频率(防止恶意刷接口)

### 3. 词牌数据管理

**初始数据:**
- 至少准备10个常用词牌
- 包含格律模式(pattern)字段
- 包含示例作品

**格律模式格式:**
```
平平仄仄平平仄, 仄仄平平仄仄平。
仄仄平平平仄仄, 平平仄仄仄平平。
```

### 4. 性能优化

```java
// 1. 词牌列表长时间缓存(24小时)
redisUtil.set("cipai:list:all", voList, 86400);

// 2. 作品详情短时间缓存(1小时)
redisUtil.set("work:" + workId, vo, 3600);

// 3. 浏览数异步更新
CompletableFuture.runAsync(() ->
    workMapper.incrementViewCount(workId)
);
```

---

## 🔗 延后到第6天的功能

- ⏭️ 作品评论功能(复用第4天的CommentService)
- ⏭️ 作品分享功能(ShareService)
- ⏭️ 作品版本历史
- ⏭️ 标签管理(从第4天延后)
- ⏭️ AI生成建议词句

---

## 💡 完成后的成果

✅ 作品CRUD(草稿+发布)
✅ 草稿发布流程
✅ 词牌管理
✅ AI格律检查(含降级方案)
✅ 作品点赞和收藏
✅ 统计字段自动更新
✅ Redis缓存优化
✅ 完整的单元测试

---

## 🔗 参考文档

- [poem_design.md](./poem_design.md) - 创作模块(2.5节)
- [poem_system_check.md](./poem_system_check.md) - 创作模块测试用例(第4节)
- [day_work_4.md](./day_work_4.md) - 第4天已完成的LikeService和CollectionService