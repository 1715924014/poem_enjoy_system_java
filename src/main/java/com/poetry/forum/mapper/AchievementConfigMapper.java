package com.poetry.forum.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poetry.forum.entity.AchievementConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 成就配置Mapper接口
 */
@Mapper
public interface AchievementConfigMapper extends BaseMapper<AchievementConfig> {

    /**
     * 查询所有启用的成就配置
     * 注意: 现有数据库没有is_enabled和sort_order字段,使用level排序
     */
    @Select("SELECT * FROM achievement_config ORDER BY level ASC, id ASC")
    List<AchievementConfig> selectEnabled();

    /**
     * 按类型查询成就配置
     * 注意: 现有数据库没有is_enabled和sort_order字段
     */
    @Select("SELECT * FROM achievement_config WHERE type = #{type} ORDER BY level ASC, id ASC")
    List<AchievementConfig> selectByType(@Param("type") String type);
}
