package com.psychological.common.api.feign;

import com.psychological.common.api.dto.UserInfoDTO;
import com.psychological.common.api.dto.UserRegisterDTO;
import com.psychological.common.api.dto.UserUpdateDTO;
import com.psychological.common.web.enums.RoleEnum;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "pmp-auth", contextId = "userRemoteService", path = "/user")
public interface UserRemoteService {

    @PostMapping("/register")
    List<Long> registerUsers(@RequestBody List<UserRegisterDTO> dtoList, @RequestParam("role") RoleEnum role);

    @PutMapping("/") // 加上明确的路径
    void updateUsers(@RequestBody List<UserUpdateDTO> dtoList, @RequestParam("role") RoleEnum role);

    @DeleteMapping
    void deleteUsers(@RequestBody List<Long> ids, @RequestParam("role")  RoleEnum role);

    @GetMapping("/info")
    UserInfoDTO getCurrentUserInfo();

    @PostMapping("/info/batch")
    List<UserInfoDTO> getUsersByIds(@RequestBody List<Long> ids);

    @GetMapping("/info/account/{account}")
    UserInfoDTO getUserByAccount(@PathVariable("account") String account);
}

