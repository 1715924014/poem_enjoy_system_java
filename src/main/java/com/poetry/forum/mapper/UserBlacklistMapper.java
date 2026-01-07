package com.poetry.forum.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poetry.forum.entity.UserBlacklist;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户黑名单Mapper接口
 */
@Mapper
public interface UserBlacklistMapper extends BaseMapper<UserBlacklist> {

    /**
     * 查询用户的黑名单列表
     */
    @Select("SELECT * FROM user_blacklist WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<UserBlacklist> selectByUserId(@Param("userId") Long userId);

    /**
     * 检查是否在黑名单中
     */
    @Select("SELECT * FROM user_blacklist WHERE user_id = #{userId} AND blocked_user_id = #{blockedUserId} LIMIT 1")
    UserBlacklist selectByUserAndBlockedUser(@Param("userId") Long userId, @Param("blockedUserId") Long blockedUserId);

    /**
     * 统计拉黑数
     */
    @Select("SELECT COUNT(*) FROM user_blacklist WHERE user_id = #{userId}")
    Integer countByUserId(@Param("userId") Long userId);
}
