package com.poetry.forum.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poetry.forum.entity.UserLevelConfig;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户等级配置Mapper接口
 *
 * @author Poetry Forum Team
 * @since 2025-12-29
 */
@Mapper
public interface UserLevelConfigMapper extends BaseMapper<UserLevelConfig> {
}