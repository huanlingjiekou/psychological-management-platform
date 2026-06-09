package com.psychological.common.web.interceptor;

import cn.hutool.core.util.StrUtil;
import com.psychological.common.web.util.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Enumeration;

@Slf4j
@Component
public class UserInfoInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String userIdStr = request.getHeader("X-User-Id");
        String roleIdStr = request.getHeader("X-Role");
        Enumeration<String> headerNames = request.getHeaderNames();



        if (StrUtil.isNotBlank(userIdStr)) {
            try {
                Long userId = Long.parseLong(userIdStr);
                Long roleId = StrUtil.isNotBlank(roleIdStr) ? Long.parseLong(roleIdStr) : null;
                UserContext.setUserId(userId);
                UserContext.setRoleId(roleId);
                log.debug("用户信息已注入 ThreadLocal: userId={}, roleId={}", userId, roleId);
            } catch (NumberFormatException e) {
                log.warn("X-User-Id 或 X-Role 格式错误: userId={}, roleId={}", userIdStr, roleIdStr);
            }
        }

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
        log.debug("ThreadLocal 用户信息已清理");
    }
}
