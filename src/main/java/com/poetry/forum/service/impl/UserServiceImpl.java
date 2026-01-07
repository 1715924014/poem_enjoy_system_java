package com.poetry.forum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.poetry.forum.common.Constants;
import com.poetry.forum.common.RedisUtil;
import com.poetry.forum.dto.AchievementDTO;
import com.poetry.forum.dto.request.UpdateUserRequest;
import com.poetry.forum.dto.response.UserInfoResponse;
import com.poetry.forum.entity.User;
import com.poetry.forum.entity.UserAchievement;
import com.poetry.forum.entity.UserLevelConfig;
import com.poetry.forum.entity.UserStats;
import com.poetry.forum.entity.Work;
import com.poetry.forum.entity.Post;
import com.poetry.forum.exception.BusinessException;
import com.poetry.forum.mapper.UserLevelConfigMapper;
import com.poetry.forum.mapper.UserMapper;
import com.poetry.forum.mapper.UserStatsMapper;
import com.poetry.forum.mapper.WorkMapper;
import com.poetry.forum.mapper.PostMapper;
import com.poetry.forum.mapper.UserAchievementMapper;
import com.poetry.forum.service.UserService;
import com.poetry.forum.service.AchievementService;
import com.poetry.forum.vo.UserProfileVO;
import com.poetry.forum.vo.UserRecommendVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户服务实现类
 *
 * @author Poetry Forum Team
 * @since 2025-12-29
 */
