# 第4天:论坛模块开发

## 📋 今日目标

完成论坛模块的帖子发布、评论、点赞功能,确保性能和数据一致性。


## 🎯 核心任务

### 1. 实体类和Mapper（1.5小时）
- [ ] 创建实体类
  - Post.java（帖子表）
  - Comment.java（评论表）
  - LikeRecord.java（点赞记录表）

- [ ] 创建Mapper接口
  - PostMapper.java
  - CommentMapper.java
  - LikeRecordMapper.java

- [ ] 创建DTO和VO类
  - CreatePostRequest.java（创建帖子请求）
  - CreateCommentRequest.java（创建评论请求）
  - PostDetailVO.java（帖子详情返回）
  - PostListVO.java（帖子列表返回）
  - CommentVO.java（评论返回）

### 2. 帖子发布与管理（3.5小时）
- [ ] PostService.java - 帖子服务
  - createPost(Long userId, CreatePostRequest request) - 创建帖子
  - updatePost(Long userId, Long postId, CreatePostRequest request) - 更新帖子
  - deletePost(Long userId, Long postId) - 删除帖子（软删除）
  - getPostById(Long postId) - 获取帖子详情
  - getPostList(PostQueryRequest request) - 获取帖子列表（分页）

- [ ] 实现帖子创建
  - 验证标题不能为空（1-200字符）
  - 验证内容长度（1-10000字符）
  - 验证标签数量（最多5个）
  - 保存帖子信息
  - 触发器自动更新user_stats.posts_count
  - 用户经验值+5
  - 检查成就解锁

- [ ] 实现帖子列表查询
  - 支持分页
  - 支持按类型筛选（discussion/appreciation/creation）
  - 支持按标签筛选
  - 支持排序方式：
    - 最新：按created_at倒序
    - 热门：按like_count倒序
    - 精华：is_pinned=1优先
    - 最新回复：按last_comment_at倒序

- [ ] PostController.java - 帖子接口
  - POST /api/posts - 创建帖子
  - PUT /api/posts/{id} - 更新帖子
  - DELETE /api/posts/{id} - 删除帖子
  - GET /api/posts/{id} - 获取帖子详情
  - GET /api/posts - 获取帖子列表

### 3. 评论功能（3小时）
- [ ] CommentService.java - 评论服务
  - createComment(Long userId, Long postId, CreateCommentRequest request) - 创建评论
  - deleteComment(Long userId, Long commentId) - 删除评论
  - getCommentList(Long postId, int page, int pageSize) - 获取帖子评论列表
  - replyComment(Long userId, Long postId, Long parentCommentId, String content) - 回复评论

- [ ] 实现评论创建
  - 验证内容不能为空
  - 支持一级评论（parent_id=NULL）
  - 支持二级评论（回复一级评论）
  - 支持回复二级评论时parent_id指向一级评论
  - 触发器自动更新post.comment_count
  - 触发器自动更新user_stats.comments_count
  - 触发器自动更新post.last_comment_at
  - 用户经验值+2
  - 发送评论通知给帖子作者

- [ ] 实现评论列表查询
  - 返回两层结构：
    - 一级评论（parent_id=NULL）
    - 每条一级评论下包含二级评论列表
  - 按created_at升序排列
  - 支持分页

- [ ] CommentController.java - 评论接口
  - POST /api/posts/{postId}/comments - 创建评论
  - DELETE /api/comments/{id} - 删除评论
  - GET /api/posts/{postId}/comments - 获取评论列表

### 4. 点赞功能（2小时）
- [ ] LikeService.java - 点赞服务
  - like(Long userId, String targetType, Long targetId) - 点赞
  - unlike(Long userId, String targetType, Long targetId) - 取消点赞
  - isLiked(Long userId, String targetType, Long targetId) - 检查是否已点赞

- [ ] 实现点赞功能
  - targetType支持：post（帖子）、comment（评论）、work（作品）
  - 检查是否已点赞（唯一索引约束）
  - 插入like_record记录
  - 触发器自动更新like_count
  - 发送点赞通知给作者

- [ ] LikeController.java - 点赞接口
  - POST /api/posts/{id}/like - 点赞帖子
  - DELETE /api/posts/{id}/like - 取消点赞帖子
  - POST /api/comments/{id}/like - 点赞评论
  - DELETE /api/comments/{id}/like - 取消点赞评论

### 5. 标签管理（1.5小时）
- [ ] TagService.java - 标签服务
  - getTagsByCategory(String category) - 获取标签列表
  - getHotTags(int limit) - 获取热门标签
  - createTag(String name, String category) - 创建标签

- [ ] 实现功能
  - 标签按分类管理（主题/风格/朝代）
  - 统计标签使用次数
  - 热门标签按use_count排序

- [ ] TagController.java - 标签接口
  - GET /api/tags - 获取标签列表
  - GET /api/tags/hot - 获取热门标签

### 6. 帖子图片上传（1小时）
- [ ] OssService.java - OSS文件服务
  - uploadFile(MultipartFile file, String folder) - 上传文件到OSS
  - deleteFile(String fileUrl) - 删除OSS文件

- [ ] 实现功能
  - 验证文件类型（jpg/png/gif）
  - 验证文件大小（最大5MB）
  - 生成唯一文件名
  - 上传到阿里云OSS
  - 返回文件URL

