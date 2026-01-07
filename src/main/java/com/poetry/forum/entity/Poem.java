package com.poetry.forum.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 诗词实体类
 */
@Data
@TableName("poem")
public class Poem {

    /**
     * 诗词ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 诗题
     */
    private String title;

    /**
     * 作者
     */
    private String author;

    /**
     * 朝代
     */
    private String dynasty;

    /**
     * 诗词内容(多行文本)
     */
    private String content;

    /**
     * 译文
     */
    private String translation;

    /**
     * 赏析
     */
    private String appreciation;

    /**
     * 注释(JSON格式)
     */
    private String annotations;

    /**
     * 分类(如:五言绝句、七言律诗等)
     */
    private String category;

    /**
     * 主题(如:写景、思乡、送别等)
     */
    private String theme;

    /**
     * 标签(JSON数组)
     */
    private String tags;

    /**
     * 关键词(用于搜索)
     */
    private String keywords;

    /**
     * 难度等级(1-5)
     */
    private Integer difficulty;

    /**
     * 是否经典名作
     */
    private Integer isClassic;

    /**
     * 浏览数
     */
    private Integer viewCount;

    /**
     * 收藏数
     */
    private Integer collectCount;

    /**
     * 排序值
     */
    private Integer sortOrder;

    /**
     * 状态(1:正常, 0:删除)
     */
    private Integer status;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
