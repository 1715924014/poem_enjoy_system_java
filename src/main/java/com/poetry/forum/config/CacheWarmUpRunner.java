package com.poetry.forum.config;

import com.poetry.forum.service.CacheService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * 缓存预热启动器
 * 应用启动后自动执行缓存预热
 *
 * @author Poetry Forum Team
 * @since 2025-12-31
 */
@Slf4j
@Component
public class CacheWarmUpRunner implements ApplicationRunner {

    @Autowired
    private CacheService cacheService;

    @Override
    public void run(ApplicationArguments args) {
        log.info("应用启动完成，开始执行缓存预热...");

        // 异步执行缓存预热，避免阻塞应用启动
        new Thread(() -> {
            try {
                Thread.sleep(5000); // 延迟5秒执行，确保应用完全启动
                cacheService.warmUpCache();
                cacheService.getCacheStats();
            } catch (InterruptedException e) {
                log.error("缓存预热线程被中断", e);
                Thread.currentThread().interrupt();
            }
        }, "cache-warmup-thread").start();
    }
}
