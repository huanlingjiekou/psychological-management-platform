package com.psychological.pmpauth.config;

import com.psychological.pmpauth.domain.vo.MenuVO;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;

@Data
@Configuration
@ConfigurationProperties(prefix = "menu")
public class MenuProperties {

    private List<MenuVO> schoolAdmin;

    private List<MenuVO> counselor;

    private List<MenuVO> student;

    public List<MenuVO> getMenusByRoleKey(String roleKey) {
        return switch (roleKey.toLowerCase()) {
            case "school-admin" -> schoolAdmin;
            case "counselor" -> counselor;
            case "student" -> student;
            default -> List.of();
        };
    }
}
