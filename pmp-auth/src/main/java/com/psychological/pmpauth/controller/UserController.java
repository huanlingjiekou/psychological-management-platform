package com.psychological.pmpauth.controller;

import com.psychological.common.api.dto.UserInfoDTO;
import com.psychological.common.api.dto.UserRegisterDTO;
import com.psychological.common.api.dto.UserUpdateDTO;
import com.psychological.common.web.enums.RoleEnum;
import com.psychological.pmpauth.domain.dto.UserDTO;
import com.psychological.pmpauth.service.IUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "用户管理")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final IUserService userService;

    @Operation(summary = "批量注册用户")
    @PostMapping("/register")
    public List<Long> registerUsers(
            @RequestBody List<UserRegisterDTO> dtoList,
            @Parameter(description = "注册角色 (COUNSELOR: 辅导员, STUDENT: 学生)")  @RequestParam("role") RoleEnum role) {
        return userService.registerUsers(dtoList, role);
    }

    @Operation(summary = "批量修改用户")
    @PutMapping
    public void updateUsers(
            @RequestBody @Valid List<UserUpdateDTO> dtoList,
            @Parameter(description = "用户角色 (COUNSELOR: 辅导员, STUDENT: 学生)") @RequestParam(value = "role") RoleEnum role) {
        userService.updateUsers(dtoList, role);
    }

    @Operation(summary = "批量删除用户")
    @DeleteMapping
    public void deleteUsers(
            @RequestBody List<Long> ids,
            @Parameter(description = "用户角色 (COUNSELOR: 辅导员, STUDENT: 学生)") @RequestParam(value = "role") RoleEnum role) {
        userService.deleteUsers(ids, role);
    }

    @Operation(summary = "获取当前用户信息（不含密码）")
    @GetMapping("/info")
    public UserInfoDTO getCurrentUserInfo() {
        return userService.getCurrentUserInfoDTO();
    }

    @Operation(summary = "根据用户ID列表批量获取用户信息")
    @PostMapping("/info/batch")
    public List<UserInfoDTO> getUsersByIds(@RequestBody List<Long> ids) {
        return userService.getUserInfoDTOsByIds(ids);
    }

    @Operation(summary = "根据账号获取用户信息")
    @GetMapping("/info/account/{account}")
    public UserInfoDTO getUserByAccount(@PathVariable("account") String account) {
        return userService.getUserInfoDTOByAccount(account);
    }
}