- [ ] FileController.java - 文件接口
  - POST /api/files/upload - 上传图片

### 🌅 上午任务（4小时）

#### 1. 实体类和 Mapper 检查（1小时）
**时间:** 9:00 - 10:00

##### ✅ 检查 Post 实体类

```java
@Data
@TableName("post")
public class Post {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;          // 作者ID
    private String type;          // 类型: discussion/appreciation/creation
    private String title;         // 标题(1-200字符)

    @TableField(jdbcType = JdbcType.LONGTEXT)
    private String content;       // 内容(1-10000字符)

    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> images;  // 图片URLs(JSON数组)

    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> tags;    // 标签(JSON数组,最多5个)

    private Integer isPinned;     // 是否置顶: 0否/1是
    private Integer status;       // 状态: 0删除/1正常

    // 统计字段
    private Integer likeCount;
    private Integer commentCount;
    private Integer viewCount;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    private LocalDateTime lastCommentAt;  // 最后评论时间
}
```

##### ✅ 检查 Comment 实体类

```java
@Data
@TableName("comment")
public class Comment {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long postId;          // 帖子ID
    private Long userId;          // 评论者ID
    private Long parentId;        // 父评论ID(NULL=一级评论)
    private Long replyToId;       // 回复的评论ID
    private Long replyToUserId;   // 回复的用户ID

    @TableField(jdbcType = JdbcType.TEXT)
    private String content;       // 评论内容

    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> images;  // 评论图片

    private Integer likeCount;
    private Integer status;       // 0删除/1正常

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
```

##### ✅ 检查 LikeRecord 实体类

```java
@Data
@TableName("like_record")
public class LikeRecord {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private String targetType;    // post/comment/work
    private Long targetId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
```

##### ✅ 创建 Mapper 接口

```java
@Mapper
public interface PostMapper extends BaseMapper<Post> {
    // 自定义SQL(如果需要)
    void incrementViewCount(@Param("postId") Long postId);
}

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
    // 查询帖子的所有评论(用于构建两层结构)
    List<CommentWithUser> selectByPostId(@Param("postId") Long postId);
}

@Mapper
public interface LikeRecordMapper extends BaseMapper<LikeRecord> {
}
```

##### ✅ 创建 DTO 类

```java
// 创建帖子请求
@Data
public class CreatePostRequest {
    @NotBlank(message = "标题不能为空")
    @Length(min = 1, max = 200, message = "标题长度1-200字符")
    private String title;

    @NotBlank(message = "内容不能为空")
    @Length(min = 1, max = 10000, message = "内容长度1-10000字符")
    private String content;

    @NotBlank(message = "类型不能为空")
    @Pattern(regexp = "discussion|appreciation|creation", message = "类型只能是discussion/appreciation/creation")
    private String type;

    @Size(max = 5, message = "标签最多5个")
    private List<String> tags;

    @Size(max = 9, message = "图片最多9张")
    private List<String> images;
}

// 帖子查询请求
@Data
public class PostQueryRequest extends PageRequest {
    private String type;          // 类型筛选
    private String tag;           // 标签筛选
    private String sort;          // 排序: latest/hot/pinned
}

// 创建评论请求
@Data
public class CreateCommentRequest {
    @NotBlank(message = "评论内容不能为空")
    @Length(min = 1, max = 1000, message = "评论长度1-1000字符")
    private String content;

    private Long parentId;        // 回复的父评论ID(可选)
    private Long replyToId;       // 回复的具体评论ID(可选)

    @Size(max = 3, message = "评论图片最多3张")
    private List<String> images;
}
```

---

#### 2. 帖子发布与管理（3小时）
**时间:** 10:00 - 13:00

##### ✅ PostService.java - 服务接口

```java
public interface PostService {
    /**
     * 创建帖子
     */
    PostDetailVO createPost(Long userId, CreatePostRequest request);

    /**
     * 更新帖子
     */
    PostDetailVO updatePost(Long userId, Long postId, CreatePostRequest request);

    /**
     * 删除帖子(软删除)
     */
    void deletePost(Long userId, Long postId);

    /**
     * 获取帖子详情
     */
    PostDetailVO getPostById(Long postId);

    /**
     * 获取帖子列表
     */
    PageResult<PostListVO> getPostList(PostQueryRequest request);

    /**
     * 增加浏览数
     */
    void increaseViewCount(Long postId);
}
```

##### ✅ PostServiceImpl.java - 核心实现

