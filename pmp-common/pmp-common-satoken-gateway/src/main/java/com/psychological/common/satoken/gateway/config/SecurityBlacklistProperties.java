package com.psychological.common.satoken.gateway.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Data
@Component
@ConfigurationProperties(prefix = "security.blacklist")
public class SecurityBlacklistProperties {
    private List<String> paths = new ArrayList<>();
}
