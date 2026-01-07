package com.poetry.forum.dto.response.base;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 回复目标信息VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReplyToVO {

    /**
     * 回复的评论ID
     */
    private Long id;

    /**
     * 回复的用户名
     */
    private String username;
}