```java
@Service
@Slf4j
public class PostServiceImpl implements PostService {

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserStatsMapper userStatsMapper;

    @Autowired
    private LikeRecordMapper likeRecordMapper;

    @Autowired
    private LevelService levelService;

    @Autowired
    private RedisUtil redisUtil;

    @Override
    @Transactional
    public PostDetailVO createPost(Long userId, CreatePostRequest request) {
        // 1. 创建帖子对象
        Post post = new Post();
        post.setUserId(userId);
        post.setType(request.getType());
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setTags(request.getTags());
        post.setImages(request.getImages());
        post.setStatus(1);
        post.setIsPinned(0);
        post.setLikeCount(0);
        post.setCommentCount(0);
        post.setViewCount(0);

        // 2. 保存到数据库
        postMapper.insert(post);

        // 3. 更新用户统计(触发器已处理,这里用于确保一致性)
        userStatsMapper.incrementPostsCount(userId);

        // 4. 增加经验值
        levelService.addExp(userId, 5, "发布帖子");

        // 5. 异步检查成就
        CompletableFuture.runAsync(() -> {
            int postsCount = userStatsMapper.getPostsCount(userId);
            achievementService.checkAndUnlock(userId, "post_count", postsCount);
        });

        // 6. 返回详情
        return getPostById(post.getId());
    }

    @Override
    @Transactional
    public PostDetailVO updatePost(Long userId, Long postId, CreatePostRequest request) {
        // 1. 查询帖子
        Post post = postMapper.selectById(postId);
        if (post == null || post.getStatus() == 0) {
            throw new BusinessException("帖子不存在");
        }

        // 2. 权限验证
        if (!post.getUserId().equals(userId)) {
            throw new BusinessException("只能编辑自己的帖子");
        }

        // 3. 更新字段
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setType(request.getType());
        post.setTags(request.getTags());
        post.setImages(request.getImages());

        postMapper.updateById(post);

        // 4. 清除缓存
        redisUtil.delete("post:" + postId);

        return getPostById(postId);
    }

    @Override
    @Transactional
    public void deletePost(Long userId, Long postId) {
        // 1. 查询帖子
        Post post = postMapper.selectById(postId);
        if (post == null || post.getStatus() == 0) {
            throw new BusinessException("帖子不存在");
        }

        // 2. 权限验证
        if (!post.getUserId().equals(userId)) {
            throw new BusinessException("只能删除自己的帖子");
        }

        // 3. 软删除
        post.setStatus(0);
        postMapper.updateById(post);

        // 4. 更新用户统计
        userStatsMapper.decrementPostsCount(userId);

        // 5. 清除缓存
        redisUtil.delete("post:" + postId);

        log.info("用户{}删除帖子{}", userId, postId);
    }

    @Override
    public PostDetailVO getPostById(Long postId) {
        // 1. 尝试从缓存获取
        String cacheKey = "post:" + postId;
        PostDetailVO cached = (PostDetailVO) redisUtil.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        // 2. 查询数据库
        Post post = postMapper.selectById(postId);
        if (post == null || post.getStatus() == 0) {
            throw new BusinessException("帖子不存在");
        }

        // 3. 查询作者信息
        User author = userMapper.selectById(post.getUserId());

        // 4. 异步增加浏览数
        CompletableFuture.runAsync(() -> increaseViewCount(postId));

        // 5. 转换为VO
        PostDetailVO vo = convertToDetailVO(post, author);

        // 6. 查询当前用户的点赞状态
        Long userId = UserContext.getUserId();
        if (userId != null) {
            boolean isLiked = likeRecordMapper.exists(
                new QueryWrapper<LikeRecord>()
                    .eq("user_id", userId)
                    .eq("target_type", "post")
                    .eq("target_id", postId)
            );
            vo.setLiked(isLiked);
        }

        // 7. 缓存1小时
        redisUtil.set(cacheKey, vo, 3600);

        return vo;
    }

    @Override
    public PageResult<PostListVO> getPostList(PostQueryRequest request) {
        // 1. 构建查询条件
        QueryWrapper<Post> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1);  // 只查询正常状态

        // 类型筛选
        if (StrUtil.isNotBlank(request.getType())) {
            wrapper.eq("type", request.getType());
        }

        // 标签筛选(JSON数组查询)
        if (StrUtil.isNotBlank(request.getTag())) {
            wrapper.apply("JSON_CONTAINS(tags, {0})",
                String.format("\"%s\"", request.getTag()));
        }

        // 2. 排序
        String sort = StrUtil.isNotBlank(request.getSort()) ? request.getSort() : "latest";
        switch (sort) {
            case "pinned":  // 精华: 置顶优先
                wrapper.orderByDesc("is_pinned", "created_at");
                break;
            case "hot":     // 热门: 综合热度
                wrapper.orderByDesc("(like_count * 2 + comment_count * 3 + view_count * 0.1)");
                break;
            case "latest":  // 最新
            default:
                wrapper.orderByDesc("created_at");
                break;
        }

        // 3. 分页查询
        Page<Post> page = new Page<>(request.getPage(), request.getPageSize());
        Page<Post> result = postMapper.selectPage(page, wrapper);

        // 4. 批量查询作者信息
        List<Long> userIds = result.getRecords().stream()
            .map(Post::getUserId)
            .distinct()
            .collect(Collectors.toList());

        Map<Long, User> userMap = new HashMap<>();
        if (!userIds.isEmpty()) {
            List<User> users = userMapper.selectBatchIds(userIds);
            userMap = users.stream()
                .collect(Collectors.toMap(User::getId, u -> u));
        }

        // 5. 转换为VO
        Map<Long, User> finalUserMap = userMap;
        List<PostListVO> voList = result.getRecords().stream()
            .map(post -> convertToListVO(post, finalUserMap.get(post.getUserId())))
            .collect(Collectors.toList());

        return PageResult.of(voList, result.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    @Async
    public void increaseViewCount(Long postId) {
        postMapper.incrementViewCount(postId);
    }

    // ========== 私有方法 ==========

    private PostDetailVO convertToDetailVO(Post post, User author) {
        PostDetailVO vo = new PostDetailVO();
        BeanUtils.copyProperties(post, vo);

        // 作者信息
        vo.setAuthor(new AuthorVO(
            author.getId(),
            author.getUsername(),
            author.getAvatar(),
            author.getLevel()
        ));

        return vo;
    }

    private PostListVO convertToListVO(Post post, User author) {
        PostListVO vo = new PostListVO();
        BeanUtils.copyProperties(post, vo);

        // 作者信息
        if (author != null) {
            vo.setAuthor(new AuthorVO(
                author.getId(),
                author.getUsername(),
                author.getAvatar(),
                author.getLevel()
            ));
        }

        // 截取内容(列表只显示前100字)
        if (StrUtil.isNotBlank(vo.getContent()) && vo.getContent().length() > 100) {
            vo.setContent(vo.getContent().substring(0, 100) + "...");
        }

        return vo;
    }
}
```

