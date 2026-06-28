package com.psychological.pmpinformationmanagement.strategy.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.psychological.common.api.dto.UserInfoDTO;
import com.psychological.common.api.dto.UserUpdateDTO;
import com.psychological.common.api.feign.UserRemoteService;
import com.psychological.common.web.enums.GenderEnum;
import com.psychological.common.web.enums.RoleEnum;
import com.psychological.pmpinformationmanagement.domain.po.Instructor;
import com.psychological.pmpinformationmanagement.domain.req.BasePersonalUpdateRequest;
import com.psychological.pmpinformationmanagement.domain.vo.PersonalInstructorVO;
import com.psychological.pmpinformationmanagement.mapper.InstructorMapper;
import com.psychological.pmpinformationmanagement.strategy.PersonalInfoStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collections;

@Component
@RequiredArgsConstructor
public class CounselorPersonalInfoStrategy implements PersonalInfoStrategy<PersonalInstructorVO, BasePersonalUpdateRequest> {

    private final InstructorMapper instructorMapper;
    private final UserRemoteService userRemoteService;

    @Override
    public PersonalInstructorVO buildPersonalInfo(UserInfoDTO userInfoDTO) {
        Instructor instructor = instructorMapper.selectOne(
                new LambdaQueryWrapper<Instructor>()
                        .eq(Instructor::getInstructorNo, userInfoDTO.getAccount()));

        if (instructor == null) {
            return null;
        }

        PersonalInstructorVO vo = new PersonalInstructorVO();
        vo.setAccount(userInfoDTO.getAccount());
        vo.setRealName(userInfoDTO.getRealName());
        vo.setGender(userInfoDTO.getGender() == GenderEnum.MALE ? 1 : 0);
        vo.setPhoneNumber(userInfoDTO.getPhoneNumber());
        vo.setEmployeeId(userInfoDTO.getEmployeeId());

        return vo;
    }

    @Override
    public void updatePersonalInfo(UserInfoDTO userInfoDTO, BasePersonalUpdateRequest request) {
        UserUpdateDTO userUpdateDTO = new UserUpdateDTO();
        userUpdateDTO.setId(userInfoDTO.getId());
        userUpdateDTO.setAccount(userInfoDTO.getAccount());
        userUpdateDTO.setPhoneNumber(request.getPhoneNumber());
        userRemoteService.updateUsers(Collections.singletonList(userUpdateDTO), RoleEnum.COUNSELOR);
    }
}