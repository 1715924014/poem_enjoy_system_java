package com.poetry.forum.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poetry.forum.entity.UserActivity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户动态Mapper接口
 */
@Mapper
public interface UserActivityMapper extends BaseMapper<UserActivity> {

    /**
     * 查询用户的动态列表
     */
    @Select("SELECT * FROM user_activity WHERE user_id = #{userId} ORDER BY created_at DESC LIMIT #{limit}")
    List<UserActivity> selectByUserId(@Param("userId") Long userId, @Param("limit") Integer limit);

    /**
     * 查询全站动态
     */
    @Select("SELECT * FROM user_activity ORDER BY created_at DESC LIMIT #{limit}")
    List<UserActivity> selectRecent(@Param("limit") Integer limit);

    /**
     * 按类型查询动态
     */
    @Select("SELECT * FROM user_activity WHERE activity_type = #{type} ORDER BY created_at DESC LIMIT #{limit}")
    List<UserActivity> selectByType(@Param("type") String type, @Param("limit") Integer limit);
}
