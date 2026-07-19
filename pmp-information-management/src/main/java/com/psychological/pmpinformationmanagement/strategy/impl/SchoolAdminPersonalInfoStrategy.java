package com.psychological.pmpinformationmanagement.strategy.impl;

import com.psychological.common.api.dto.UserInfoDTO;
import com.psychological.common.api.dto.UserUpdateDTO;
import com.psychological.common.api.feign.UserRemoteService;
import com.psychological.common.web.enums.GenderEnum;
import com.psychological.common.web.enums.RoleEnum;
import com.psychological.pmpinformationmanagement.domain.req.BasePersonalUpdateRequest;
import com.psychological.pmpinformationmanagement.domain.vo.PersonalSchoolAdminVO;
import com.psychological.pmpinformationmanagement.strategy.PersonalInfoStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collections;

@Component
@RequiredArgsConstructor
public class SchoolAdminPersonalInfoStrategy implements PersonalInfoStrategy<PersonalSchoolAdminVO, BasePersonalUpdateRequest> {

    private final UserRemoteService userRemoteService;

    @Override
    public PersonalSchoolAdminVO buildPersonalInfo(UserInfoDTO userInfoDTO) {
        PersonalSchoolAdminVO vo = new PersonalSchoolAdminVO();
        vo.setAccount(userInfoDTO.getAccount());
        vo.setRealName(userInfoDTO.getRealName());
        vo.setGender(userInfoDTO.getGender() == GenderEnum.MALE ? 1 : 0);
        vo.setPhoneNumber(userInfoDTO.getPhoneNumber());
        return vo;
    }

    @Override
    public void updatePersonalInfo(UserInfoDTO userInfoDTO, BasePersonalUpdateRequest request) {
        UserUpdateDTO userUpdateDTO = new UserUpdateDTO();
        userUpdateDTO.setId(userInfoDTO.getId());
        userUpdateDTO.setAccount(userInfoDTO.getAccount());
        userUpdateDTO.setPhoneNumber(request.getPhoneNumber());
        userRemoteService.updateUsers(Collections.singletonList(userUpdateDTO), RoleEnum.SCHOOL_ADMIN);
    }
}