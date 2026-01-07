package com.poetry.forum.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poetry.forum.entity.Report;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 举报Mapper
 *
 * @author Poetry Forum Team
 * @since 2025-12-31
 */
@Mapper
public interface ReportMapper extends BaseMapper<Report> {

    /**
     * 查询待处理的举报
     */
    @Select("SELECT * FROM report WHERE status = 'pending' ORDER BY created_at ASC")
    List<Report> selectPendingReports();

    /**
     * 统计对象的举报次数
     */
    @Select("SELECT COUNT(*) FROM report WHERE target_type = #{targetType} AND target_id = #{targetId}")
    Integer countByTarget(@Param("targetType") String targetType, @Param("targetId") Long targetId);

    /**
     * 查询用户是否已举报过该对象
     */
    @Select("SELECT * FROM report WHERE user_id = #{userId} AND target_type = #{targetType} AND target_id = #{targetId} LIMIT 1")
    Report selectByUserAndTarget(@Param("userId") Long userId,
                                   @Param("targetType") String targetType,
                                   @Param("targetId") Long targetId);
}
