package com.poetry.forum.dto.response;

import com.poetry.forum.dto.response.base.AuthorVO;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 帖子列表返回VO
 */
@Data
public class PostListVO {

    /**
     * 帖子ID
     */
    private Long id;

    /**
     * 标题
     */
    private String title;

    /**
     * 内容(截取)
     */
    private String content;

    /**
     * 类型
     */
    private String type;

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

    /**
     * 最后评论时间
     */
    private LocalDateTime lastCommentAt;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}
