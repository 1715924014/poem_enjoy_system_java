package com.poetry.forum.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poetry.forum.entity.Post;
import com.poetry.forum.entity.Poem;
import com.poetry.forum.mapper.PostMapper;
import com.poetry.forum.mapper.PoemMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 定时任务服务
 *
 * @author Poetry Forum Team
 * @since 2025-12-31
 */
@Service
@Slf4j
public class ScheduledTaskService {

    @Autowired
    private PoemService poemService;

    @Autowired
    private PoemMapper poemMapper;

    @Autowired
    private PostMapper postMapper;

    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 每日一诗定时任务
     * 每天凌晨0点执行
     */
    @Scheduled(cron = "0 0 0 * * ?")
    public void dailyPoemScheduler() {
        log.info("开始执行每日一诗定时任务...");

        try {
            // 获取今天的日期
            String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

            // 随机选择一首诗词（从诗词库中随机查询）
            // 先查询总数量
            QueryWrapper<Poem> countWrapper = new QueryWrapper<>();
            Long total = poemMapper.selectCount(countWrapper);

            // 随机选择一首诗词
            if (total != null && total > 0) {
                int randomIndex = (int) (Math.random() * total);
                Page<Poem> page = new Page<>(randomIndex + 1, 1);
                QueryWrapper<Poem> wrapper = new QueryWrapper<>();
                Page<Poem> poemPage = poemMapper.selectPage(page, wrapper);
                Poem dailyPoem = poemPage.getRecords().isEmpty() ? null : poemPage.getRecords().get(0);

                if (dailyPoem != null) {
                    // 生成每日一诗的缓存key
                    String cacheKey = "daily_poem:" + today;

                    // 存入Redis缓存，24小时过期
                    if (redisTemplate != null) {
                        redisTemplate.opsForValue().set(cacheKey, dailyPoem, 24, TimeUnit.HOURS);
                        log.info("每日一诗生成成功: date={}, poemId={}, title={}",
                                today, dailyPoem.getId(), dailyPoem.getTitle());
                    }
                } else {
                    log.warn("未找到诗词，无法生成每日一诗");
                }
            }

        } catch (Exception e) {
            log.error("每日一诗定时任务执行失败", e);
        }
    }

