package com.poetry.forum.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.poetry.forum.common.Constants;
import com.poetry.forum.entity.LoginHistory;
import com.poetry.forum.entity.User;
import com.poetry.forum.mapper.LoginHistoryMapper;
import com.poetry.forum.mapper.UserMapper;
import com.poetry.forum.service.LoginHistoryService;
import eu.bitwalker.useragentutils.UserAgent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;

/**
 * 登录历史服务实现类
 *
 * @author Poetry Forum Team
 * @since 2025-12-29
 */
@Slf4j
@Service
public class LoginHistoryServiceImpl implements LoginHistoryService {

    @Autowired
    private LoginHistoryMapper loginHistoryMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public void recordLogin(Long userId, String loginType, HttpServletRequest request) {
        try {
            LoginHistory loginHistory = buildLoginHistory(userId, loginType, request, 1);
            loginHistoryMapper.insert(loginHistory);

            // 更新用户最后登录时间
            User user = new User();
            user.setId(userId);
            user.setLastLoginAt(LocalDateTime.now());
            userMapper.updateById(user);

            log.info("记录登录成功: userId={}, loginType={}, ip={}",
                    userId, loginType, getClientIp(request));
        } catch (Exception e) {
            log.error("记录登录历史失败: userId={}", userId, e);
        }
    }

    @Override
    public void recordLoginFailure(String phone, String loginType, HttpServletRequest request) {
        try {
            // 根据手机号查询用户ID
            QueryWrapper<User> wrapper = new QueryWrapper<>();
            wrapper.eq("phone", phone);
            User user = userMapper.selectOne(wrapper);

            Long userId = user != null ? user.getId() : null;

            LoginHistory loginHistory = buildLoginHistory(userId, loginType, request, 0);
            loginHistoryMapper.insert(loginHistory);

            log.warn("记录登录失败: phone={}, loginType={}, ip={}",
                    phone, loginType, getClientIp(request));
        } catch (Exception e) {
            log.error("记录登录失败历史失败: phone={}", phone, e);
        }
    }

    /**
     * 构建登录历史对象
     *
     * @param userId     用户ID
     * @param loginType  登录类型
     * @param request    HttpServletRequest
     * @param status     状态
     * @return LoginHistory
     */
    private LoginHistory buildLoginHistory(Long userId, String loginType,
                                           HttpServletRequest request, Integer status) {
        LoginHistory loginHistory = new LoginHistory();
        loginHistory.setUserId(userId);
        loginHistory.setLoginType(loginType);
        loginHistory.setIp(getClientIp(request));
        loginHistory.setLocation(getLocationByIp(getClientIp(request)));
        loginHistory.setUserAgent(request.getHeader("User-Agent"));
        loginHistory.setDeviceType(parseDeviceType(request));
        loginHistory.setStatus(status);

        return loginHistory;
    }

    /**
     * 获取客户端IP
     *
     * @param request HttpServletRequest
     * @return IP地址
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }

        // 处理多级代理的情况
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }

        return ip;
    }

    /**
     * 根据IP获取地理位置(简化版)
     *
     * @param ip IP地址
     * @return 地理位置
     */
    private String getLocationByIp(String ip) {
        // TODO: 可以调用第三方IP定位API
        if ("127.0.0.1".equals(ip) || "0:0:0:0:0:0:0:1".equals(ip)) {
            return "本地";
        }
        return "未知";
    }

    /**
     * 解析设备类型
     *
     * @param request HttpServletRequest
     * @return 设备类型
     */
    private String parseDeviceType(HttpServletRequest request) {
        String userAgent = request.getHeader("User-Agent");
        if (StrUtil.isBlank(userAgent)) {
            return Constants.LoginType.PHONE; // 默认
        }

        try {
            UserAgent ua = UserAgent.parseUserAgentString(userAgent);
            switch (ua.getOperatingSystem().getDeviceType()) {
                case COMPUTER:
                    return "web";
                case MOBILE:
                    return ua.getOperatingSystem().getGroup().name().toLowerCase();
                default:
                    return "unknown";
            }
        } catch (Exception e) {
            return "unknown";
        }
    }
}