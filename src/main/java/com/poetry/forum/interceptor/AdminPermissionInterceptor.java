package com.poetry.forum.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.poetry.forum.annotation.RequirePermission;
import com.poetry.forum.common.Result;
import com.poetry.forum.common.UserContext;
import com.poetry.forum.entity.User;
import com.poetry.forum.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;

/**
 * 管理员权限拦截器
 * 拦截带有@RequirePermission注解的接口,验证用户权限
 *
 * @author Poetry Forum Team
 * @since 2025-12-31
 */
@Component
@Slf4j
public class AdminPermissionInterceptor implements HandlerInterceptor {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 只处理方法处理器
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        RequirePermission requirePermission = handlerMethod.getMethodAnnotation(RequirePermission.class);

        // 没有注解,直接放行
        if (requirePermission == null) {
            return true;
        }

        // 获取当前用户ID
        Long userId = UserContext.getUserId();
        if (userId == null) {
            log.warn("权限验证失败: 未登录");
            sendErrorResponse(response, "请先登录");
            return false;
        }

        // 查询用户信息
        User user = userMapper.selectById(userId);
        if (user == null) {
            log.warn("权限验证失败: 用户不存在, userId={}", userId);
            sendErrorResponse(response, "用户不存在");
            return false;
        }

        // 检查用户状态
        if (user.getStatus() == null || user.getStatus() == 0) {
            log.warn("权限验证失败: 用户已禁用, userId={}", userId);
            sendErrorResponse(response, "用户已禁用");
            return false;
        }

        // 获取用户角色
        String userRole = user.getRole();
        if (userRole == null || userRole.isEmpty()) {
            userRole = "user";
        }

        // 检查是否满足任一所需角色
        String[] requiredRoles = requirePermission.value();
        final String finalUserRole = userRole;
        boolean hasPermission = Arrays.stream(requiredRoles)
                .anyMatch(role -> role.equalsIgnoreCase(finalUserRole));

        if (!hasPermission) {
            log.warn("权限验证失败: 用户角色不满足要求, userId={}, userRole={}, requiredRoles={}",
                    userId, userRole, Arrays.toString(requiredRoles));
            sendErrorResponse(response, "权限不足,需要" + Arrays.toString(requiredRoles) + "角色");
            return false;
        }

        log.debug("权限验证通过: userId={}, userRole={}, method={}",
                userId, userRole, handlerMethod.getMethod().getName());
        return true;
    }

    /**
     * 发送错误响应
     */
    private void sendErrorResponse(HttpServletResponse response, String message) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        Result<?> result = Result.error(message);
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}
