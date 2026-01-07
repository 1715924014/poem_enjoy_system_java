package com.poetry.forum.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.poetry.forum.entity.User;
import com.poetry.forum.mapper.UserMapper;
import com.poetry.forum.service.UserStatsUpdateService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户统计更新服务实现类
 */
@Service
@Slf4j
public class UserStatsUpdateServiceImpl implements UserStatsUpdateService {

    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional
    public void incrementFollowingCount(Long userId) {
        UpdateWrapper<User> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", userId)
               .setSql("following_count = following_count + 1");
        userMapper.update(null, wrapper);
        log.info("用户{}关注数+1", userId);
    }

    @Override
    @Transactional
    public void decrementFollowingCount(Long userId) {
        UpdateWrapper<User> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", userId)
               .setSql("following_count = GREATEST(following_count - 1, 0)");
        userMapper.update(null, wrapper);
        log.info("用户{}关注数-1", userId);
    }

    @Override
    @Transactional
    public void incrementFollowersCount(Long userId) {
        UpdateWrapper<User> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", userId)
               .setSql("followers_count = followers_count + 1");
        userMapper.update(null, wrapper);
        log.info("用户{}粉丝数+1", userId);
    }

    @Override
    @Transactional
    public void decrementFollowersCount(Long userId) {
        UpdateWrapper<User> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", userId)
               .setSql("followers_count = GREATEST(followers_count - 1, 0)");
        userMapper.update(null, wrapper);
        log.info("用户{}粉丝数-1", userId);
    }

    @Override
    @Transactional
    public void incrementWorksCount(Long userId) {
        UpdateWrapper<User> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", userId)
               .setSql("works_count = works_count + 1");
        userMapper.update(null, wrapper);
        log.info("用户{}作品数+1", userId);
    }

    @Override
    @Transactional
    public void incrementPostsCount(Long userId) {
        UpdateWrapper<User> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", userId)
               .setSql("posts_count = posts_count + 1");
        userMapper.update(null, wrapper);
        log.info("用户{}帖子数+1", userId);
    }

    @Override
    @Transactional
    public void incrementLikesCount(Long userId) {
        UpdateWrapper<User> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", userId)
               .setSql("likes_count = likes_count + 1");
        userMapper.update(null, wrapper);
        log.info("用户{}点赞数+1", userId);
    }

    @Override
    @Transactional
    public void decrementLikesCount(Long userId) {
        UpdateWrapper<User> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", userId)
               .setSql("likes_count = GREATEST(likes_count - 1, 0)");
        userMapper.update(null, wrapper);
        log.info("用户{}点赞数-1", userId);
    }

    @Override
    @Transactional
    public void incrementCommentsCount(Long userId) {
        UpdateWrapper<User> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", userId)
               .setSql("comments_count = comments_count + 1");
        userMapper.update(null, wrapper);
        log.info("用户{}评论数+1", userId);
    }

    @Override
    @Transactional
    public void incrementGamesCount(Long userId) {
        UpdateWrapper<User> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", userId)
               .setSql("games_count = games_count + 1");
        userMapper.update(null, wrapper);
        log.info("用户{}游戏数+1", userId);
    }

    @Override
    @Transactional
    public void incrementAchievementsCount(Long userId) {
        UpdateWrapper<User> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", userId)
               .setSql("achievements_count = achievements_count + 1");
        userMapper.update(null, wrapper);
        log.info("用户{}成就数+1", userId);
    }

    @Override
    @Transactional
    public void incrementLoginStreak(Long userId) {
        UpdateWrapper<User> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", userId)
               .setSql("login_streak = login_streak + 1");
        userMapper.update(null, wrapper);
        log.info("用户{}连续登录天数+1", userId);
    }

    @Override
    @Transactional
    public void updatePoints(Long userId, Integer delta) {
        UpdateWrapper<User> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", userId)
               .setSql("points = GREATEST(points + " + delta + ", 0)");
        userMapper.update(null, wrapper);
        log.info("用户{}积分{}{}", userId, delta > 0 ? "+" : "", delta);
    }
}
