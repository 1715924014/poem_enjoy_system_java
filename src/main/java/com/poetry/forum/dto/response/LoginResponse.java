package com.poetry.forum.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 登录响应DTO
 *
 * @author Poetry Forum Team
 * @since 2025-12-29
 */
@Data
public class LoginResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 访问令牌
     */
    private String accessToken;

    /**
     * 刷新令牌
     */
    private String refreshToken;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户昵称
     */
    private String username;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 用户等级
     */
    private Integer level;

    /**
     * 等级名称
     */
    private String levelName;

    /**
     * 经验值
     */
    private Integer exp;

    /**
     * 是否新用户
     */
    private Boolean isNewUser;

    /**
     * Token过期时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expiresAt;

    /**
     * 扩展信息
     */
    private Map<String, Object> extra = new HashMap<>();

    public void putExtra(String key, Object value) {
        if (this.extra == null) {
            this.extra = new HashMap<>();
        }
        this.extra.put(key, value);
    }
}