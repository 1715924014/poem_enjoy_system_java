package com.poetry.forum.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poetry.forum.entity.UserCollection;
import org.apache.ibatis.annotations.Mapper;

/**
 * 收藏Mapper接口
 */
@Mapper
public interface CollectionMapper extends BaseMapper<UserCollection> {
}
