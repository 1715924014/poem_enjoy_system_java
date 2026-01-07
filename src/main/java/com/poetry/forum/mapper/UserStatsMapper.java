package com.poetry.forum.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poetry.forum.entity.UserStats;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户统计Mapper接口
 *
 * @author Poetry Forum Team
 * @since 2025-12-29
 */
@Mapper
public interface UserStatsMapper extends BaseMapper<UserStats> {
}