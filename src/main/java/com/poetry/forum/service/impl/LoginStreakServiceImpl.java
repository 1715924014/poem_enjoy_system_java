package com.poetry.forum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.poetry.forum.entity.LoginStreak;
import com.poetry.forum.entity.User;
import com.poetry.forum.mapper.LoginStreakMapper;
import com.poetry.forum.mapper.UserMapper;
import com.poetry.forum.service.AchievementService;
import com.poetry.forum.service.LoginStreakService;
import com.poetry.forum.service.UserStatsUpdateService;
import com.poetry.forum.vo.LoginStreakVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 连续登录服务实现类
 * 注意: 实际表结构每个用户只有一条记录,包含current_streak和max_streak
 */
@Service
@Slf4j
public class LoginStreakServiceImpl implements LoginStreakService {

    @Autowired
    private LoginStreakMapper loginStreakMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserStatsUpdateService userStatsUpdateService;

    @Autowired
    private AchievementService achievementService;

    @Override
    @Transactional
    public LoginStreakVO recordLogin(Long userId) {
        log.info("记录用户登录: userId={}", userId);

        LocalDate today = LocalDate.now();

        // 查询用户的登录记录(每个用户只有一条)
        LoginStreak record = loginStreakMapper.selectByUserId(userId);

        int currentStreak;
        int maxStreak;

        if (record == null) {
            // 首次登录,创建新记录
            currentStreak = 1;
            maxStreak = 1;

            LoginStreak newRecord = new LoginStreak();
            newRecord.setUserId(userId);
            newRecord.setCurrentStreak(currentStreak);
            newRecord.setMaxStreak(maxStreak);
            newRecord.setLastLoginDate(today);
            newRecord.setUpdatedAt(LocalDateTime.now());

            loginStreakMapper.insert(newRecord);

            log.info("用户{}首次登录", userId);
        } else {
            // 检查今天是否已登录
            LocalDate lastLoginDate = record.getLastLoginDate();
            if (lastLoginDate != null && lastLoginDate.equals(today)) {
                // 今天已登录,直接返回
                log.info("用户{}今天已登录", userId);
                return convertToVO(record);
            }

            // 计算连续登录天数
            long daysBetween = lastLoginDate == null ? 999 :
                java.time.temporal.ChronoUnit.DAYS.between(lastLoginDate, today);

            if (daysBetween == 1) {
                // 连续登录
                currentStreak = record.getCurrentStreak() + 1;
                log.info("用户{}连续登录第{}天", userId, currentStreak);
            } else {
                // 中断了,重新开始
                currentStreak = 1;
                log.info("用户{}登录中断,重新开始,上次登录: {}", userId, lastLoginDate);
            }

            // 更新最大连续登录天数
            maxStreak = Math.max(record.getMaxStreak(), currentStreak);

            // 更新记录
            record.setCurrentStreak(currentStreak);
            record.setMaxStreak(maxStreak);
            record.setLastLoginDate(today);
            record.setUpdatedAt(LocalDateTime.now());

            loginStreakMapper.updateById(record);
        }

        // 更新用户表的连续登录字段
        User user = userMapper.selectById(userId);
        if (user != null) {
            user.setLoginStreak(currentStreak);
            user.setLastLoginTime(LocalDateTime.now());
            userMapper.updateById(user);
        }

        // 检查成就
        achievementService.checkActivityAchievements(userId);

        log.info("记录登录成功: userId={}, 当前连续={}, 最大连续={}",
                userId, currentStreak, maxStreak);

        // 返回最新记录
        LoginStreak result = loginStreakMapper.selectByUserId(userId);
        return convertToVO(result);
    }

    @Override
    public LoginStreakVO getLoginStreak(Long userId) {
        LoginStreak record = loginStreakMapper.selectByUserId(userId);
        if (record == null) {
            // 未登录过
            LoginStreakVO vo = new LoginStreakVO();
            vo.setCurrentStreak(0);
            vo.setMaxStreak(0);
            return vo;
        }
        return convertToVO(record);
    }

    @Override
    @Transactional
    public void checkAndUpdateStreak(Long userId) {
        // 这个方法用于定时任务,检查用户今天是否登录
        LocalDate today = LocalDate.now();

        LoginStreak record = loginStreakMapper.selectByUserId(userId);
        if (record != null && record.getLastLoginDate() != null) {
            LocalDate lastLoginDate = record.getLastLoginDate();
            long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(lastLoginDate, today);

            if (daysBetween > 1) {
                // 登录中断,重置连续登录
                record.setCurrentStreak(0);
                record.setUpdatedAt(LocalDateTime.now());
                loginStreakMapper.updateById(record);

                // 更新用户表的连续登录字段
                User user = userMapper.selectById(userId);
                if (user != null) {
                    user.setLoginStreak(0);
                    userMapper.updateById(user);
                }
                log.info("用户{}登录中断,连续登录清零", userId);
            }
        }
    }

    /**
     * 转换为VO
     */
    private LoginStreakVO convertToVO(LoginStreak record) {
        LoginStreakVO vo = new LoginStreakVO();
        BeanUtils.copyProperties(record, vo);
        return vo;
    }
}
