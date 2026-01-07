package com.poetry.forum.dto.response;

import lombok.Data;

/**
 * 词牌VO
 */
@Data
public class CipaiVO {
    private Integer id;
    private String name;
    private String alias;
    private Integer wordCount;
    private String description;
    private String pattern;
    private String example;
}
