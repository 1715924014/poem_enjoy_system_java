package com.poetry.forum.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poetry.forum.entity.LoginStreak;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 连续登录Mapper接口
 * 注意: 实际表结构每个用户只有一条记录,包含current_streak和max_streak
 */
@Mapper
public interface LoginStreakMapper extends BaseMapper<LoginStreak> {

    /**
     * 查询用户的登录记录
     * 注意: 每个用户只有一条记录
     */
    @Select("SELECT * FROM login_streak WHERE user_id = #{userId}")
    LoginStreak selectByUserId(@Param("userId") Long userId);
}