##### ✅ PostController.java - 接口层

```java
@RestController
@RequestMapping("/api/posts")
@Slf4j
public class PostController {

    @Autowired
    private PostService postService;

    /**
     * 创建帖子
     */
    @PostMapping
    public Result<PostDetailVO> createPost(@RequestBody @Valid CreatePostRequest request) {
        Long userId = UserContext.getUserId();
        PostDetailVO vo = postService.createPost(userId, request);
        return Result.success(vo);
    }

    /**
     * 更新帖子
     */
    @PutMapping("/{id}")
    public Result<PostDetailVO> updatePost(
            @PathVariable Long id,
            @RequestBody @Valid CreatePostRequest request) {
        Long userId = UserContext.getUserId();
        PostDetailVO vo = postService.updatePost(userId, id, request);
        return Result.success(vo);
    }

    /**
     * 删除帖子
     */
    @DeleteMapping("/{id}")
    public Result<Void> deletePost(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        postService.deletePost(userId, id);
        return Result.success(null);
    }

    /**
     * 获取帖子详情
     */
    @GetMapping("/{id}")
    public Result<PostDetailVO> getPostById(@PathVariable Long id) {
        PostDetailVO vo = postService.getPostById(id);
        return Result.success(vo);
    }

    /**
     * 获取帖子列表
     */
    @GetMapping
    public Result<PageResult<PostListVO>> getPostList(@Valid PostQueryRequest request) {
        PageResult<PostListVO> result = postService.getPostList(request);
        return Result.success(result);
    }
}
```

---

### 🌆 下午任务（4小时）

#### 3. 评论功能（4小时）⚠️ 重点
**时间:** 14:00 - 18:00

##### ✅ CommentService.java - 服务接口

```java
public interface CommentService {
    /**
     * 创建评论
     */
    CommentVO createComment(Long userId, Long postId, CreateCommentRequest request);

    /**
     * 删除评论(软删除+级联)
     */
    void deleteComment(Long userId, Long commentId);

    /**
     * 获取帖子的评论列表(两层结构)
     */
    CommentListResult getCommentList(Long postId, Integer page, Integer pageSize);
}
```

##### ✅ CommentServiceImpl.java - 核心实现(含性能优化)

