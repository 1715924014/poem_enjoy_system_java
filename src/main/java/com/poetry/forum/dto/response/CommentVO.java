package com.poetry.forum.dto.response;

import com.poetry.forum.dto.response.base.AuthorVO;
import com.poetry.forum.dto.response.base.ReplyToVO;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 评论返回VO
 */
@Data
public class CommentVO {

    /**
     * 评论ID
     */
    private Long id;

    /**
     * 帖子ID
     */
    private Long postId;

    /**
     * 评论内容
     */
    private String content;

    /**
     * 图片URLs
     */
    private List<String> images;

    /**
     * 作者信息
     */
    private AuthorVO author;

    /**
     * 父评论ID
     */
    private Long parentId;

    /**
     * 回复目标信息
     */
    private ReplyToVO replyTo;

    /**
     * 点赞数
     */
    private Integer likeCount;

    /**
     * 当前用户是否点赞
     */
    private Boolean liked;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 子评论列表(二级评论)
     */
    private List<CommentVO> replies = new ArrayList<>();
}
