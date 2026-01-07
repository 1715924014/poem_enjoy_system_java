package com.poetry.forum.dto.response;

import com.poetry.forum.dto.response.base.AuthorVO;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 作品详情VO
 */
@Data
public class WorkDetailVO {
    private Long id;
    private String title;
    private String content;
    private String cipai;
    private String category;
    private String status;

    // 作者信息
    private AuthorVO author;

    // 统计信息
    private Integer likeCount;
    private Integer commentCount;
    private Integer collectCount;
    private Integer viewCount;

    // 用户交互状态
    private Boolean isLiked;
    private Boolean isCollected;

    private LocalDateTime createdAt;
    private LocalDateTime publishedAt;
    private LocalDateTime updatedAt;
}
