package com.psychological.common.satoken.gateway.config;

import com.psychological.common.satoken.gateway.filter.GatewaySecurityFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Sa-Token 网关安全配置
 */
@Configuration
public class SaTokenGatewayConfig {

    /**
     * 注册网关安全过滤器
     */
    @Bean
    public GatewaySecurityFilter gatewaySecurityFilter() {
        return new GatewaySecurityFilter();
    }
}