    /**
     * 排行榜重置任务
     * 日榜：每天凌晨0点重置
     * 周榜：每周一凌晨0点重置
     * 月榜：每月1号凌晨0点重置
     */
    @Scheduled(cron = "0 0 0 * * ?")
    public void leaderboardResetScheduler() {
        log.info("开始执行排行榜重置任务...");

        try {
            LocalDate now = LocalDate.now();
            int dayOfMonth = now.getDayOfMonth();
            int dayOfWeek = now.getDayOfWeek().getValue(); // 1=Monday, 7=Sunday

            // 日榜重置（每天执行）
            if (redisTemplate != null) {
                String dailyKey = "leaderboard:daily:" + now.minusDays(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                redisTemplate.delete(dailyKey);
                log.info("日榜已重置: date={}", now.minusDays(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            }

            // 周榜重置（每周一执行）
            if (dayOfWeek == 1) {
                if (redisTemplate != null) {
                    String weeklyKey = "leaderboard:weekly:" + now.minusWeeks(1).format(DateTimeFormatter.ofPattern("yyyy-ww"));
                    redisTemplate.delete(weeklyKey);
                    log.info("周榜已重置: week={}", now.minusWeeks(1).format(DateTimeFormatter.ofPattern("yyyy-ww")));
                }
            }

            // 月榜重置（每月1号执行）
            if (dayOfMonth == 1) {
                if (redisTemplate != null) {
                    String monthlyKey = "leaderboard:monthly:" + now.minusMonths(1).format(DateTimeFormatter.ofPattern("yyyy-MM"));
                    redisTemplate.delete(monthlyKey);
                    log.info("月榜已重置: month={}", now.minusMonths(1).format(DateTimeFormatter.ofPattern("yyyy-MM")));
                }
            }

        } catch (Exception e) {
            log.error("排行榜重置任务执行失败", e);
        }
    }

    /**
     * 计算热门帖子
     * 每5分钟执行一次
     * 热度 = (点赞数*2 + 评论数*3 + 浏览数*0.1) / (发布时间距今小时数 + 2)^1.5
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void calculateHotPosts() {
        log.info("开始计算热门帖子...");

        try {
            // 查询最近24小时内的帖子
            LocalDateTime yesterday = LocalDateTime.now().minusDays(1);
            QueryWrapper<Post> wrapper = new QueryWrapper<>();
            wrapper.gt("created_at", yesterday);
            wrapper.eq("status", 1); // 只统计正常状态的帖子

            List<Post> recentPosts = postMapper.selectList(wrapper);

            // 计算每个帖子的热度
            for (Post post : recentPosts) {
                double hotScore = calculateHotScore(post);
                post.setHotScore(hotScore);
                postMapper.updateById(post);
            }

            // 获取热度最高的50个帖子，存入Redis
            Page<Post> pager = new Page<>(1, 50);
            QueryWrapper<Post> hotWrapper = new QueryWrapper<>();
            hotWrapper.eq("status", 1);
            hotWrapper.orderByDesc("hot_score");
            Page<Post> hotPostsPage = postMapper.selectPage(pager, hotWrapper);

            if (redisTemplate != null) {
                redisTemplate.opsForValue().set("hot_posts", hotPostsPage.getRecords(), 10, TimeUnit.MINUTES);
                log.info("热门帖子计算完成，共{}个帖子，已更新Redis缓存", hotPostsPage.getRecords().size());
            }

        } catch (Exception e) {
            log.error("计算热门帖子失败", e);
        }
    }

    /**
     * 计算帖子热度分数
     */
    private double calculateHotScore(Post post) {
        long likeCount = post.getLikeCount() != null ? post.getLikeCount() : 0;
        long commentCount = post.getCommentCount() != null ? post.getCommentCount() : 0;
        long viewCount = post.getViewCount() != null ? post.getViewCount() : 0;

        // 计算发布时间距今的小时数
        long hoursSinceCreated = java.time.Duration.between(
                post.getCreatedAt(),
                LocalDateTime.now()
        ).toHours();

        if (hoursSinceCreated < 1) {
            hoursSinceCreated = 1;
        }

        // 热度公式：(点赞数*2 + 评论数*3 + 浏览数*0.1) / (小时数 + 2)^1.5
        double numerator = likeCount * 2 + commentCount * 3 + viewCount * 0.1;
        double denominator = Math.pow(hoursSinceCreated + 2, 1.5);

        return numerator / denominator;
    }

    /**
     * 清理过期数据任务
     * 每天凌晨3点执行
     */
    @Scheduled(cron = "0 0 3 * * ?")
    public void cleanupExpiredDataScheduler() {
        log.info("开始清理过期数据...");

        try {
            LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
            LocalDateTime ninetyDaysAgo = LocalDateTime.now().minusDays(90);

            int deletedCount = 0;

            // TODO: 删除过期的sms_code记录
            // TODO: 删除30天前的operation_log
            // TODO: 删除30天前的notification
            // TODO: 删除90天前的search_history

            log.info("过期数据清理完成，共删除{}条记录", deletedCount);

        } catch (Exception e) {
            log.error("清理过期数据失败", e);
        }
    }

    /**
     * 更新用户活跃状态
     * 每10分钟执行一次
     */
    @Scheduled(cron = "0 */10 * * * ?")
    public void updateUserActiveStatus() {
        log.debug("开始更新用户活跃状态...");

        try {
            // 将10分钟内有操作的用户标记为活跃
            LocalDateTime tenMinutesAgo = LocalDateTime.now().minusMinutes(10);

            // TODO: 实现用户活跃状态更新逻辑
            // UPDATE user SET active_status = 1 WHERE last_active_at > tenMinutesAgo
            // UPDATE user SET active_status = 0 WHERE last_active_at <= tenMinutesAgo

            log.debug("用户活跃状态更新完成");

        } catch (Exception e) {
            log.error("更新用户活跃状态失败", e);
        }
    }

    /**
     * 预计算统计数据
     * 每小时执行一次
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void preCalculateStats() {
        log.info("开始预计算统计数据...");

        try {
            // TODO: 预计算今日统计
            // TODO: 预计算用户等级分布

            log.info("统计数据预计算完成");

        } catch (Exception e) {
            log.error("预计算统计数据失败", e);
        }
    }
}
