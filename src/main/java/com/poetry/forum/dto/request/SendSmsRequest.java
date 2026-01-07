package com.poetry.forum.dto.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import java.io.Serializable;

/**
 * 发送短信请求DTO
 *
 * @author Poetry Forum Team
 * @since 2025-12-29
 */
@Data
public class SendSmsRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 手机号
     */
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /**
     * 类型：login-登录 bind-绑定
     */
    @NotBlank(message = "类型不能为空")
    private String type;
}