package com.poetry.forum.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poetry.forum.entity.Poem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 诗词Mapper接口
 */
@Mapper
public interface PoemMapper extends BaseMapper<Poem> {

    /**
     * 增加浏览数
     * @param poemId 诗词ID
     */
    void incrementViewCount(@Param("poemId") Long poemId);

    /**
     * 增加收藏数
     * @param poemId 诗词ID
     */
    void incrementCollectCount(@Param("poemId") Long poemId);

    /**
     * 减少收藏数
     * @param poemId 诗词ID
     */
    void decrementCollectCount(@Param("poemId") Long poemId);
}
