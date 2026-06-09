package com.psychological.common.satoken.gateway.filter;

import cn.dev33.satoken.reactor.context.SaReactorSyncHolder;
import cn.dev33.satoken.stp.StpUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * 登录测试拦截器 - 用于测试 Sa-Token 登录信息获取功能
 */
@Slf4j

public class LoginTestFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String requestPath = exchange.getRequest().getPath().value();
        SaReactorSyncHolder.setContext(exchange);
        try {
            // 测试登录状态
            boolean isLogin = StpUtil.isLogin();
            log.info("=== LoginTestFilter ===");
            log.info("请求路径: {}", requestPath);
            log.info("是否登录: {}", isLogin);
            
            if (isLogin) {
                Object loginId = StpUtil.getLoginId();
                log.info("登录用户ID: {}", loginId);
                
                try {
                    Object role = StpUtil.getSession().get("role");
                    log.info("用户角色: {}", role);
                } catch (Exception e) {
                    log.debug("获取用户角色失败: {}", e.getMessage());
                }
            }
            
            log.info("=== LoginTestFilter End ===");
            
        } catch (Exception e) {
            log.error("LoginTestFilter 异常: {}", e.getMessage(), e);
        }
        
        // 继续执行后续过滤器
        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        // 设置较高优先级，在主过滤器之前执行
        return Ordered.HIGHEST_PRECEDENCE + 5;
    }
}
