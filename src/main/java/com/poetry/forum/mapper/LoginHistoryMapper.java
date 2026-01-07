package com.poetry.forum.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poetry.forum.entity.LoginHistory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 登录历史Mapper接口
 *
 * @author Poetry Forum Team
 * @since 2025-12-29
 */
@Mapper
public interface LoginHistoryMapper extends BaseMapper<LoginHistory> {
}