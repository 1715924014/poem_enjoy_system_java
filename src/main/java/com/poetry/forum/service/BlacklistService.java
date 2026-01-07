package com.poetry.forum.service;

import com.poetry.forum.dto.UserDTO;

import java.util.List;

/**
 * 黑名单服务接口
 */
public interface BlacklistService {

    /**
     * 拉黑用户
     */
    void blockUser(Long userId, Long blockedUserId, String reason);

    /**
     * 取消拉黑
     */
    void unblockUser(Long userId, Long blockedUserId);

    /**
     * 检查是否在黑名单中
     */
    boolean isBlocked(Long userId, Long blockedUserId);

    /**
     * 获取黑名单列表
     */
    List<UserDTO> getBlacklist(Long userId, Integer page, Integer size);

    /**
     * 过滤黑名单用户
     */
    List<Long> filterBlockedUsers(Long userId, List<Long> targetUserIds);
}
