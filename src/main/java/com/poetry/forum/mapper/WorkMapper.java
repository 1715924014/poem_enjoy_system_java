package com.poetry.forum.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poetry.forum.entity.Work;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 作品Mapper接口
 */
@Mapper
public interface WorkMapper extends BaseMapper<Work> {

    /**
     * 增加浏览数
     */
    void incrementViewCount(@Param("workId") Long workId);

    /**
     * 查询用户已发布作品数
     */
    int countPublishedWorks(@Param("userId") Long userId);
}
