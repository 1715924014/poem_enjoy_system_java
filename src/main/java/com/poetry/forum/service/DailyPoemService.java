package com.poetry.forum.service;

import com.poetry.forum.dto.response.DailyPoemVO;

/**
 * 每日一诗服务接口
 */
public interface DailyPoemService {

    /**
     * 获取今日推荐诗词
     * @return 每日一诗
     */
    DailyPoemVO getDailyPoem();
}
