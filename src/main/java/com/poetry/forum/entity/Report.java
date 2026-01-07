package com.poetry.forum.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 举报实体类
 *
 * @author Poetry Forum Team
 * @since 2025-12-31
 */
@Data
@TableName("report")
public class Report implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 举报ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 举报人ID
     */
    private Long userId;

    /**
     * 举报对象类型: post-帖子 work-作品 comment-评论 user-用户
     */
    private String targetType;

    /**
     * 举报对象ID
     */
    private Long targetId;

    /**
     * 举报原因: spam-垃圾信息 illegal-违法内容 abuse-辱骂 other-其他
     */
    private String reason;

    /**
     * 举报描述
     */
    private String description;

    /**
     * 处理状态: pending-待处理 processing-处理中 resolved-已处理 rejected-已驳回
     */
    private String status;

    /**
     * 处理人ID
     */
    private Long handlerId;

    /**
     * 处理结果
     */
    private String handleResult;

    /**
     * 处理时间
     */
    private LocalDateTime handledAt;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
