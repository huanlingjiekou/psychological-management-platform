package com.psychological.pmpauth.controller;

import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import com.psychological.common.api.req.LoginRequest;
import com.psychological.pmpauth.domain.dto.UserDTO;
import com.psychological.pmpauth.service.IUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "认证管理")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final IUserService userService;

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public SaTokenInfo login(@RequestBody LoginRequest loginRequest) {
        userService.login(loginRequest.account,loginRequest.password);

        return StpUtil.getTokenInfo();
    }

    @Operation(summary = "刷新 Token")
    @PostMapping("/refresh")
    public SaTokenInfo refreshToken() {
        return StpUtil.getTokenInfo();
    }

    @Operation(summary = "用户登出")
    @PostMapping("/logout")
    public void logout() {
        StpUtil.logout();
    }

    @Operation(summary = "获取当前用户信息")
    @PostMapping("/info")
    public UserDTO getInfo() {
        return userService.getCurrentUserInfo();
    }
}
