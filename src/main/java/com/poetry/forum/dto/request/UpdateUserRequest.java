package com.poetry.forum.dto.request;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.poetry.forum.common.GenderDeserializer;
import lombok.Data;

import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 更新用户信息请求DTO
 *
 * @author Poetry Forum Team
 * @since 2025-12-29
 */
@Data
public class UpdateUserRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户昵称
     */
    @Size(max = 50, message = "昵称长度不能超过50个字符")
    private String username;

    /**
     * 头像URL
     */
    private String avatar;

    /**
     * 性别：0-未知 1-男 2-女
     * 支持格式：
     * - 数字: 0, 1, 2
     * - 字符串: "unknown", "male", "female" (会自动转换)
     */
    @JsonDeserialize(using = GenderDeserializer.class)
    private Integer gender;

    /**
     * 地理位置
     */
    @Size(max = 100, message = "地理位置长度不能超过100个字符")
    private String location;

    /**
     * 个人简介
     */
    @Size(max = 200, message = "个人简介长度不能超过200个字符")
    private String bio;
}