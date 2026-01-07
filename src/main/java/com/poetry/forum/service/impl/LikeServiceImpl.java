package com.poetry.forum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.poetry.forum.entity.Comment;
import com.poetry.forum.entity.LikeRecord;
import com.poetry.forum.entity.Post;
import com.poetry.forum.entity.Work;
import com.poetry.forum.exception.BusinessException;
import com.poetry.forum.mapper.CommentMapper;
import com.poetry.forum.mapper.LikeRecordMapper;
import com.poetry.forum.mapper.PostMapper;
import com.poetry.forum.mapper.WorkMapper;
import com.poetry.forum.service.LikeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 点赞服务实现类(含幂等性处理)
 */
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

    @Override
    @Transactional
    public void like(Long userId, String targetType, Long targetId) {
        log.info("开始点赞流程: userId={}, targetType={}, targetId={}", userId, targetType, targetId);

        // 1. 验证targetType
        if (!isValidTargetType(targetType)) {
            throw new BusinessException("不支持的点赞类型");
        }

        // 2. 验证目标是否存在
        validateTargetExists(targetType, targetId);

        // 3. 幂等性处理: 检查是否已点赞
        boolean alreadyLiked = isLiked(userId, targetType, targetId);
        log.info("检查点赞状态: userId={}, targetType={}, targetId={}, alreadyLiked={}", userId, targetType, targetId, alreadyLiked);

        if (alreadyLiked) {
            log.info("用户{}已点赞{}#{}, 直接返回", userId, targetType, targetId);
            return;  // 直接返回,不抛异常(幂等性)
        }

        // 4. 插入点赞记录
        LikeRecord record = new LikeRecord();
        record.setUserId(userId);
        record.setTargetType(targetType);
        record.setTargetId(targetId);

        try {
            int insertResult = likeRecordMapper.insert(record);
            log.info("插入点赞记录结果: insertResult={}", insertResult);
        } catch (DuplicateKeyException e) {
            // 唯一索引冲突,说明已点赞(并发情况)
            log.info("并发点赞: 用户{}已点赞{}#{}, 直接返回", userId, targetType, targetId);
            return;  // 直接返回,不执行后续操作
        }

        // 5. 更新like_count (只在插入成功后执行)
        log.info("准备更新like_count: targetType={}, targetId={}", targetType, targetId);
        incrementLikeCount(targetType, targetId);

        log.info("用户{}点赞{}#{}成功", userId, targetType, targetId);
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

        log.info("用户{}取消点赞{}#{}", userId, targetType, targetId);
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
                exists = work != null && "published".equals(work.getStatus());
                break;
        }

        if (!exists) {
            throw new BusinessException("点赞对象不存在");
        }
    }

    private void incrementLikeCount(String targetType, Long targetId) {
        log.info("执行incrementLikeCount: targetType={}, targetId={}", targetType, targetId);
        switch (targetType) {
            case "post":
                postMapper.incrementLikeCount(targetId);
                log.info("postMapper.incrementLikeCount执行完成: targetId={}", targetId);
                break;
            case "comment":
                commentMapper.incrementLikeCount(targetId);
                break;
            case "work":
                // workMapper.incrementLikeCount(targetId);
                // TODO: 实现WorkMapper的incrementLikeCount方法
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
                // workMapper.decrementLikeCount(targetId);
                // TODO: 实现WorkMapper的decrementLikeCount方法
                break;
        }
    }
}
