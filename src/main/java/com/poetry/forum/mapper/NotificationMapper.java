package com.poetry.forum.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poetry.forum.entity.Notification;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 通知Mapper接口
 * 注意: 数据库字段为user_id(receiverId), related_type(entityType), related_id(entityId)
 */
@Mapper
public interface NotificationMapper extends BaseMapper<Notification> {

    /**
     * 查询用户的通知列表
     * 注意: 数据库字段为user_id
     */
    @Select("SELECT * FROM notification WHERE user_id = #{userId} ORDER BY is_read ASC, created_at DESC LIMIT #{limit}")
    List<Notification> selectByUserId(@Param("userId") Long userId, @Param("limit") Integer limit);

    /**
     * 统计未读通知数
     * 注意: 数据库字段为user_id
     */
    @Select("SELECT COUNT(*) FROM notification WHERE user_id = #{userId} AND is_read = 0")
    Integer countUnread(@Param("userId") Long userId);

    /**
     * 标记通知为已读
     * 注意: 数据库字段为user_id
     */
    @Update("UPDATE notification SET is_read = 1, updated_at = NOW() WHERE id = #{id} AND user_id = #{userId}")
    int markAsRead(@Param("id") Long id, @Param("userId") Long userId);

    /**
     * 标记所有通知为已读
     * 注意: 数据库字段为user_id
     */
    @Update("UPDATE notification SET is_read = 1, updated_at = NOW() WHERE user_id = #{userId} AND is_read = 0")
    int markAllAsRead(@Param("userId") Long userId);
}
