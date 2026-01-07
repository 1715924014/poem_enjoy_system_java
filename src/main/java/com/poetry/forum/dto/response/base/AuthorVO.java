package com.poetry.forum.dto.response.base;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 作者信息VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthorVO {

    /**
     * 用户ID
     */
    private Long id;

    /**
     * 用户名
     */
    private String username;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 等级
     */
    private Integer level;
}
