package com.poetry.forum.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 评论列表返回结果
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommentListResult {

    /**
     * 评论列表(一级评论)
     */
    private List<CommentVO> records;

    /**
     * 总数(一级评论数)
     */
    private Long total;
}