```java
@Service
@Slf4j
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserStatsMapper userStatsMapper;

    @Autowired
    private LevelService levelService;

    @Autowired
    private NotificationService notificationService;

    @Override
    @Transactional
    public CommentVO createComment(Long userId, Long postId, CreateCommentRequest request) {
        // 1. 验证帖子存在
        Post post = postMapper.selectById(postId);
        if (post == null || post.getStatus() == 0) {
            throw new BusinessException("帖子不存在");
        }

        // 2. 处理父评论逻辑
        Long parentId = null;
        Long replyToId = request.getParentId();
        Long replyToUserId = null;

        if (replyToId != null) {
            Comment replyToComment = commentMapper.selectById(replyToId);
            if (replyToComment == null || replyToComment.getStatus() == 0) {
                throw new BusinessException("回复的评论不存在");
            }

            // 如果回复的是二级评论,parent_id指向一级评论
            if (replyToComment.getParentId() != null) {
                parentId = replyToComment.getParentId();
            } else {
                // 回复的是一级评论
                parentId = replyToId;
            }

            replyToUserId = replyToComment.getUserId();
        }

        // 3. 创建评论
        Comment comment = new Comment();
        comment.setPostId(postId);
        comment.setUserId(userId);
        comment.setParentId(parentId);
        comment.setReplyToId(replyToId);
        comment.setReplyToUserId(replyToUserId);
        comment.setContent(request.getContent());
        comment.setImages(request.getImages());
        comment.setStatus(1);
        comment.setLikeCount(0);

        commentMapper.insert(comment);

        // 4. 更新帖子统计(触发器已处理comment_count)
        postMapper.updateLastCommentAt(postId, LocalDateTime.now());

        // 5. 更新用户统计
        userStatsMapper.incrementCommentsCount(userId);

        // 6. 增加经验值
        levelService.addExp(userId, 2, "发表评论");

        // 7. 异步发送通知
        CompletableFuture.runAsync(() -> {
            // 通知帖子作者
            if (!userId.equals(post.getUserId())) {
                notificationService.sendCommentNotification(
                    post.getUserId(), userId, postId, comment.getId()
                );
            }

            // 通知被回复的用户
            if (replyToUserId != null && !userId.equals(replyToUserId)) {
                notificationService.sendReplyNotification(
                    replyToUserId, userId, postId, comment.getId()
                );
            }
        });

        // 8. 返回评论VO
        User user = userMapper.selectById(userId);
        return convertToVO(comment, user, null);
    }

    @Override
    @Transactional
    public void deleteComment(Long userId, Long commentId) {
        // 1. 查询评论
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null || comment.getStatus() == 0) {
            throw new BusinessException("评论不存在");
        }

        // 2. 权限验证
        if (!comment.getUserId().equals(userId)) {
            throw new BusinessException("只能删除自己的评论");
        }

        // 3. 软删除评论
        comment.setStatus(0);
        commentMapper.updateById(comment);

        // 4. 级联软删除子评论(如果是一级评论)
        if (comment.getParentId() == null) {
            commentMapper.update(null,
                new UpdateWrapper<Comment>()
                    .eq("parent_id", commentId)
                    .set("status", 0)
            );
        }

        // 5. 更新统计(触发器会自动处理)
        // 但需要手动减去被级联删除的评论数
        int deletedCount = 1;  // 当前评论
        if (comment.getParentId() == null) {
            // 统计被级联删除的子评论数
            deletedCount += commentMapper.selectCount(
                new QueryWrapper<Comment>()
                    .eq("parent_id", commentId)
                    .eq("status", 1)  // 之前的状态
            );
        }

        postMapper.decrementCommentCount(comment.getPostId(), deletedCount);
        userStatsMapper.decrementCommentsCount(userId);

        log.info("用户{}删除评论{},级联删除{}条", userId, commentId, deletedCount - 1);
    }

    @Override
    public CommentListResult getCommentList(Long postId, Integer page, Integer pageSize) {
        // ========== 性能优化: 一次查询+内存组装 ==========

        // 1. 一次性查询该帖子的所有评论(含作者信息)
        List<CommentWithUser> allComments = commentMapper.selectCommentsByPostId(postId);

        if (allComments.isEmpty()) {
            return new CommentListResult(Collections.emptyList(), 0);
        }

        // 2. 分离一级和二级评论
        List<CommentWithUser> level1Comments = new ArrayList<>();
        Map<Long, List<CommentWithUser>> level2Map = new HashMap<>();

        for (CommentWithUser comment : allComments) {
            if (comment.getParentId() == null) {
                // 一级评论
                level1Comments.add(comment);
                level2Map.put(comment.getId(), new ArrayList<>());
            } else {
                // 二级评论,加入对应一级评论的列表
                level2Map.computeIfAbsent(comment.getParentId(), k -> new ArrayList<>())
                    .add(comment);
            }
        }

        // 3. 分页一级评论
        int start = (page - 1) * pageSize;
        int end = Math.min(start + pageSize, level1Comments.size());
        List<CommentWithUser> pagedLevel1 = level1Comments.subList(start, end);

        // 4. 组装两层结构
        Long currentUserId = UserContext.getUserId();
        List<CommentVO> result = new ArrayList<>();

        for (CommentWithUser level1 : pagedLevel1) {
            // 一级评论VO
            CommentVO vo = convertToVO(level1);

            // 查询当前用户的点赞状态
            if (currentUserId != null) {
                vo.setLiked(isLiked(currentUserId, "comment", level1.getId()));
            }

            // 添加二级评论(replies)
            List<CommentWithUser> replies = level2Map.get(level1.getId());
            if (replies != null && !replies.isEmpty()) {
                List<CommentVO> replyVOs = replies.stream()
                    .map(reply -> {
                        CommentVO replyVO = convertToVO(reply);

                        // 设置replyTo信息
                        if (reply.getReplyToId() != null) {
                            replyVO.setReplyTo(new ReplyToVO(
                                reply.getReplyToId(),
                                reply.getReplyToUsername()
                            ));
                        }

                        // 点赞状态
                        if (currentUserId != null) {
                            replyVO.setLiked(isLiked(currentUserId, "comment", reply.getId()));
                        }

                        return replyVO;
                    })
                    .collect(Collectors.toList());

                vo.setReplies(replyVOs);
            }

            result.add(vo);
        }

        return new CommentListResult(result, level1Comments.size());
    }

    // ========== 私有方法 ==========

    private CommentVO convertToVO(CommentWithUser comment) {
        CommentVO vo = new CommentVO();
        BeanUtils.copyProperties(comment, vo);

        // 作者信息
        vo.setAuthor(new AuthorVO(
            comment.getUserId(),
            comment.getUsername(),
            comment.getAvatar(),
            comment.getLevel()
        ));

        vo.setReplies(new ArrayList<>());

        return vo;
    }

    private boolean isLiked(Long userId, String targetType, Long targetId) {
        return likeRecordMapper.exists(
            new QueryWrapper<LikeRecord>()
                .eq("user_id", userId)
                .eq("target_type", targetType)
                .eq("target_id", targetId)
        );
    }
}
```

##### ✅ CommentMapper.xml - 自定义查询

```xml
<select id="selectCommentsByPostId" resultMap="CommentWithUserMap">
    SELECT
        c.*,
        u.username,
        u.avatar,
        u.level,
        ru.username as reply_to_username
    FROM comment c
    LEFT JOIN user u ON c.user_id = u.id
    LEFT JOIN user ru ON c.reply_to_user_id = ru.id
    WHERE c.post_id = #{postId}
      AND c.status = 1
    ORDER BY
        CASE WHEN c.parent_id IS NULL THEN c.id ELSE c.parent_id END ASC,
        c.parent_id ASC,
        c.created_at ASC
</select>
```

