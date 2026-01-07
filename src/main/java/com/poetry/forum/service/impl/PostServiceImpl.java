package com.poetry.forum.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poetry.forum.dto.request.CreatePostRequest;
import com.poetry.forum.dto.request.PostQueryRequest;
import com.poetry.forum.dto.response.PostDetailVO;
import com.poetry.forum.dto.response.PostListVO;
import com.poetry.forum.dto.response.base.AuthorVO;
import com.poetry.forum.entity.Post;
import com.poetry.forum.entity.User;
import com.poetry.forum.exception.BusinessException;
import com.poetry.forum.mapper.LikeRecordMapper;
import com.poetry.forum.mapper.PostMapper;
import com.poetry.forum.mapper.UserMapper;
import com.poetry.forum.service.PostService;
import com.poetry.forum.common.UserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 帖子服务实现类
 */
@Service
@Slf4j
public class PostServiceImpl implements PostService {

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private LikeRecordMapper likeRecordMapper;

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
        post.setStatus(1);  // 正常状态
        post.setIsPinned(0);  // 非精华
        post.setIsTop(0);  // 非置顶
        post.setLikeCount(0);
        post.setCommentCount(0);
        post.setViewCount(0);
        post.setShareCount(0);

        // 2. 查询作者信息(冗余存储)
        User author = userMapper.selectById(userId);
        if (author != null) {
            post.setAuthorName(author.getUsername());
            post.setAuthorAvatar(author.getAvatar());
        }

        // 3. 保存到数据库
        postMapper.insert(post);

        log.info("用户{}创建帖子{}成功", userId, post.getId());

        // 4. 返回详情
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

        log.info("用户{}更新帖子{}成功", userId, postId);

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

        log.info("用户{}删除帖子{}成功", userId, postId);
    }

    @Override
    public PostDetailVO getPostById(Long postId) {
        // 1. 查询数据库
        Post post = postMapper.selectById(postId);
        if (post == null || post.getStatus() == 0) {
            throw new BusinessException("帖子不存在");
        }

        // 2. 查询作者信息
        User author = userMapper.selectById(post.getUserId());

        // 3. 异步增加浏览数
        CompletableFuture.runAsync(() -> increaseViewCount(postId));

        // 4. 转换为VO
        PostDetailVO vo = convertToDetailVO(post, author);

        // 5. 查询当前用户的点赞状态
        try {
            Long userId = UserContext.getUserId();
            if (userId != null) {
                boolean isLiked = likeRecordMapper.exists(
                    new QueryWrapper<com.poetry.forum.entity.LikeRecord>()
                        .eq("user_id", userId)
                        .eq("target_type", "post")
                        .eq("target_id", postId)
                );
                vo.setLiked(isLiked);
            }
        } catch (Exception e) {
            // 未登录用户忽略
        }

        return vo;
    }

    @Override
    public Page<PostListVO> getPostList(PostQueryRequest request) {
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

        // 6. 返回分页结果
        Page<PostListVO> voPage = new Page<>(page.getCurrent(), page.getSize(), result.getTotal());
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    @Async
    public void increaseViewCount(Long postId) {
        try {
            postMapper.incrementViewCount(postId);
        } catch (Exception e) {
            log.error("增加浏览数失败: postId={}", postId, e);
        }
    }

    @Override
    public Page<PostListVO> getMyPosts(Long userId, PostQueryRequest request) {
        // 1. 构建查询条件
        QueryWrapper<Post> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1);  // 只查询正常状态
        wrapper.eq("user_id", userId);  // 只查询当前用户的帖子

        // 类型筛选
        if (StrUtil.isNotBlank(request.getType())) {
            wrapper.eq("type", request.getType());
        }

        // 标签筛选(JSON数组查询)
        if (StrUtil.isNotBlank(request.getTag())) {
            wrapper.apply("JSON_CONTAINS(tags, {0})",
                String.format("\"%s\"", request.getTag()));
        }

        // 2. 排序 - 默认按创建时间倒序
        wrapper.orderByDesc("created_at");

        // 3. 分页查询
        Page<Post> page = new Page<>(request.getPage(), request.getPageSize());
        Page<Post> result = postMapper.selectPage(page, wrapper);

        // 4. 查询当前用户信息
        User currentUser = userMapper.selectById(userId);

        // 5. 转换为VO
        List<PostListVO> voList = result.getRecords().stream()
            .map(post -> convertToListVO(post, currentUser))
            .collect(Collectors.toList());

        // 6. 返回分页结果
        Page<PostListVO> voPage = new Page<>(page.getCurrent(), page.getSize(), result.getTotal());
        voPage.setRecords(voList);
        return voPage;
    }

    // ========== 私有方法 ==========

    private PostDetailVO convertToDetailVO(Post post, User author) {
        PostDetailVO vo = new PostDetailVO();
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
