package com.poetry.forum.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poetry.forum.entity.SensitiveWord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 敏感词Mapper
 *
 * @author Poetry Forum Team
 * @since 2025-12-31
 */
@Mapper
public interface SensitiveWordMapper extends BaseMapper<SensitiveWord> {
}