##### ✅ CommentController.java - 接口层

```java
@RestController
@RequestMapping("/api")
@Slf4j
public class CommentController {

    @Autowired
    private CommentService commentService;

    /**
     * 创建评论
     */
    @PostMapping("/posts/{postId}/comments")
    public Result<CommentVO> createComment(
            @PathVariable Long postId,
            @RequestBody @Valid CreateCommentRequest request) {
        Long userId = UserContext.getUserId();
        CommentVO vo = commentService.createComment(userId, postId, request);
        return Result.success(vo);
    }

    /**
     * 删除评论
     */
    @DeleteMapping("/comments/{id}")
    public Result<Void> deleteComment(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        commentService.deleteComment(userId, id);
        return Result.success(null);
    }

    /**
     * 获取帖子的评论列表
     */
    @GetMapping("/posts/{postId}/comments")
    public Result<CommentListResult> getCommentList(
            @PathVariable Long postId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        CommentListResult result = commentService.getCommentList(postId, page, pageSize);
        return Result.success(result);
    }
}
```

---

### 🌙 晚上任务（2小时）

#### 4. 点赞功能（1.5小时）
**时间:** 19:00 - 20:30

##### ✅ LikeService.java - 服务接口

```java
public interface LikeService {
    /**
     * 点赞(幂等操作)
     */
    void like(Long userId, String targetType, Long targetId);

    /**
     * 取消点赞
     */
    void unlike(Long userId, String targetType, Long targetId);

    /**
     * 检查是否已点赞
     */
    boolean isLiked(Long userId, String targetType, Long targetId);
}
```

##### ✅ LikeServiceImpl.java - 实现(含幂等性处理)

```java
@Service
@Slf4j
public class LikeServiceImpl implements LikeService {

    @Autowired
    private LikeRecordMapper likeRecordMapper;

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private WorkMapper workMapper;

    @Autowired
    private NotificationService notificationService;

    @Override
    @Transactional
    public void like(Long userId, String targetType, Long targetId) {
        // 1. 验证targetType
        if (!isValidTargetType(targetType)) {
            throw new BusinessException("不支持的点赞类型");
        }

        // 2. 验证目标是否存在
        validateTargetExists(targetType, targetId);

        // 3. 幂等性处理: 检查是否已点赞
        if (isLiked(userId, targetType, targetId)) {
            log.info("用户{}已点赞{}#{}", userId, targetType, targetId);
            return;  // 直接返回,不抛异常
        }

        try {
            // 4. 插入点赞记录
            LikeRecord record = new LikeRecord();
            record.setUserId(userId);
            record.setTargetType(targetType);
            record.setTargetId(targetId);

            likeRecordMapper.insert(record);

            // 5. 更新like_count(触发器已处理,这里做兜底)
            incrementLikeCount(targetType, targetId);

            // 6. 异步发送通知
            CompletableFuture.runAsync(() -> {
                Long targetUserId = getTargetUserId(targetType, targetId);
                if (targetUserId != null && !userId.equals(targetUserId)) {
                    notificationService.sendLikeNotification(
                        targetUserId, userId, targetType, targetId
                    );
                }
            });

        } catch (DuplicateKeyException e) {
            // 唯一索引冲突,说明已点赞(并发情况)
            log.info("并发点赞: 用户{}已点赞{}#{}", userId, targetType, targetId);
        }
    }

    @Override
    @Transactional
    public void unlike(Long userId, String targetType, Long targetId) {
        // 1. 删除点赞记录
        int deleted = likeRecordMapper.delete(
            new QueryWrapper<LikeRecord>()
                .eq("user_id", userId)
                .eq("target_type", targetType)
                .eq("target_id", targetId)
        );

        if (deleted == 0) {
            log.info("用户{}未点赞{}#{}, 无需取消", userId, targetType, targetId);
            return;
        }

        // 2. 更新like_count
        decrementLikeCount(targetType, targetId);
    }

    @Override
    public boolean isLiked(Long userId, String targetType, Long targetId) {
        return likeRecordMapper.exists(
            new QueryWrapper<LikeRecord>()
                .eq("user_id", userId)
                .eq("target_type", targetType)
                .eq("target_id", targetId)
        );
    }

    // ========== 私有方法 ==========

    private boolean isValidTargetType(String targetType) {
        return "post".equals(targetType)
            || "comment".equals(targetType)
            || "work".equals(targetType);
    }

    private void validateTargetExists(String targetType, Long targetId) {
        boolean exists = false;

        switch (targetType) {
            case "post":
                Post post = postMapper.selectById(targetId);
                exists = post != null && post.getStatus() == 1;
                break;
            case "comment":
                Comment comment = commentMapper.selectById(targetId);
                exists = comment != null && comment.getStatus() == 1;
                break;
            case "work":
                Work work = workMapper.selectById(targetId);
                exists = work != null && work.getStatus() == 1;
                break;
        }

        if (!exists) {
            throw new BusinessException("点赞对象不存在");
        }
    }

    private void incrementLikeCount(String targetType, Long targetId) {
        switch (targetType) {
            case "post":
                postMapper.incrementLikeCount(targetId);
                break;
            case "comment":
                commentMapper.incrementLikeCount(targetId);
                break;
            case "work":
                workMapper.incrementLikeCount(targetId);
                break;
        }
    }

    private void decrementLikeCount(String targetType, Long targetId) {
        switch (targetType) {
            case "post":
                postMapper.decrementLikeCount(targetId);
                break;
            case "comment":
                commentMapper.decrementLikeCount(targetId);
                break;
            case "work":
                workMapper.decrementLikeCount(targetId);
                break;
        }
    }

    private Long getTargetUserId(String targetType, Long targetId) {
        switch (targetType) {
            case "post":
                Post post = postMapper.selectById(targetId);
                return post != null ? post.getUserId() : null;
            case "comment":
                Comment comment = commentMapper.selectById(targetId);
                return comment != null ? comment.getUserId() : null;
            case "work":
                Work work = workMapper.selectById(targetId);
                return work != null ? work.getUserId() : null;
            default:
                return null;
        }
    }
}
```

