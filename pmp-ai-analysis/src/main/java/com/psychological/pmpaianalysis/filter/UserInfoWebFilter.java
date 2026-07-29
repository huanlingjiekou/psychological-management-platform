package com.psychological.pmpaianalysis.filter;

import com.psychological.pmpaianalysis.context.UserContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

/**
 * 用户信息 WebFilter（WebFlux）
 * 从请求头提取 X-User-Id 和 X-Role，存入 exchange attributes
 */
@Component
@Order(-1)
public class UserInfoWebFilter implements WebFilter {

    private static final Logger log = LoggerFactory.getLogger(UserInfoWebFilter.class);

    public static final String ATTR_USER_CONTEXT = "userContext";

    private static final String HEADER_USER_ID = "X-User-Id";
    private static final String HEADER_ROLE_ID = "X-Role";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String userIdStr = request.getHeaders().getFirst(HEADER_USER_ID);
        String roleIdStr = request.getHeaders().getFirst(HEADER_ROLE_ID);

        if (userIdStr != null && !userIdStr.trim().isEmpty()) {
            try {
                Long userId = Long.parseLong(userIdStr.trim());
                Long roleId = null;
                if (roleIdStr != null && !roleIdStr.trim().isEmpty()) {
                    roleId = Long.parseLong(roleIdStr.trim());
                }
                exchange.getAttributes().put(ATTR_USER_CONTEXT, new UserContext(userId, roleId));
                log.debug("用户信息已注入: userId={}, roleId={}", userId, roleId);
            } catch (NumberFormatException e) {
                log.warn("用户ID或角色ID格式错误: userId={}, roleId={}", userIdStr, roleIdStr);
            }
        }

        return chain.filter(exchange);
    }

    /**
     * 从 exchange 提取用户上下文
     */
    public static UserContext fromExchange(ServerWebExchange exchange) {
        return (UserContext) exchange.getAttribute(ATTR_USER_CONTEXT);
    }
}
