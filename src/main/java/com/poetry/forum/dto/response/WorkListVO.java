package com.poetry.forum.dto.response;

import com.poetry.forum.dto.response.base.AuthorVO;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 作品列表VO
 */
@Data
public class WorkListVO {
    private Long id;
    private String title;
    private String contentPreview;  // 内容预览(前100字)
    private String cipai;
    private String category;
    private String status;
    private AuthorVO author;
    private Integer likeCount;
    private Integer commentCount;
    private Integer collectCount;
    private Integer viewCount;
    private LocalDateTime publishedAt;
    private LocalDateTime createdAt;
}
