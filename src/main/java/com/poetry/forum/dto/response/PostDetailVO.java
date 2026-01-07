package com.poetry.forum.dto.response;

import com.poetry.forum.dto.response.base.AuthorVO;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 帖子详情返回VO
 */
@Data
public class PostDetailVO {

    /**
     * 帖子ID
     */
    private Long id;

    /**
     * 标题
     */
    private String title;

    /**
     * 内容
     */
    private String content;

    /**
     * 类型
     */
    private String type;

    /**
     * 图片URLs
     */
    private List<String> images;

    /**
     * 标签
     */
    private List<String> tags;

    /**
     * 作者信息
     */
    private AuthorVO author;

    /**
     * 是否精华
     */
    private Integer isPinned;

    /**
     * 是否置顶
     */
    private Integer isTop;

    /**
     * 统计数据
     */
    private Integer likeCount;
    private Integer commentCount;
    private Integer viewCount;
    private Integer shareCount;

    /**
     * 当前用户是否点赞
     */
    private Boolean liked;

    /**
     * 最后评论时间
     */
    private LocalDateTime lastCommentAt;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