##### ✅ LikeController.java - 接口层

```java
@RestController
@RequestMapping("/api")
@Slf4j
public class LikeController {

    @Autowired
    private LikeService likeService;

    // ========== 帖子点赞 ==========

    @PostMapping("/posts/{id}/like")
    public Result<Void> likePost(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        likeService.like(userId, "post", id);
        return Result.success(null);
    }

    @DeleteMapping("/posts/{id}/like")
    public Result<Void> unlikePost(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        likeService.unlike(userId, "post", id);
        return Result.success(null);
    }

    // ========== 评论点赞 ==========

    @PostMapping("/comments/{id}/like")
    public Result<Void> likeComment(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        likeService.like(userId, "comment", id);
        return Result.success(null);
    }

    @DeleteMapping("/comments/{id}/like")
    public Result<Void> unlikeComment(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        likeService.unlike(userId, "comment", id);
        return Result.success(null);
    }
}
```

---

#### 5. 单元测试与接口测试（0.5小时）
**时间:** 20:30 - 21:00

##### ✅ PostServiceTest.java

```java
@SpringBootTest
@Transactional
public class PostServiceTest {

    @Autowired
    private PostService postService;

    @Test
    public void testCreatePost() {
        CreatePostRequest request = new CreatePostRequest();
        request.setTitle("测试帖子");
        request.setContent("这是一个测试帖子的内容");
        request.setType("discussion");

        PostDetailVO vo = postService.createPost(1L, request);

        assertNotNull(vo);
        assertEquals("测试帖子", vo.getTitle());
    }

    @Test
    public void testGetPostList() {
        PostQueryRequest request = new PostQueryRequest();
        request.setPage(1);
        request.setPageSize(10);
        request.setSort("latest");

        PageResult<PostListVO> result = postService.getPostList(request);

        assertNotNull(result);
        assertTrue(result.getTotal() >= 0);
    }
}
```

##### ✅ CommentServiceTest.java

```java
@SpringBootTest
@Transactional
public class CommentServiceTest {

    @Autowired
    private CommentService commentService;

    @Test
    public void testCreateComment() {
        CreateCommentRequest request = new CreateCommentRequest();
        request.setContent("测试评论");

        CommentVO vo = commentService.createComment(1L, 1L, request);

        assertNotNull(vo);
        assertEquals("测试评论", vo.getContent());
    }

    @Test
    public void testReplyComment() {
        // 创建一级评论
        CreateCommentRequest request1 = new CreateCommentRequest();
        request1.setContent("一级评论");
        CommentVO comment1 = commentService.createComment(1L, 1L, request1);

        // 回复一级评论
        CreateCommentRequest request2 = new CreateCommentRequest();
        request2.setContent("二级评论");
        request2.setParentId(comment1.getId());
        CommentVO comment2 = commentService.createComment(2L, 1L, request2);

        assertNotNull(comment2);
        assertEquals(comment1.getId(), comment2.getParentId());
    }

    @Test
    public void testGetCommentList() {
        CommentListResult result = commentService.getCommentList(1L, 1, 20);
        assertNotNull(result);
    }
}
```

##### ✅ LikeServiceTest.java

```java
@SpringBootTest
@Transactional
public class LikeServiceTest {

    @Autowired
    private LikeService likeService;

    @Test
    public void testLikeAndUnlike() {
        Long userId = 1L;
        Long postId = 1L;

        // 点赞
        likeService.like(userId, "post", postId);
        assertTrue(likeService.isLiked(userId, "post", postId));

        // 重复点赞(幂等性)
        likeService.like(userId, "post", postId);
        assertTrue(likeService.isLiked(userId, "post", postId));

        // 取消点赞
        likeService.unlike(userId, "post", postId);
        assertFalse(likeService.isLiked(userId, "post", postId));
    }
}
```

---

## ✅ 验收标准

### API 测试清单

