package com.poetry.forum;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 诗词赏析平台主启动类
 *
 * @author Poetry Forum Team
 * @since 2025-12-29
 */
@SpringBootApplication
@EnableScheduling
@MapperScan("com.poetry.forum.mapper")
public class PoetryForumApplication {

    public static void main(String[] args) {
        SpringApplication.run(PoetryForumApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("诗词赏析平台启动成功!");
        System.out.println("访问地址: http://localhost:8080");
        System.out.println("========================================\n");
    }

}