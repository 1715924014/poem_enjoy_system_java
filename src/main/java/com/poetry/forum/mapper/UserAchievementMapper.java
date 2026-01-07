package com.poetry.forum.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poetry.forum.entity.UserAchievement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户成就Mapper接口
 */
@Mapper
public interface UserAchievementMapper extends BaseMapper<UserAchievement> {

    /**
     * 查询用户的所有成就
     * 注意: MySQL 5.7不支持NULLS LAST语法,使用IFNULL替代
     */
    @Select("SELECT * FROM user_achievement WHERE user_id = #{userId} ORDER BY IFNULL(unlocked_at, '1970-01-01') DESC, created_at DESC")
    List<UserAchievement> selectByUserId(@Param("userId") Long userId);

    /**
     * 查询用户已解锁的成就
     */
    @Select("SELECT * FROM user_achievement WHERE user_id = #{userId} AND is_unlocked = true ORDER BY unlocked_at DESC")
    List<UserAchievement> selectUnlockedByUserId(@Param("userId") Long userId);

    /**
     * 查询用户的特定成就
     */
    @Select("SELECT * FROM user_achievement WHERE user_id = #{userId} AND achievement_id = #{achievementId} LIMIT 1")
    UserAchievement selectByUserAndAchievement(@Param("userId") Long userId, @Param("achievementId") Long achievementId);

    /**
     * 统计已解锁成就数
     */
    @Select("SELECT COUNT(*) FROM user_achievement WHERE user_id = #{userId} AND is_unlocked = true")
    Integer countUnlocked(@Param("userId") Long userId);
}
