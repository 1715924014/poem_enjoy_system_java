package com.poetry.forum.monitoring;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.stereotype.Component;

import java.util.Properties;

/**
 * Redis缓存健康检查指示器
 * 自定义健康检查，显示Redis连接状态和缓存统计信息
 *
 * @author Poetry Forum Team
 * @since 2025-12-31
 */
@Slf4j
@Component
public class CacheHealthIndicator implements HealthIndicator {

    @Autowired(required = false)
    private RedisConnectionFactory redisConnectionFactory;

    @Override
    public Health health() {
        if (redisConnectionFactory == null) {
            return Health.down()
                    .withDetail("message", "Redis连接工厂未配置")
                    .build();
        }

        try {
            // 获取Redis连接信息
            org.springframework.data.redis.connection.RedisConnection connection = redisConnectionFactory.getConnection();
            Properties info = connection.info("server");

            // 获取数据库大小
            Long dbSize = connection.dbSize();

            // 构建健康信息
            return Health.up()
                    .withDetail("redis_version", info.getProperty("redis_version"))
                    .withDetail("uptime_in_days", info.getProperty("uptime_in_days"))
                    .withDetail("connected_clients", info.getProperty("connected_clients"))
                    .withDetail("used_memory_human", info.getProperty("used_memory_human"))
                    .withDetail("total_connections_received", info.getProperty("total_connections_received"))
                    .withDetail("total_commands_processed", info.getProperty("total_commands_processed"))
                    .withDetail("db_size", dbSize)
                    .withDetail("cache_status", "available")
                    .withDetail("message", "Redis缓存服务正常运行")
                    .build();

        } catch (Exception e) {
            log.error("Redis健康检查失败", e);
            return Health.down()
                    .withDetail("error", e.getClass().getSimpleName())
                    .withDetail("message", "Redis缓存服务不可用: " + e.getMessage())
                    .build();
        }
    }
}
