package com.psychological.common.satoken.gateway.filter;

import cn.dev33.satoken.reactor.context.SaReactorSyncHolder;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.json.JSONUtil;
import com.psychological.common.satoken.gateway.config.SecurityBlacklistProperties;
import com.psychological.common.satoken.gateway.config.SecurityWhitelistProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class GatewaySecurityFilter implements GlobalFilter, Ordered {

    @Autowired
    private SecurityWhitelistProperties securityWhitelistProperties;

    @Autowired
    private SecurityBlacklistProperties securityBlacklistProperties;

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // 【核心修复1】在过滤器最开始，手动将上下文写入 Sa-Token，解决响应式上下文丢失问题
        SaReactorSyncHolder.setContext(exchange);

        String requestPath = exchange.getRequest().getPath().value();
        log.debug("请求路径: {}", requestPath);

        // 1. 白名单：直接放行
        if (isInWhitelist(requestPath)) {
            log.debug("白名单路径，直接放行: {}", requestPath);
            return addHeadersAndContinue(exchange, chain, Map.of("X-Security-Whitelist", "true"));
        }

        // 2. 黑名单：必须登录认证
        if (isInBlacklist(requestPath)) {
            log.debug("黑名单路径，需要登录认证: {}", requestPath);
            try {
                // 检查是否登录
                if (!StpUtil.isLogin()) {
                    return buildUnauthorizedResponse(exchange);
                }

                // 获取登录 ID 和角色
                Object loginId = StpUtil.getLoginId();
                Long roleId = loadUserRole();

                return addHeadersAndContinue(exchange, chain, Map.of(
                        "X-User-Id", loginId.toString(),
                        "X-Role", roleId != null ? roleId.toString() : "",
                        "X-Security-Blacklist", "true"
                ));
            } catch (Exception e) {
                log.warn("黑名单路径认证失败: {}", e.getMessage());
                return buildUnauthorizedResponse(exchange);
            }
        }

        // 3. 其他路径：尝试解析认证，但统一允许放过
        log.debug("其他路径，尝试解析认证: {}", requestPath);
        try {
            if (StpUtil.isLogin()) {
                Object loginId = StpUtil.getLoginId();
                Long roleId = loadUserRole();
                return addHeadersAndContinue(exchange, chain, Map.of(
                        "X-User-Id", loginId.toString(),
                        "X-Role", roleId != null ? roleId.toString() : "",
                        "X-Security-Optional", "true"
                ));
            }
        } catch (Exception e) {
            // 发生异常（如上下文缺失）视为未登录，继续往下走
            log.debug("其他路径认证解析异常，视为未登录: {}", e);
        }

        // 未登录或解析失败，放行但不添加用户信息
        return addHeadersAndContinue(exchange, chain, Map.of("X-Security-Optional", "false"));
    }

    /**
     * 抽取的公共方法：添加请求头并继续执行过滤器链
     * 【核心修复2】在请求结束时，务必清理上下文，防止内存泄漏
     */
private Mono<Void> addHeadersAndContinue(ServerWebExchange exchange, GatewayFilterChain chain, Map<String, String> headers) {
    ServerWebExchange modifiedExchange = exchange.mutate()
            // 直接使用 setAll 接收普通的 Map
            .request(builder -> builder.headers(httpHeaders -> httpHeaders.setAll(headers)))
            .build();

    return chain.filter(modifiedExchange).doFinally(signalType -> SaReactorSyncHolder.clearContext());
}

    private Long loadUserRole() {
        try {
            Object role = StpUtil.getSession().get("role");
            if (role instanceof Long) {
                return (Long) role;
            }
            if (role instanceof Number) {
                return ((Number) role).longValue();
            }
        } catch (Exception e) {
            log.debug("获取用户角色失败: {}", e.getMessage());
        }
        return null;
    }

    private Mono<Void> buildUnauthorizedResponse(ServerWebExchange exchange) {
        // 返回 401 前也要记得清理上下文
        SaReactorSyncHolder.clearContext();

        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 401);
        result.put("message", "未登录或 Token 已过期");

        String body = JSONUtil.toJsonStr(result);
        return exchange.getResponse().writeWith(
                Mono.just(exchange.getResponse().bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8)))
        );
    }

    private boolean isInWhitelist(String path) {
        List<String> whitelistPaths = securityWhitelistProperties.getPaths();
        // 如果配置类没配，使用默认兜底路径
        if (whitelistPaths == null || whitelistPaths.isEmpty()) {
            whitelistPaths = List.of(
                    "/auth/login", "/auth/register", "/auth/captcha",
                    "/actuator/**", "/v3/api-docs/**", "/swagger-ui/**"
            );
        }
        for (String whitelistPath : whitelistPaths) {
            if (pathMatcher.match(whitelistPath, path)) {
                return true;
            }
        }
        return false;
    }

    private boolean isInBlacklist(String path) {
        List<String> blacklistPaths = securityBlacklistProperties.getPaths();
        // 如果配置类没配，使用默认兜底路径
        if (blacklistPaths == null || blacklistPaths.isEmpty()) {
            blacklistPaths = List.of("/api/admin/**", "/api/sensitive/**");
        }
        for (String blacklistPath : blacklistPaths) {
            if (pathMatcher.match(blacklistPath, path)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public int getOrder() {
        // 保证该过滤器在较前的位置执行
        return Ordered.HIGHEST_PRECEDENCE + 10;
    }
}