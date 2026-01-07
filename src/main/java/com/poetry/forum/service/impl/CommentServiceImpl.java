package com.poetry.forum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.poetry.forum.dto.request.CreateCommentRequest;
import com.poetry.forum.dto.response.CommentListResult;
import com.poetry.forum.dto.response.CommentVO;
import com.poetry.forum.dto.response.base.AuthorVO;
import com.poetry.forum.dto.response.base.ReplyToVO;
import com.poetry.forum.entity.Comment;
import com.poetry.forum.entity.Post;
import com.poetry.forum.entity.User;
import com.poetry.forum.exception.BusinessException;
import com.poetry.forum.mapper.CommentMapper;
import com.poetry.forum.mapper.LikeRecordMapper;
import com.poetry.forum.mapper.PostMapper;
import com.poetry.forum.mapper.UserMapper;
import com.poetry.forum.service.CommentService;
import com.poetry.forum.common.UserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 评论服务实现类
 */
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
    private LikeRecordMapper likeRecordMapper;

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
        Long replyToId = request.getReplyToId();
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

        // 4. 更新帖子统计(更新最后评论时间)
        postMapper.updateLastCommentAt(postId, LocalDateTime.now());

        log.info("用户{}在帖子{}创建评论{}", userId, postId, comment.getId());

        // 5. 返回评论VO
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
        int deletedCount = 1;
        if (comment.getParentId() == null) {
            // 统计将被级联删除的子评论数
            long childCount = commentMapper.selectCount(
                new QueryWrapper<Comment>()
                    .eq("parent_id", commentId)
                    .eq("status", 1)
            );

            // 级联软删除
            commentMapper.update(null,
                new UpdateWrapper<Comment>()
                    .eq("parent_id", commentId)
                    .set("status", 0)
            );

            deletedCount += childCount;
        }

        // 5. 更新统计(减少评论数)
        postMapper.decrementCommentCount(comment.getPostId(), deletedCount);

        log.info("用户{}删除评论{},级联删除{}条", userId, commentId, deletedCount - 1);
    }

    @Override
    public CommentListResult getCommentList(Long postId, Integer page, Integer pageSize) {
        // ========== 性能优化: 一次查询+内存组装 ==========

        // 1. 查询该帖子的所有评论
        List<Comment> allComments = commentMapper.selectList(
            new QueryWrapper<Comment>()
                .eq("post_id", postId)
                .eq("status", 1)
                .orderByAsc("parent_id", "created_at")
        );

        if (allComments.isEmpty()) {
            return new CommentListResult(Collections.emptyList(), 0L);
        }

        // 2. 分离一级和二级评论
        List<Comment> level1Comments = new ArrayList<>();
        Map<Long, List<Comment>> level2Map = new HashMap<>();

        for (Comment comment : allComments) {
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

        if (start >= level1Comments.size()) {
            return new CommentListResult(Collections.emptyList(), (long) level1Comments.size());
        }

        List<Comment> pagedLevel1 = level1Comments.subList(start, end);

        // 4. 批量查询用户信息
        Set<Long> userIds = new HashSet<>();
        for (Comment comment : allComments) {
            userIds.add(comment.getUserId());
            if (comment.getReplyToUserId() != null) {
                userIds.add(comment.getReplyToUserId());
            }
        }

        Map<Long, User> userMap = new HashMap<>();
        if (!userIds.isEmpty()) {
            List<User> users = userMapper.selectBatchIds(new ArrayList<>(userIds));
            userMap = users.stream().collect(Collectors.toMap(User::getId, u -> u));
        }

        // 5. 查询当前用户的点赞状态
        Long currentUserId = null;
        try {
            currentUserId = UserContext.getUserId();
        } catch (Exception e) {
            // 未登录
        }

        Map<Long, Boolean> likeMap = new HashMap<>();
        if (currentUserId != null) {
            List<com.poetry.forum.entity.LikeRecord> likeRecords = likeRecordMapper.selectList(
                new QueryWrapper<com.poetry.forum.entity.LikeRecord>()
                    .eq("user_id", currentUserId)
                    .eq("target_type", "comment")
                    .in("target_id", allComments.stream().map(Comment::getId).collect(Collectors.toList()))
            );
            for (com.poetry.forum.entity.LikeRecord record : likeRecords) {
                likeMap.put(record.getTargetId(), true);
            }
        }

        // 6. 组装两层结构
        Map<Long, User> finalUserMap = userMap;
        Map<Long, Boolean> finalLikeMap = likeMap;
        List<CommentVO> result = new ArrayList<>();

        for (Comment level1 : pagedLevel1) {
            // 一级评论VO
            CommentVO vo = convertToVO(level1, finalUserMap.get(level1.getUserId()), null);
            vo.setLiked(finalLikeMap.containsKey(level1.getId()));

            // 添加二级评论(replies)
            List<Comment> replies = level2Map.get(level1.getId());
            if (replies != null && !replies.isEmpty()) {
                List<CommentVO> replyVOs = replies.stream()
                    .map(reply -> {
                        CommentVO replyVO = convertToVO(reply, finalUserMap.get(reply.getUserId()), finalUserMap.get(reply.getReplyToUserId()));

                        // 点赞状态
                        replyVO.setLiked(finalLikeMap.containsKey(reply.getId()));

                        return replyVO;
                    })
                    .collect(Collectors.toList());

                vo.setReplies(replyVOs);
            }

            result.add(vo);
        }

        return new CommentListResult(result, (long) level1Comments.size());
    }

    // ========== 私有方法 ==========

    private CommentVO convertToVO(Comment comment, User user, User replyToUser) {
        CommentVO vo = new CommentVO();
        BeanUtils.copyProperties(comment, vo);

        // 作者信息
        if (user != null) {
            vo.setAuthor(new AuthorVO(
                user.getId(),
                user.getUsername(),
                user.getAvatar(),
                user.getLevel()
            ));
        }

        // 回复目标信息
        if (replyToUser != null) {
            vo.setReplyTo(new ReplyToVO(comment.getReplyToId(), replyToUser.getUsername()));
        }

        vo.setReplies(new ArrayList<>());

        return vo;
    }
}
