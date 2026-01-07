package com.poetry.forum.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poetry.forum.dto.UserDTO;
import com.poetry.forum.entity.User;
import com.poetry.forum.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 管理员服务
 *
 * @author Poetry Forum Team
 * @since 2025-12-31
 */
@Service
@Slf4j
public class AdminService {

    @Autowired
    private UserMapper userMapper;

    /**
     * 角色列表
     */
    private static final List<String> VALID_ROLES = Arrays.asList(
            "user", "moderator", "admin", "super_admin"
    );

    /**
     * 设置用户角色
     *
     * @param operatorId 操作者ID
     * @param userId 目标用户ID
     * @param role 新角色
     */
    @Transactional
    public void setUserRole(Long operatorId, Long userId, String role) {
        log.info("设置用户角色: operatorId={}, userId={}, role={}", operatorId, userId, role);

        // 验证角色有效性
        if (!VALID_ROLES.contains(role)) {
            throw new IllegalArgumentException("无效的角色: " + role);
        }

        // 查询操作者角色
        User operator = userMapper.selectById(operatorId);
        if (operator == null) {
            throw new IllegalArgumentException("操作者不存在");
        }

        String operatorRole = operator.getRole();
        if (operatorRole == null) {
            operatorRole = "user";
        }

        // 权限检查
        if (!canSetRole(operatorRole, role)) {
            throw new IllegalStateException("权限不足: 无法设置" + role + "角色");
        }

        // 更新用户角色
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }

        String oldRole = user.getRole();
        user.setRole(role);
        userMapper.updateById(user);

        log.info("用户角色已更新: userId={}, oldRole={}, newRole={}", userId, oldRole, role);
    }

    /**
     * 检查是否可以设置该角色
     */
    private boolean canSetRole(String operatorRole, String targetRole) {
        // super_admin可以设置任何角色
        if ("super_admin".equalsIgnoreCase(operatorRole)) {
            return true;
        }

        // admin可以设置user和moderator
        if ("admin".equalsIgnoreCase(operatorRole)) {
            return "user".equalsIgnoreCase(targetRole) ||
                   "moderator".equalsIgnoreCase(targetRole);
        }

        return false;
    }

    /**
     * 获取管理员列表
     *
     * @param page 页码
     * @param size 每页大小
     * @return 管理员列表
     */
    public List<UserDTO> getAdminList(Integer page, Integer size) {
        log.info("获取管理员列表: page={}, size={}", page, size);

        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.in("role", "admin", "super_admin", "moderator")
               .orderByDesc("created_at");

        Page<User> pager = new Page<>(page, size);
        Page<User> resultPage = userMapper.selectPage(pager, wrapper);

        return resultPage.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 检查用户权限
     *
     * @param userId 用户ID
     * @param requiredRoles 需要的角色列表
     * @return 是否有权限
     */
    public boolean checkPermission(Long userId, String... requiredRoles) {
        if (userId == null || requiredRoles == null || requiredRoles.length == 0) {
            return false;
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            return false;
        }

        String userRole = user.getRole();
        if (userRole == null || userRole.isEmpty()) {
            userRole = "user";
        }

        // 检查用户是否满足任一角色
        final String finalUserRole = userRole;
        return Arrays.stream(requiredRoles)
                .anyMatch(role -> role.equalsIgnoreCase(finalUserRole));
    }

    /**
     * 禁用/启用用户
     *
     * @param operatorId 操作者ID
     * @param userId 目标用户ID
     * @param status 状态: 0-禁用 1-启用
     */
    @Transactional
    public void setUserStatus(Long operatorId, Long userId, Integer status) {
        log.info("设置用户状态: operatorId={}, userId={}, status={}", operatorId, userId, status);

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }

        // 检查操作者权限
        if (!checkPermission(operatorId, "admin", "super_admin")) {
            throw new IllegalStateException("权限不足: 仅管理员可以修改用户状态");
        }

        user.setStatus(status);
        userMapper.updateById(user);

        log.info("用户状态已更新: userId={}, status={}", userId, status);
    }

    /**
     * 获取版主列表
     */
    public List<UserDTO> getModeratorList(Integer page, Integer size) {
        log.info("获取版主列表: page={}, size={}", page, size);

        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("role", "moderator")
               .orderByDesc("created_at");

        Page<User> pager = new Page<>(page, size);
        Page<User> resultPage = userMapper.selectPage(pager, wrapper);

        return resultPage.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 转换为DTO
     */
    private UserDTO convertToDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setNickname(user.getNickname());
        dto.setAvatar(user.getAvatar() != null ? user.getAvatar() : user.getAvatarUrl());
        dto.setBio(user.getBio());
        dto.setLevel(user.getLevel());
        dto.setRole(user.getRole());
        dto.setFollowingCount(user.getFollowingCount());
        dto.setFollowersCount(user.getFollowersCount());
        dto.setWorksCount(user.getWorksCount());
        dto.setPostsCount(user.getPostsCount());
        dto.setPoints(user.getPoints());
        return dto;
    }
}
