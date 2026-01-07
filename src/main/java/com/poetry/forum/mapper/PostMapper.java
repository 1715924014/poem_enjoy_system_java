package com.poetry.forum.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poetry.forum.entity.Post;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 帖子Mapper接口
 */
@Mapper
public interface PostMapper extends BaseMapper<Post> {

    /**
     * 增加浏览数
     */
    void incrementViewCount(@Param("postId") Long postId);

    /**
     * 增加点赞数
     */
    void incrementLikeCount(@Param("postId") Long postId);

    /**
     * 减少点赞数
     */
    void decrementLikeCount(@Param("postId") Long postId);

    /**
     * 更新最后评论时间
     */
    void updateLastCommentAt(@Param("postId") Long postId, @Param("lastCommentAt") java.time.LocalDateTime lastCommentAt);

    /**
     * 减少评论数
     */
    void decrementCommentCount(@Param("postId") Long postId, @Param("count") Integer count);
}
