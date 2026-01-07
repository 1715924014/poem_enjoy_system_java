package com.poetry.forum.service;

import com.poetry.forum.dto.UserDTO;
import com.poetry.forum.vo.UserFollowVO;

import java.util.List;

/**
 * 用户关注服务接口
 */
public interface UserFollowService {

    /**
     * 关注用户
     */
    void followUser(Long followerId, Long followeeId);

    /**
     * 取消关注
     */
    void unfollowUser(Long followerId, Long followeeId);

    /**
     * 检查是否已关注
     */
    boolean isFollowing(Long followerId, Long followeeId);

    /**
     * 获取关注列表
     */
    List<UserFollowVO> getFollowingList(Long userId, Integer page, Integer size);

    /**
     * 获取粉丝列表
     */
    List<UserFollowVO> getFollowersList(Long userId, Integer page, Integer size);

    /**
     * 获取互关列表
     */
    List<UserFollowVO> getMutualFollowList(Long userId, Integer page, Integer size);

    /**
     * 检查是否互相关注
     */
    boolean isMutualFollow(Long userId1, Long userId2);
}