```bash
# ========== 帖子功能 ==========

# 1. 创建帖子
curl -X POST "http://localhost:8080/api/posts" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer {token}" \
  -d '{
    "title": "如何理解李白的浪漫主义",
    "content": "今天读《将进酒》有感...",
    "type": "discussion",
    "tags": ["李白", "讨论"]
  }'
# 期望: 返回帖子详情, id>0

# 2. 获取帖子列表
curl "http://localhost:8080/api/posts?page=1&pageSize=10&sort=latest"
# 期望: 返回帖子列表

# 3. 按类型筛选
curl "http://localhost:8080/api/posts?type=discussion&page=1"
# 期望: 只返回discussion类型

# 4. 热门排序
curl "http://localhost:8080/api/posts?sort=hot&page=1"
# 期望: 按热度倒序

# 5. 获取帖子详情
curl "http://localhost:8080/api/posts/1"
# 期望: 返回完整信息

# 6. 更新帖子
curl -X PUT "http://localhost:8080/api/posts/1" \
  -H "Authorization: Bearer {token}" \
  -d '{"title":"修改后的标题","content":"修改后的内容","type":"discussion"}'
# 期望: 更新成功

# 7. 删除帖子
curl -X DELETE "http://localhost:8080/api/posts/1" \
  -H "Authorization: Bearer {token}"
# 期望: 删除成功


# ========== 评论功能 ==========

# 8. 创建一级评论
curl -X POST "http://localhost:8080/api/posts/1/comments" \
  -H "Authorization: Bearer {token}" \
  -d '{"content":"写得真好！"}'
# 期望: 返回评论详情

# 9. 回复一级评论(创建二级评论)
curl -X POST "http://localhost:8080/api/posts/1/comments" \
  -H "Authorization: Bearer {token}" \
  -d '{"content":"我也这么觉得","parentId":1}'
# 期望: parentId=1

# 10. 获取评论列表(验证两层结构)
curl "http://localhost:8080/api/posts/1/comments?page=1&pageSize=20"
# 期望: 一级评论包含replies数组

# 11. 删除评论
curl -X DELETE "http://localhost:8080/api/comments/1" \
  -H "Authorization: Bearer {token}"
# 期望: 删除成功


# ========== 点赞功能 ==========

# 12. 点赞帖子
curl -X POST "http://localhost:8080/api/posts/1/like" \
  -H "Authorization: Bearer {token}"
# 期望: 点赞成功

# 13. 重复点赞(幂等性测试)
curl -X POST "http://localhost:8080/api/posts/1/like" \
  -H "Authorization: Bearer {token}"
# 期望: 仍返回成功, 不报错

# 14. 取消点赞
curl -X DELETE "http://localhost:8080/api/posts/1/like" \
  -H "Authorization: Bearer {token}"
# 期望: 取消成功

# 15. 点赞评论
curl -X POST "http://localhost:8080/api/comments/1/like" \
  -H "Authorization: Bearer {token}"
# 期望: 点赞成功
```

### 数据库验证

```sql
-- 1. 检查帖子状态
SELECT id, title, status FROM post WHERE id = 1;
-- status=1为正常, 0为已删除

-- 2. 检查统计字段
SELECT like_count, comment_count, view_count FROM post WHERE id = 1;
-- 应该准确统计

-- 3. 检查评论两层结构
SELECT id, parent_id, reply_to_id FROM comment WHERE post_id = 1;
-- 一级评论: parent_id=NULL
-- 二级评论: parent_id=一级评论ID

-- 4. 检查软删除级联
-- 删除一级评论后
SELECT COUNT(*) FROM comment WHERE parent_id = 1 AND status = 0;
-- 子评论应该被级联软删除

-- 5. 检查点赞记录
SELECT * FROM like_record WHERE user_id = 1 AND target_type = 'post';
-- 应该有点赞记录

-- 6. 检查用户统计
SELECT posts_count, comments_count FROM user_stats WHERE user_id = 1;
-- 应该正确统计
```

### Redis 验证

```bash
# 检查帖子详情缓存
redis-cli GET "post:1"
# 应该返回序列化的PostDetailVO

# 检查缓存TTL
redis-cli TTL "post:1"
# 应该约为3600秒(1小时)
```

---

## 📝 重点注意事项

### 1. 评论逻辑关键点 ⚠️

```
一级评论: parent_id = NULL
回复一级评论: parent_id = 一级评论ID
回复二级评论: parent_id = 该二级评论的parent_id(仍指向一级评论)
```

### 2. 软删除级联处理

```java
// 删除一级评论时, 必须级联删除所有子评论
if (comment.getParentId() == null) {
    commentMapper.update(null,
        new UpdateWrapper<Comment>()
            .eq("parent_id", commentId)
            .set("status", 0)
    );
}
```

### 3. 点赞幂等性

```java
// 方法1: 先查询再插入
if (!isLiked()) {
    insert();
}

// 方法2: 捕获DuplicateKeyException(推荐)
try {
    insert();
} catch (DuplicateKeyException e) {
    log.info("已点赞");
}
```

### 4. 性能优化要点

- **评论列表**: 一次查询+内存组装, 避免N+1
- **帖子详情**: Redis缓存1小时
- **浏览数更新**: 异步执行, 不阻塞请求
- **批量查询**: 用户信息用 `selectBatchIds`

---

## 💡 完成后的成果

✅ 帖子CRUD(创建、查询、更新、删除)
✅ 帖子列表(分页、筛选、排序)
✅ 评论两层结构(一级+二级)
✅ 评论软删除级联
✅ 点赞功能(幂等性)
✅ 统计字段自动更新(触发器+Service)
✅ Redis缓存优化
✅ 异步通知(简化版)
✅ 完整的单元测试

---

## 🔗 参考文档

- [poem_design.md](./poem_design.md) - 论坛模块(2.3节)
- [poem_system_check.md](./poem_system_check.md) - 论坛模块测试用例(第3节)
- [day_work_3.md](./day_work_3.md) - 第3天已完成的OssService