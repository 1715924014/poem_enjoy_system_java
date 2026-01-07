package com.poetry.forum.service;

import com.poetry.forum.dto.request.UpdateUserRequest;
import com.poetry.forum.dto.response.UserInfoResponse;
import com.poetry.forum.vo.UserProfileVO;
import com.poetry.forum.vo.UserRecommendVO;

import java.util.List;

/**
 * 用户服务接口
 *
 * @author Poetry Forum Team
 * @since 2025-12-29
 */
public interface UserService {

    /**
     * 获取用户信息
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    UserInfoResponse getUserInfo(Long userId);

    /**
     * 更新用户信息
     *
     * @param userId  用户ID
     * @param request 更新请求
     */
    void updateUser(Long userId, UpdateUserRequest request);

    /**
     * 增加经验值
     *
     * @param userId  用户ID
     * @param exp     经验值
     * @param reason  原因
     */
    void addExp(Long userId, Integer exp, String reason);

    /**
     * 检查并升级
     *
     * @param userId 用户ID
     */
    void checkAndLevelUp(Long userId);

    /**
     * 初始化用户统计
     *
     * @param userId 用户ID
     */
    void initUserStats(Long userId);

    /**
     * 获取用户主页信息
     *
     * @param userId 用户ID
     * @return 用户主页信息
     */
    UserProfileVO getUserProfile(Long userId);

    /**
     * 获取推荐诗友
     *
     * @param userId 当前用户ID
     * @return 推荐用户列表
     */
    List<UserRecommendVO> getRecommendations(Long userId);
}