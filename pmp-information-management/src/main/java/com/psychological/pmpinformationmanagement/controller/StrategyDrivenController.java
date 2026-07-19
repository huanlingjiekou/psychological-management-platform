package com.psychological.pmpinformationmanagement.controller;

import com.psychological.common.api.dto.UserInfoDTO;
import com.psychological.common.api.feign.UserRemoteService;
import com.psychological.common.web.enums.RoleEnum;
import com.psychological.pmpinformationmanagement.domain.req.BasePersonalUpdateRequest;
import com.psychological.pmpinformationmanagement.domain.req.StudentPersonalUpdateRequest;
import com.psychological.pmpinformationmanagement.strategy.PersonalInfoStrategy;
import com.psychological.pmpinformationmanagement.strategy.PersonalInfoStrategyFactory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "策略驱动接口")
@RestController
@RequestMapping("/strategyDriven")
@RequiredArgsConstructor
public class StrategyDrivenController {

    private final UserRemoteService userRemoteService;
    private final PersonalInfoStrategyFactory personalInfoStrategyFactory;

    @Operation(summary = "获取当前用户个人信息（根据角色返回不同VO）")
    @GetMapping("/personalInfo")
    public Object getPersonalInfo() {
        UserInfoDTO userInfoDTO = userRemoteService.getCurrentUserInfo();
        if (userInfoDTO == null) {
            return null;
        }

        RoleEnum role = RoleEnum.of(userInfoDTO.getRoleId());
        PersonalInfoStrategy<?, ?> strategy = personalInfoStrategyFactory.getStrategy(role);

        if (strategy == null) {
            return null;
        }

        return strategy.buildPersonalInfo(userInfoDTO);
    }

    @Operation(summary = "更新当前用户个人信息（根据角色接收不同Request）")
    @PutMapping("/personalInfo")
    public void updatePersonalInfo(@RequestBody BasePersonalUpdateRequest request) {
        UserInfoDTO userInfoDTO = userRemoteService.getCurrentUserInfo();
        if (userInfoDTO == null) {
            return;
        }

        RoleEnum role = RoleEnum.of(userInfoDTO.getRoleId());
        PersonalInfoStrategy<?, ?> strategy = personalInfoStrategyFactory.getStrategy(role);

        if (strategy == null) {
            return;
        }

        // 根据角色类型调用对应策略
        switch (role) {
            case STUDENT -> {
                StudentPersonalUpdateRequest studentRequest = (StudentPersonalUpdateRequest) request;
                ((PersonalInfoStrategy<?, StudentPersonalUpdateRequest>) strategy)
                        .updatePersonalInfo(userInfoDTO, studentRequest);
            }
            case COUNSELOR, SCHOOL_ADMIN -> {
                ((PersonalInfoStrategy<?, BasePersonalUpdateRequest>) strategy)
                        .updatePersonalInfo(userInfoDTO, request);
            }
        }
    }
}