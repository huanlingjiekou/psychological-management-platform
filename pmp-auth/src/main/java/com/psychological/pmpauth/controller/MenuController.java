package com.psychological.pmpauth.controller;

import com.psychological.common.web.enums.RoleEnum;
import com.psychological.common.web.util.UserContext;
import com.psychological.pmpauth.domain.vo.MenuVO;
import com.psychological.pmpauth.service.IMenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "菜单管理")
@RestController
@RequestMapping("/menu")
@RequiredArgsConstructor
public class MenuController {

    private final IMenuService menuService;

    @Operation(summary = "获取当前用户菜单")
    @GetMapping("/current")
    public List<MenuVO> getCurrentUserMenus() {
        RoleEnum role = RoleEnum.of(UserContext.getRoleId());
        return menuService.getMenusByRole(role);
    }
}
