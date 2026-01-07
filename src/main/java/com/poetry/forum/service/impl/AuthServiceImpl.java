package com.poetry.forum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.poetry.forum.common.Constants;
import com.poetry.forum.common.RedisUtil;
import com.poetry.forum.dto.response.LoginResponse;
import com.poetry.forum.entity.LoginHistory;
import com.poetry.forum.entity.User;
import com.poetry.forum.entity.UserStats;
import com.poetry.forum.entity.UserLevelConfig;
import com.poetry.forum.exception.AuthException;
import com.poetry.forum.mapper.LoginHistoryMapper;
import com.poetry.forum.mapper.UserLevelConfigMapper;
import com.poetry.forum.mapper.UserMapper;
import com.poetry.forum.mapper.UserStatsMapper;
import com.poetry.forum.service.AuthService;
import com.poetry.forum.service.LoginHistoryService;
import com.poetry.forum.service.SmsService;
import com.poetry.forum.security.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;

/**
 * 认证服务实现类
 *
 * @author Poetry Forum Team
 * @since 2025-12-29
 */
@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserStatsMapper userStatsMapper;

    @Autowired
    private UserLevelConfigMapper userLevelConfigMapper;

    @Autowired
    private SmsService smsService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private LoginHistoryService loginHistoryService;

    @Value("${jwt.refresh-expiration:604800000}")
    private Long refreshExpiration; // 7天

    @Override
    @Transactional
    public LoginResponse loginByPhone(String phone, String code) {
        // 1. 验证验证码
        if (!smsService.verifyCode(phone, code, "login")) {
            throw new AuthException("验证码错误或已过期");
        }

        // 2. 查询用户
        QueryWrapper<User> userWrapper = new QueryWrapper<>();
        userWrapper.eq("phone", phone);
        User user = userMapper.selectOne(userWrapper);

        boolean isNewUser = false;

        // 3. 如果用户不存在,自动注册
        if (user == null) {
            user = registerNewUser(phone);
            isNewUser = true;
        }

        // 4. 检查用户状态
        if (user.getStatus() == Constants.UserStatus.DISABLED) {
            throw new AuthException("账号已被禁用");
        }

        // 5. 生成token
        String accessToken = jwtUtil.generateToken(user.getId());
        String refreshToken = generateRefreshToken(user.getId());

        // 6. 存储refresh_token到Redis(7天)
        redisUtil.set(Constants.REDIS_KEY_PREFIX + "refresh_token:" + user.getId(),
                refreshToken, refreshExpiration / 1000);

        // 7. 返回登录信息
        return buildLoginResponse(user, accessToken, refreshToken, isNewUser);
    }

    @Override
    public LoginResponse refreshToken(String refreshToken) {
        try {
            // 1. 验证refresh_token
            if (!jwtUtil.validateToken(refreshToken)) {
                throw new AuthException("Refresh Token无效或已过期");
            }

            // 2. 解析用户ID
            Long userId = jwtUtil.getUserIdFromToken(refreshToken);

            // 3. 检查Redis中的refresh_token
            String cachedRefreshToken = (String) redisUtil.get(
                    Constants.REDIS_KEY_PREFIX + "refresh_token:" + userId);

            if (cachedRefreshToken == null || !cachedRefreshToken.equals(refreshToken)) {
                throw new AuthException("Refresh Token已失效");
            }

            // 4. 查询用户信息
            User user = userMapper.selectById(userId);
            if (user == null) {
                throw new AuthException("用户不存在");
            }

            if (user.getStatus() == Constants.UserStatus.DISABLED) {
                throw new AuthException("账号已被禁用");
            }

            // 5. 生成新的token
            String newAccessToken = jwtUtil.generateToken(user.getId());
            String newRefreshToken = generateRefreshToken(user.getId());

            // 6. 更新Redis中的refresh_token
            redisUtil.set(Constants.REDIS_KEY_PREFIX + "refresh_token:" + user.getId(),
                    newRefreshToken, refreshExpiration / 1000);

            // 7. 返回新的登录信息
            return buildLoginResponse(user, newAccessToken, newRefreshToken, false);

        } catch (Exception e) {
            log.error("刷新token失败", e);
            throw new AuthException("刷新Token失败");
        }
    }

    @Override
    public void logout(String token, Long userId) {
        try {
            // 1. 将token加入黑名单
            Long remainingTime = jwtUtil.getExpirationDateFromToken(token).getTime()
                    - System.currentTimeMillis();
            if (remainingTime > 0) {
                redisUtil.set(Constants.REDIS_KEY_PREFIX + "token:blacklist:" + token,
                        "1", remainingTime / 1000);
            }

            // 2. 删除refresh_token
            redisUtil.delete(Constants.REDIS_KEY_PREFIX + "refresh_token:" + userId);

            // 3. 清除用户信息缓存
            redisUtil.delete(Constants.USER_INFO_PREFIX + userId);

            log.info("用户退出登录: userId={}", userId);
        } catch (Exception e) {
            log.error("退出登录失败: userId={}", userId, e);
        }
    }

    /**
     * 注册新用户
     *
     * @param phone 手机号
     * @return User
     */
    private User registerNewUser(String phone) {
        // 创建用户
        User user = new User();
        user.setPhone(phone);
        user.setUsername("诗友_" + generateRandomSuffix());
        user.setAvatar(Constants.DEFAULT_AVATAR);
        user.setLevel(1);
        user.setExp(0);
        user.setStatus(Constants.UserStatus.NORMAL);
        user.setGender(Constants.Gender.UNKNOWN);
        userMapper.insert(user);

        // 初始化统计
        UserStats stats = new UserStats();
        stats.setUserId(user.getId());
        stats.setWorksCount(0);
        stats.setPostsCount(0);
        stats.setCommentsCount(0);
        stats.setFollowersCount(0);
        stats.setFollowingCount(0);
        stats.setLikesReceived(0);
        stats.setTotalViews(0);
        userStatsMapper.insert(stats);

        log.info("新用户注册成功: userId={}, phone={}", user.getId(), phone);

        return user;
    }

    /**
     * 生成随机后缀
     *
     * @return 随机后缀
     */
    private String generateRandomSuffix() {
        return String.valueOf((long) (Math.random() * 900000) + 100000);
    }

    /**
     * 生成refresh_token
     *
     * @param userId 用户ID
     * @return refresh_token
     */
    private String generateRefreshToken(Long userId) {
        // TODO: 可以使用不同的secret和过期时间生成refresh_token
        // 简化实现,复用access_token生成逻辑
        return jwtUtil.generateToken(userId);
    }

    /**
     * 构建登录响应
     *
     * @param user         用户信息
     * @param accessToken  访问令牌
     * @param refreshToken 刷新令牌
     * @param isNewUser    是否新用户
     * @return LoginResponse
     */
    private LoginResponse buildLoginResponse(User user, String accessToken,
                                             String refreshToken, boolean isNewUser) {
        LoginResponse response = new LoginResponse();
        response.setAccessToken(accessToken);
        response.setRefreshToken(refreshToken);
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setAvatar(user.getAvatar());
        response.setLevel(user.getLevel());
        response.setExp(user.getExp());
        response.setIsNewUser(isNewUser);
        response.setExpiresAt(java.time.LocalDateTime.now()
                .plusSeconds(jwtUtil.getExpirationDateFromToken(accessToken).getTime()
                        - System.currentTimeMillis()));

        // 查询等级配置
        UserLevelConfig levelConfig = userLevelConfigMapper.selectById(user.getLevel());
        if (levelConfig != null) {
            response.setLevelName(levelConfig.getName());
        }

        return response;
    }
}