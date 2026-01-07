package com.poetry.forum.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poetry.forum.entity.SmsCode;
import org.apache.ibatis.annotations.Mapper;

/**
 * 短信验证码Mapper接口
 *
 * @author Poetry Forum Team
 * @since 2025-12-29
 */
@Mapper
public interface SmsCodeMapper extends BaseMapper<SmsCode> {
}