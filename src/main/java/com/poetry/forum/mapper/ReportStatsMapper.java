package com.poetry.forum.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poetry.forum.entity.ReportStats;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 举报统计Mapper
 *
 * @author Poetry Forum Team
 * @since 2025-12-31
 */
@Mapper
public interface ReportStatsMapper extends BaseMapper<ReportStats> {

    /**
     * 查询对象的统计信息
     */
    @Select("SELECT * FROM report_stats WHERE target_type = #{targetType} AND target_id = #{targetId}")
    ReportStats selectByTarget(@Param("targetType") String targetType, @Param("targetId") Long targetId);
}
