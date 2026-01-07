package com.poetry.forum.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poetry.forum.entity.UserFollow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户关注Mapper接口
 */
@Mapper
public interface UserFollowMapper extends BaseMapper<UserFollow> {

    /**
     * 查询用户的关注列表
     * 注意: 数据库字段为following_id
     */
    @Select("SELECT * FROM user_follow WHERE follower_id = #{userId} ORDER BY created_at DESC")
    List<UserFollow> selectFollowingByUserId(@Param("userId") Long userId);

    /**
     * 查询用户的粉丝列表
     * 注意: 数据库字段为following_id
     */
    @Select("SELECT * FROM user_follow WHERE following_id = #{userId} ORDER BY created_at DESC")
    List<UserFollow> selectFollowersByUserId(@Param("userId") Long userId);

    /**
     * 检查是否已关注
     * 注意: 数据库字段为following_id
     */
    @Select("SELECT * FROM user_follow WHERE follower_id = #{followerId} AND following_id = #{followeeId} LIMIT 1")
    UserFollow selectByFollowerAndFollowee(@Param("followerId") Long followerId, @Param("followeeId") Long followeeId);

    /**
     * 统计关注数
     */
    @Select("SELECT COUNT(*) FROM user_follow WHERE follower_id = #{userId}")
    Integer countFollowing(@Param("userId") Long userId);

    /**
     * 统计粉丝数
     * 注意: 数据库字段为following_id
     */
    @Select("SELECT COUNT(*) FROM user_follow WHERE following_id = #{userId}")
    Integer countFollowers(@Param("userId") Long userId);
}
