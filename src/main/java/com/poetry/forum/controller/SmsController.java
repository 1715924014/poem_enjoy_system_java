package com.poetry.forum.controller;

import com.poetry.forum.common.Result;
import com.poetry.forum.dto.request.SendSmsRequest;
import com.poetry.forum.service.SmsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

/**
 * 短信控制器
 *
 * @author Poetry Forum Team
 * @since 2025-12-29
 */
@Slf4j
@RestController
@RequestMapping("/auth/sms")
@Validated
public class SmsController {

    @Autowired
    private SmsService smsService;

    /**
     * 发送短信验证码
     *
     * @param request 请求
     * @return Result
     */
    @PostMapping("/send")
    public Result<Void> sendSms(@RequestBody @Valid SendSmsRequest request,
                                 HttpServletRequest httpRequest) {
        log.info("发送短信验证码请求: phone={}, type={}, ip={}",
                request.getPhone(), request.getType(), getClientIp(httpRequest));

        // 根据类型发送不同验证码
        switch (request.getType()) {
            case "login":
                smsService.sendLoginCode(request.getPhone());
                break;
            case "bind":
                smsService.sendBindCode(request.getPhone());
                break;
            default:
                return Result.error("验证码类型不正确");
        }

        return Result.success(null);
    }

    /**
     * 获取客户端IP
     *
     * @param request HttpServletRequest
     * @return IP地址
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}