@Slf4j
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserStatsMapper userStatsMapper;

    @Autowired
    private UserLevelConfigMapper userLevelConfigMapper;

    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private WorkMapper workMapper;

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private UserAchievementMapper userAchievementMapper;

    @Autowired(required = false)
    private AchievementService achievementService;

    @Override
    public UserInfoResponse getUserInfo(Long userId) {
        // 1. 先从Redis缓存获取
        String cacheKey = Constants.USER_INFO_PREFIX + userId;
        UserInfoResponse cached = (UserInfoResponse) redisUtil.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        // 2. 查询数据库
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        UserStats stats = userStatsMapper.selectById(userId);
        if (stats == null) {
            // 如果统计信息不存在,初始化
            initUserStats(userId);
            stats = userStatsMapper.selectById(userId);
        }

        // 3. 查询等级信息
        UserLevelConfig levelConfig = userLevelConfigMapper.selectById(user.getLevel());
        UserLevelConfig nextLevel = userLevelConfigMapper.selectById(user.getLevel() + 1);

        // 4. 组装返回数据
        UserInfoResponse response = new UserInfoResponse();
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setAvatar(user.getAvatar());
        response.setGender(user.getGender());
        response.setLocation(user.getLocation());
        response.setBio(user.getBio());
        response.setLevel(user.getLevel());
        response.setExp(user.getExp());
        response.setLastLoginAt(user.getLastLoginAt());
        response.setCreatedAt(user.getCreatedAt());
        response.setStats(stats);

        if (levelConfig != null) {
            response.setLevelName(levelConfig.getName());
            response.setLevelColor(levelConfig.getColor());
        }

        // 计算升级进度
        if (nextLevel != null) {
            response.setNextLevelExp(nextLevel.getExpRequired());
            int currentLevelExp = levelConfig != null ? levelConfig.getExpRequired() : 0;
            int progress = (int) (((user.getExp() - currentLevelExp) * 100.0)
                    / (nextLevel.getExpRequired() - currentLevelExp));
            response.setLevelProgress(Math.max(0, Math.min(100, progress)));
        } else {
            // 已是最高等级
            response.setLevelProgress(100);
        }

        // 5. 缓存1小时
        redisUtil.set(cacheKey, response, 3600);

        return response;
    }

    @Override
    @Transactional
    public void updateUser(Long userId, UpdateUserRequest request) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 检查昵称是否重复
        if (request.getUsername() != null && !request.getUsername().equals(user.getUsername())) {
            QueryWrapper<User> wrapper = new QueryWrapper<>();
            wrapper.eq("username", request.getUsername());
            wrapper.ne("id", userId);
            Long count = userMapper.selectCount(wrapper);
            if (count > 0) {
                throw new BusinessException("昵称已被使用");
            }
        }

        // 更新用户信息
        User updateUser = new User();
        updateUser.setId(userId);
        if (request.getUsername() != null) {
            updateUser.setUsername(request.getUsername());
        }
        if (request.getAvatar() != null) {
            updateUser.setAvatar(request.getAvatar());
        }
        if (request.getGender() != null) {
            updateUser.setGender(request.getGender());
        }
        if (request.getLocation() != null) {
            updateUser.setLocation(request.getLocation());
        }
        if (request.getBio() != null) {
            updateUser.setBio(request.getBio());
        }

        userMapper.updateById(updateUser);

        // 清除缓存
        redisUtil.delete(Constants.USER_INFO_PREFIX + userId);

        log.info("用户信息更新成功: userId={}", userId);
    }

    @Override
    @Transactional
    public void addExp(Long userId, Integer exp, String reason) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 更新经验值
        User updateUser = new User();
        updateUser.setId(userId);
        updateUser.setExp(user.getExp() + exp);
        userMapper.updateById(updateUser);

        // 检查升级
        checkAndLevelUp(userId);

        // 清除缓存
        redisUtil.delete(Constants.USER_INFO_PREFIX + userId);

        log.info("用户经验值增加: userId={}, exp={}, reason={}", userId, exp, reason);
    }

    @Override
    @Transactional
    public void checkAndLevelUp(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return;
        }

        // 查询下一等级要求
        UserLevelConfig nextLevel = userLevelConfigMapper.selectById(user.getLevel() + 1);

        // 检查是否达到升级条件
        if (nextLevel != null && user.getExp() >= nextLevel.getExpRequired()) {
            // 升级
            User updateUser = new User();
            updateUser.setId(userId);
            updateUser.setLevel(user.getLevel() + 1);
            userMapper.updateById(updateUser);

            log.info("用户升级: userId={}, oldLevel={}, newLevel={}",
                    userId, user.getLevel(), user.getLevel() + 1);

            // TODO: 发布升级事件,发送通知等
        }
    }

    @Override
    @Transactional
    public void initUserStats(Long userId) {
        UserStats stats = userStatsMapper.selectById(userId);
        if (stats != null) {
            return; // 已存在,无需初始化
        }

        stats = new UserStats();
        stats.setUserId(userId);
        stats.setWorksCount(0);
        stats.setPostsCount(0);
        stats.setCommentsCount(0);
        stats.setFollowersCount(0);
        stats.setFollowingCount(0);
        stats.setLikesReceived(0);
        stats.setTotalViews(0);

        userStatsMapper.insert(stats);

        log.info("用户统计初始化成功: userId={}", userId);
    }

    @Override
    public UserProfileVO getUserProfile(Long userId) {
        // 1. 查询用户基本信息
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 2. 组装用户主页信息
        UserProfileVO profile = new UserProfileVO();
        BeanUtils.copyProperties(user, profile);

        // 3. 查询最近作品(最多5个)
        QueryWrapper<Work> workWrapper = new QueryWrapper<>();
        workWrapper.eq("author_id", userId)
                   .eq("is_published", true)
                   .orderByDesc("created_at")
                   .last("LIMIT 5");
        List<Work> recentWorks = workMapper.selectList(workWrapper);

        List<UserProfileVO.SimpleWorkVO> workVOs = recentWorks.stream()
                .map(work -> {
                    UserProfileVO.SimpleWorkVO vo = new UserProfileVO.SimpleWorkVO();
                    vo.setId(work.getId());
                    vo.setTitle(work.getTitle());
                    vo.setContent(work.getContent() != null && work.getContent().length() > 100
                            ? work.getContent().substring(0, 100) + "..." : work.getContent());
                    vo.setViews(0); // TODO: 待实现
                    vo.setLikesCount(0); // TODO: 待实现
                    vo.setCreatedAt(work.getCreatedAt());
                    return vo;
                })
                .collect(java.util.stream.Collectors.toList());
        profile.setRecentWorks(workVOs);

        // 4. 查询最近帖子(最多5个)
        QueryWrapper<Post> postWrapper = new QueryWrapper<>();
        postWrapper.eq("author_id", userId)
                   .orderByDesc("created_at")
                   .last("LIMIT 5");
        List<Post> recentPosts = postMapper.selectList(postWrapper);

        List<UserProfileVO.SimplePostVO> postVOs = recentPosts.stream()
                .map(post -> {
                    UserProfileVO.SimplePostVO vo = new UserProfileVO.SimplePostVO();
                    vo.setId(post.getId());
                    vo.setTitle(post.getTitle());
                    vo.setViews(0); // TODO: 待实现
                    vo.setLikesCount(0); // TODO: 待实现
                    vo.setCreatedAt(post.getCreatedAt());
                    return vo;
                })
                .collect(java.util.stream.Collectors.toList());
        profile.setRecentPosts(postVOs);

        // 5. 查询已解锁成就(最多10个)
        List<UserAchievement> unlockedAchievements = userAchievementMapper.selectUnlockedByUserId(userId);

        List<UserProfileVO.SimpleAchievementVO> achievementVOs = unlockedAchievements.stream()
                .limit(10)
                .map(ua -> {
                    UserProfileVO.SimpleAchievementVO vo = new UserProfileVO.SimpleAchievementVO();
                    // TODO: 查询achievement_config获取名称和图标
                    vo.setId(ua.getAchievementId());
                    vo.setUnlockedAt(ua.getUnlockedAt());
                    return vo;
                })
                .collect(java.util.stream.Collectors.toList());
        profile.setUnlockedAchievements(achievementVOs);

        log.info("获取用户主页成功: userId={}", userId);
        return profile;
    }

    @Override
    public List<UserRecommendVO> getRecommendations(Long userId) {
        // TODO: 实现推荐算法
        // 目前先返回空列表，待实现基于用户兴趣、地理位置、共同关注等的推荐算法
        log.info("获取推荐诗友: userId={}", userId);

        return java.util.Collections.emptyList();
    }
}