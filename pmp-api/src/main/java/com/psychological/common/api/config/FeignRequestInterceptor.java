package com.psychological.common.api.config;

import cn.hutool.core.util.StrUtil;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Feign 请求拦截器，添加服务标识和用户信息请求头
 */
@Component
public class FeignRequestInterceptor implements RequestInterceptor {

    /**
     * Feign 请求标识头
     */
    public static final String FEIGN_REQUEST_HEADER = "X-Feign-Request";

    /**
     * 当前服务名称标识头
     */
    public static final String SERVICE_NAME_HEADER = "X-Service-Name";

    /**
     * 用户ID请求头
     */
    public static final String USER_ID_HEADER = "X-User-Id";

    /**
     * 角色ID请求头
     */
    public static final String ROLE_ID_HEADER = "X-Role";

    @Value("${spring.application.name}")
    private String applicationName;

    @Override
    public void apply(RequestTemplate template) {
        // 添加 Feign 请求标识
        template.header(FEIGN_REQUEST_HEADER, "true");
        // 添加当前服务名称
        template.header(SERVICE_NAME_HEADER, applicationName);

        // 从当前请求上下文获取用户信息并传递给下游服务
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                
                // 获取用户ID
                String userId = request.getHeader(USER_ID_HEADER);
                if (StrUtil.isNotBlank(userId)) {
                    template.header(USER_ID_HEADER, userId);
                }
                
                // 获取角色ID
                String roleId = request.getHeader(ROLE_ID_HEADER);
                if (StrUtil.isNotBlank(roleId)) {
                    template.header(ROLE_ID_HEADER, roleId);
                }
            }
        } catch (Exception e) {
            // 在非HTTP请求上下文中（如定时任务）可能获取不到，忽略即可
        }
    }
}
