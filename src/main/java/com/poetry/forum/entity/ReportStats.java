package com.poetry.forum.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 举报统计实体类
 *
 * @author Poetry Forum Team
 * @since 2025-12-31
 */
@Data
@TableName("report_stats")
public class ReportStats implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 举报对象类型
     */
    private String targetType;

    /**
     * 举报对象ID
     */
    private Long targetId;

    /**
     * 举报次数
     */
    private Integer reportCount;

    /**
     * 待处理次数
     */
    private Integer pendingCount;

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
