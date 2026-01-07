package com.poetry.forum.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poetry.forum.entity.Poem;
import com.poetry.forum.entity.Post;
import com.poetry.forum.mapper.PoemMapper;
import com.poetry.forum.mapper.PostMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 缓存服务
 * 负责缓存预热、缓存更新和缓存管理
 *
 * @author Poetry Forum Team
 * @since 2025-12-31
 */
@Service
@Slf4j
public class CacheService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private PoemMapper poemMapper;

    @Autowired
    private PostMapper postMapper;

    /**
     * 缓存前缀
     */
    private static final String POEM_PREFIX = "poem:";
    private static final String POST_PREFIX = "post:";
    private static final String HOT_POSTS_KEY = "hot_posts";
    private static final String DAILY_POEM_KEY = "daily_poem:";
    private static final String POPULAR_POEMS_KEY = "popular_poems";
    private static final String LATEST_POSTS_KEY = "latest_posts";

    /**
     * 缓存过期时间（秒）
     */
    private static final long POEM_CACHE_TTL = 24 * 60 * 60; // 24小时
    private static final long POST_CACHE_TTL = 2 * 60 * 60; // 2小时
    private static final long HOT_POSTS_CACHE_TTL = 10 * 60; // 10分钟
    private static final long LATEST_POSTS_CACHE_TTL = 5 * 60; // 5分钟

    /**
     * 应用启动时执行缓存预热
     */
    public void warmUpCache() {
        log.info("开始执行缓存预热...");

        try {
            // 预热热门诗词
            warmUpPopularPoems();

            // 预热今日一诗
            warmUpDailyPoem();

            // 预热热门帖子
            warmUpHotPosts();

            // 预热最新帖子
            warmUpLatestPosts();

            log.info("缓存预热完成!");
        } catch (Exception e) {
            log.error("缓存预热失败", e);
        }
    }

    /**
     * 预热热门诗词
     * 缓存浏览量最高的50首诗词
     */
    private void warmUpPopularPoems() {
        try {
            QueryWrapper<Poem> wrapper = new QueryWrapper<>();
            wrapper.orderByDesc("view_count");
            Page<Poem> page = new Page<>(1, 50);
            Page<Poem> resultPage = poemMapper.selectPage(page, wrapper);

            if (!resultPage.getRecords().isEmpty()) {
                List<Poem> popularPoems = resultPage.getRecords();
                redisTemplate.opsForValue().set(POPULAR_POEMS_KEY, popularPoems, POEM_CACHE_TTL, TimeUnit.SECONDS);

                // 同时缓存每首诗词的详细信息
                for (Poem poem : popularPoems) {
                    String cacheKey = POEM_PREFIX + poem.getId();
                    redisTemplate.opsForValue().set(cacheKey, poem, POEM_CACHE_TTL, TimeUnit.SECONDS);
                }

                log.info("热门诗词预热完成，共{}首", popularPoems.size());
            }
        } catch (Exception e) {
            log.error("热门诗词预热失败", e);
        }
    }

    /**
     * 预热今日一诗
     */
    private void warmUpDailyPoem() {
        try {
            String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            String cacheKey = DAILY_POEM_KEY + today;

            // 检查是否已缓存
            if (Boolean.TRUE.equals(redisTemplate.hasKey(cacheKey))) {
                log.info("今日一诗已存在缓存: {}", today);
                return;
            }

            // 随机选择一首诗词
            QueryWrapper<Poem> countWrapper = new QueryWrapper<>();
            Long total = poemMapper.selectCount(countWrapper);

            if (total != null && total > 0) {
                int randomIndex = (int) (Math.random() * total);
                Page<Poem> page = new Page<>(randomIndex + 1, 1);
                QueryWrapper<Poem> wrapper = new QueryWrapper<>();
                Page<Poem> poemPage = poemMapper.selectPage(page, wrapper);
                Poem dailyPoem = poemPage.getRecords().isEmpty() ? null : poemPage.getRecords().get(0);

                if (dailyPoem != null) {
                    redisTemplate.opsForValue().set(cacheKey, dailyPoem, 24, TimeUnit.HOURS);
                    log.info("今日一诗预热成功: date={}, poemId={}, title={}",
                            today, dailyPoem.getId(), dailyPoem.getTitle());
                }
            }
        } catch (Exception e) {
            log.error("今日一诗预热失败", e);
        }
    }

    /**
     * 预热热门帖子
     * 缓存热度最高的50个帖子
     */
    private void warmUpHotPosts() {
        try {
            QueryWrapper<Post> wrapper = new QueryWrapper<>();
            wrapper.eq("status", 1); // 只统计正常状态的帖子
            wrapper.orderByDesc("hot_score");
            Page<Post> page = new Page<>(1, 50);
            Page<Post> resultPage = postMapper.selectPage(page, wrapper);

            if (!resultPage.getRecords().isEmpty()) {
                List<Post> hotPosts = resultPage.getRecords();
                redisTemplate.opsForValue().set(HOT_POSTS_KEY, hotPosts, HOT_POSTS_CACHE_TTL, TimeUnit.SECONDS);

                log.info("热门帖子预热完成，共{}个", hotPosts.size());
            }
        } catch (Exception e) {
            log.error("热门帖子预热失败", e);
        }
    }

    /**
     * 预热最新帖子
     * 缓存最新创建的50个帖子
     */
    private void warmUpLatestPosts() {
        try {
            QueryWrapper<Post> wrapper = new QueryWrapper<>();
            wrapper.eq("status", 1); // 只统计正常状态的帖子
            wrapper.orderByDesc("created_at");
            Page<Post> page = new Page<>(1, 50);
            Page<Post> resultPage = postMapper.selectPage(page, wrapper);

            if (!resultPage.getRecords().isEmpty()) {
                List<Post> latestPosts = resultPage.getRecords();
                redisTemplate.opsForValue().set(LATEST_POSTS_KEY, latestPosts, LATEST_POSTS_CACHE_TTL, TimeUnit.SECONDS);

                log.info("最新帖子预热完成，共{}个", latestPosts.size());
            }
        } catch (Exception e) {
            log.error("最新帖子预热失败", e);
        }
    }

    /**
     * 获取诗词（优先从缓存获取）
     */
    public Poem getPoemById(Long poemId) {
        String cacheKey = POEM_PREFIX + poemId;

        try {
            // 先从缓存获取
            Object cached = redisTemplate.opsForValue().get(cacheKey);
            if (cached != null) {
                return (Poem) cached;
            }

            // 缓存不存在，从数据库查询
            Poem poem = poemMapper.selectById(poemId);
            if (poem != null) {
                // 存入缓存
                redisTemplate.opsForValue().set(cacheKey, poem, POEM_CACHE_TTL, TimeUnit.SECONDS);
            }

            return poem;
        } catch (Exception e) {
            log.error("获取诗词失败: poemId={}", poemId, e);
            return poemMapper.selectById(poemId);
        }
    }

    /**
     * 获取帖子（优先从缓存获取）
     */
    public Post getPostById(Long postId) {
        String cacheKey = POST_PREFIX + postId;

        try {
            // 先从缓存获取
            Object cached = redisTemplate.opsForValue().get(cacheKey);
            if (cached != null) {
                return (Post) cached;
            }

            // 缓存不存在，从数据库查询
            Post post = postMapper.selectById(postId);
            if (post != null && post.getStatus() == 1) {
                // 只缓存正常状态的帖子
                redisTemplate.opsForValue().set(cacheKey, post, POST_CACHE_TTL, TimeUnit.SECONDS);
            }

            return post;
        } catch (Exception e) {
            log.error("获取帖子失败: postId={}", postId, e);
            return postMapper.selectById(postId);
        }
    }

    /**
     * 更新帖子浏览数（同步更新缓存）
     */
    public void incrementPostViewCount(Long postId) {
        try {
            // 更新数据库
            Post post = postMapper.selectById(postId);
            if (post != null) {
                int newViewCount = post.getViewCount() == null ? 1 : post.getViewCount() + 1;
                post.setViewCount(newViewCount);
                postMapper.updateById(post);

                // 更新缓存
                String cacheKey = POST_PREFIX + postId;
                redisTemplate.opsForValue().set(cacheKey, post, POST_CACHE_TTL, TimeUnit.SECONDS);
            }
        } catch (Exception e) {
            log.error("更新帖子浏览数失败: postId={}", postId, e);
        }
    }

    /**
     * 删除帖子缓存
     */
    public void deletePostCache(Long postId) {
        try {
            String cacheKey = POST_PREFIX + postId;
            redisTemplate.delete(cacheKey);

            // 同时删除热门帖子缓存（强制重新计算）
            redisTemplate.delete(HOT_POSTS_KEY);
            redisTemplate.delete(LATEST_POSTS_KEY);

            log.info("帖子缓存已删除: postId={}", postId);
        } catch (Exception e) {
            log.error("删除帖子缓存失败: postId={}", postId, e);
        }
    }

    /**
     * 删除诗词缓存
     */
    public void deletePoemCache(Long poemId) {
        try {
            String cacheKey = POEM_PREFIX + poemId;
            redisTemplate.delete(cacheKey);

            // 同时删除热门诗词缓存
            redisTemplate.delete(POPULAR_POEMS_KEY);

            log.info("诗词缓存已删除: poemId={}", poemId);
        } catch (Exception e) {
            log.error("删除诗词缓存失败: poemId={}", poemId, e);
        }
    }

    /**
     * 刷新热门帖子缓存
     */
    public void refreshHotPostsCache() {
        try {
            redisTemplate.delete(HOT_POSTS_KEY);
            warmUpHotPosts();
            log.info("热门帖子缓存已刷新");
        } catch (Exception e) {
            log.error("刷新热门帖子缓存失败", e);
        }
    }

    /**
     * 刷新最新帖子缓存
     */
    public void refreshLatestPostsCache() {
        try {
            redisTemplate.delete(LATEST_POSTS_KEY);
            warmUpLatestPosts();
            log.info("最新帖子缓存已刷新");
        } catch (Exception e) {
            log.error("刷新最新帖子缓存失败", e);
        }
    }

    /**
     * 清空所有缓存
     */
    public void clearAllCache() {
        try {
            redisTemplate.getConnectionFactory().getConnection().flushDb();
            log.info("所有缓存已清空");
        } catch (Exception e) {
            log.error("清空缓存失败", e);
        }
    }

    /**
     * 获取缓存统计信息
     */
    public void getCacheStats() {
        try {
            Long dbSize = redisTemplate.getConnectionFactory().getConnection().dbSize();
            log.info("当前缓存数量: {}", dbSize);

            // 检查关键缓存是否存在
            log.info("热门帖子缓存: {}", redisTemplate.hasKey(HOT_POSTS_KEY));
            log.info("最新帖子缓存: {}", redisTemplate.hasKey(LATEST_POSTS_KEY));
            log.info("热门诗词缓存: {}", redisTemplate.hasKey(POPULAR_POEMS_KEY));

            String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            log.info("今日一诗缓存: {}", redisTemplate.hasKey(DAILY_POEM_KEY + today));
        } catch (Exception e) {
            log.error("获取缓存统计失败", e);
        }
    }
}
