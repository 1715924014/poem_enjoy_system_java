package com.poetry.forum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poetry.forum.dto.UserDTO;
import com.poetry.forum.entity.User;
import com.poetry.forum.entity.UserBlacklist;
import com.poetry.forum.entity.UserFollow;
import com.poetry.forum.mapper.UserBlacklistMapper;
import com.poetry.forum.mapper.UserFollowMapper;
import com.poetry.forum.mapper.UserMapper;
import com.poetry.forum.service.BlacklistService;
import com.poetry.forum.service.UserFollowService;
import com.poetry.forum.service.UserStatsUpdateService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 黑名单服务实现类
 */
@Service
@Slf4j
public class BlacklistServiceImpl implements BlacklistService {

    @Autowired
    private UserBlacklistMapper userBlacklistMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserFollowMapper userFollowMapper;

    @Autowired
    private UserFollowService userFollowService;

    @Autowired
    private UserStatsUpdateService userStatsUpdateService;

    @Override
    @Transactional
    public void blockUser(Long userId, Long blockedUserId, String reason) {
        // 检查是否拉黑自己
        if (userId.equals(blockedUserId)) {
            throw new RuntimeException("不能拉黑自己");
        }

        // 检查用户是否存在
        User blockedUser = userMapper.selectById(blockedUserId);
        if (blockedUser == null) {
            throw new RuntimeException("用户不存在");
        }

        // 检查是否已在黑名单中
        UserBlacklist existing = userBlacklistMapper.selectByUserAndBlockedUser(userId, blockedUserId);
        if (existing != null) {
            throw new RuntimeException("用户已在黑名单中");
        }

        // 创建黑名单记录
        UserBlacklist blacklist = new UserBlacklist();
        blacklist.setUserId(userId);
        blacklist.setBlockedUserId(blockedUserId);
        blacklist.setReason(reason);
        blacklist.setCreatedAt(LocalDateTime.now());

        userBlacklistMapper.insert(blacklist);

        // 如果关注了该用户,自动取消关注
        if (userFollowService.isFollowing(userId, blockedUserId)) {
            userFollowService.unfollowUser(userId, blockedUserId);
            log.info("自动取消关注: userId={}, blockedUserId={}", userId, blockedUserId);
        }

        // 如果该用户关注了自己,也取消对方的关注(可选)
        if (userFollowService.isFollowing(blockedUserId, userId)) {
            userFollowService.unfollowUser(blockedUserId, userId);
            log.info("自动取消对方关注: blockedUserId={}, userId={}", blockedUserId, userId);
        }

        log.info("用户{}拉黑用户{},原因:{}", userId, blockedUserId, reason);
    }

    @Override
    @Transactional
    public void unblockUser(Long userId, Long blockedUserId) {
        // 查询黑名单记录
        UserBlacklist blacklist = userBlacklistMapper.selectByUserAndBlockedUser(userId, blockedUserId);
        if (blacklist == null) {
            throw new RuntimeException("用户不在黑名单中");
        }

        // 删除黑名单记录
        userBlacklistMapper.deleteById(blacklist.getId());

        log.info("用户{}取消拉黑用户{}", userId, blockedUserId);
    }

    @Override
    public boolean isBlocked(Long userId, Long blockedUserId) {
        UserBlacklist blacklist = userBlacklistMapper.selectByUserAndBlockedUser(userId, blockedUserId);
        return blacklist != null;
    }

    @Override
    public List<UserDTO> getBlacklist(Long userId, Integer page, Integer size) {
        Page<UserBlacklist> pageInfo = new Page<>(page, size);
        QueryWrapper<UserBlacklist> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId)
               .orderByDesc("created_at");

        Page<UserBlacklist> result = userBlacklistMapper.selectPage(pageInfo, wrapper);

        return result.getRecords().stream()
                .map(bl -> {
                    User user = userMapper.selectById(bl.getBlockedUserId());
                    if (user != null) {
                        UserDTO dto = new UserDTO();
                        BeanUtils.copyProperties(user, dto);
                        return dto;
                    }
                    return null;
                })
                .filter(dto -> dto != null)
                .collect(Collectors.toList());
    }

    @Override
    public List<Long> filterBlockedUsers(Long userId, List<Long> targetUserIds) {
        // 查询用户的所有黑名单
        List<UserBlacklist> blacklist = userBlacklistMapper.selectByUserId(userId);

        // 构建黑名单用户ID集合
        Set<Long> blockedIds = blacklist.stream()
                .map(UserBlacklist::getBlockedUserId)
                .collect(Collectors.toSet());

        // 过滤掉黑名单用户
        return targetUserIds.stream()
                .filter(id -> !blockedIds.contains(id))
                .collect(Collectors.toList());
    }
}
