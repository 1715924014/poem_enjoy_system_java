package com.poetry.forum.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poetry.forum.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 评论Mapper接口
 */
@Mapper
public interface CommentMapper extends BaseMapper<Comment> {

    /**
     * 增加点赞数
     */
    void incrementLikeCount(@Param("commentId") Long commentId);

    /**
     * 减少点赞数
     */
    void decrementLikeCount(@Param("commentId") Long commentId);
}
