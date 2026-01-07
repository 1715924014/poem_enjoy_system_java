package com.poetry.forum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poetry.forum.common.UserContext;
import com.poetry.forum.dto.UserDTO;
import com.poetry.forum.entity.User;
import com.poetry.forum.entity.UserFollow;
import com.poetry.forum.mapper.UserFollowMapper;
import com.poetry.forum.mapper.UserMapper;
import com.poetry.forum.service.NotificationService;
import com.poetry.forum.service.UserActivityService;
import com.poetry.forum.service.UserFollowService;
import com.poetry.forum.service.UserStatsUpdateService;
import com.poetry.forum.vo.UserFollowVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户关注服务实现类
 */
@Service
@Slf4j
public class UserFollowServiceImpl implements UserFollowService {

    @Autowired
    private UserFollowMapper userFollowMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserStatsUpdateService userStatsUpdateService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserActivityService userActivityService;

    /**
     * 关注上限
     */
    private static final int FOLLOW_LIMIT = 1000;

    @Override
    @Transactional
    public void followUser(Long followerId, Long followeeId) {
        // 检查是否关注自己
        if (followerId.equals(followeeId)) {
            throw new RuntimeException("不能关注自己");
        }

        // 检查用户是否存在
        User followee = userMapper.selectById(followeeId);
        if (followee == null) {
            throw new RuntimeException("被关注用户不存在");
        }

        // 检查是否已关注
        UserFollow existing = userFollowMapper.selectByFollowerAndFollowee(followerId, followeeId);
        if (existing != null) {
            throw new RuntimeException("已经关注过该用户");
        }

        // 检查关注数上限
        Integer followingCount = userFollowMapper.countFollowing(followerId);
        if (followingCount >= FOLLOW_LIMIT) {
            throw new RuntimeException("关注数已达上限(" + FOLLOW_LIMIT + ")");
        }

        // 检查是否在黑名单
        // TODO: 实现黑名单检查

        // 创建关注关系
        UserFollow userFollow = new UserFollow();
        userFollow.setFollowerId(followerId);
        userFollow.setFolloweeId(followeeId);

        // 检查是否互相关注
        UserFollow reverseFollow = userFollowMapper.selectByFollowerAndFollowee(followeeId, followerId);
        userFollow.setIsMutual(reverseFollow != null);

        userFollow.setCreatedAt(LocalDateTime.now());
        userFollow.setUpdatedAt(LocalDateTime.now());

        userFollowMapper.insert(userFollow);

        // 更新统计
        userStatsUpdateService.incrementFollowingCount(followerId);
        userStatsUpdateService.incrementFollowersCount(followeeId);

        // 如果互相关注,更新反向关系的isMutual标志
        if (reverseFollow != null) {
            reverseFollow.setIsMutual(true);
            reverseFollow.setUpdatedAt(LocalDateTime.now());
            userFollowMapper.updateById(reverseFollow);
        }

        // 发送关注通知
        notificationService.sendFollowNotification(followeeId, followerId);

        // 记录动态
        userActivityService.recordActivity(followerId, "FOLLOW",
                "USER", followeeId, followee.getNickname());

        log.info("用户{}关注用户{}", followerId, followeeId);
    }

    @Override
    @Transactional
    public void unfollowUser(Long followerId, Long followeeId) {
        // 查询关注关系
        UserFollow userFollow = userFollowMapper.selectByFollowerAndFollowee(followerId, followeeId);
        if (userFollow == null) {
            throw new RuntimeException("未关注该用户");
        }

        // 删除关注关系
        userFollowMapper.deleteById(userFollow.getId());

        // 更新统计
        userStatsUpdateService.decrementFollowingCount(followerId);
        userStatsUpdateService.decrementFollowersCount(followeeId);

        // 如果互相关注,更新反向关系
        if (userFollow.getIsMutual()) {
            UserFollow reverseFollow = userFollowMapper.selectByFollowerAndFollowee(followeeId, followerId);
            if (reverseFollow != null) {
                reverseFollow.setIsMutual(false);
                reverseFollow.setUpdatedAt(LocalDateTime.now());
                userFollowMapper.updateById(reverseFollow);
            }
        }

        log.info("用户{}取消关注用户{}", followerId, followeeId);
    }

    @Override
    public boolean isFollowing(Long followerId, Long followeeId) {
        UserFollow userFollow = userFollowMapper.selectByFollowerAndFollowee(followerId, followeeId);
        return userFollow != null;
    }

    @Override
    public List<UserFollowVO> getFollowingList(Long userId, Integer page, Integer size) {
        Page<UserFollow> pageInfo = new Page<>(page, size);
        QueryWrapper<UserFollow> wrapper = new QueryWrapper<>();
        wrapper.eq("follower_id", userId)
               .orderByDesc("created_at");

        Page<UserFollow> result = userFollowMapper.selectPage(pageInfo, wrapper);

        return result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserFollowVO> getFollowersList(Long userId, Integer page, Integer size) {
        Page<UserFollow> pageInfo = new Page<>(page, size);
        QueryWrapper<UserFollow> wrapper = new QueryWrapper<>();
        // 注意: 数据库字段为following_id,不是followee_id
        wrapper.eq("following_id", userId)
               .orderByDesc("created_at");

        Page<UserFollow> result = userFollowMapper.selectPage(pageInfo, wrapper);

        return result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserFollowVO> getMutualFollowList(Long userId, Integer page, Integer size) {
        Page<UserFollow> pageInfo = new Page<>(page, size);
        QueryWrapper<UserFollow> wrapper = new QueryWrapper<>();
        wrapper.eq("follower_id", userId)
               .eq("is_mutual", true)
               .orderByDesc("created_at");

        Page<UserFollow> result = userFollowMapper.selectPage(pageInfo, wrapper);

        return result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public boolean isMutualFollow(Long userId1, Long userId2) {
        UserFollow follow1 = userFollowMapper.selectByFollowerAndFollowee(userId1, userId2);
        UserFollow follow2 = userFollowMapper.selectByFollowerAndFollowee(userId2, userId1);
        return follow1 != null && follow2 != null;
    }

    /**
     * 转换为VO
     */
    private UserFollowVO convertToVO(UserFollow userFollow) {
        UserFollowVO vo = new UserFollowVO();

        // 如果是关注列表,获取被关注者信息;如果是粉丝列表,获取关注者信息
        Long userId = userFollow.getFolloweeId();
        User user = userMapper.selectById(userId);

        if (user != null) {
            BeanUtils.copyProperties(user, vo);
        }

        vo.setFollowId(userFollow.getId());
        vo.setIsMutual(userFollow.getIsMutual());
        vo.setFollowedAt(userFollow.getCreatedAt());

        return vo;
    }
}
