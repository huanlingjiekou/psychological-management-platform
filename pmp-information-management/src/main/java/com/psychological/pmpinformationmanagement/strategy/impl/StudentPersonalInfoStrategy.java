package com.psychological.pmpinformationmanagement.strategy.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.psychological.common.api.dto.UserInfoDTO;
import com.psychological.common.api.dto.UserUpdateDTO;
import com.psychological.common.api.feign.UserRemoteService;
import com.psychological.common.web.enums.GenderEnum;
import com.psychological.common.web.enums.RoleEnum;
import com.psychological.pmpinformationmanagement.domain.po.Class;
import com.psychological.pmpinformationmanagement.domain.po.Semester;
import com.psychological.pmpinformationmanagement.domain.po.Student;
import com.psychological.pmpinformationmanagement.domain.req.StudentPersonalUpdateRequest;
import com.psychological.pmpinformationmanagement.domain.vo.PersonalStudentVO;
import com.psychological.pmpinformationmanagement.mapper.ClassMapper;
import com.psychological.pmpinformationmanagement.mapper.SemesterMapper;
import com.psychological.pmpinformationmanagement.mapper.StudentMapper;
import com.psychological.pmpinformationmanagement.strategy.PersonalInfoStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collections;

@Component
@RequiredArgsConstructor
public class StudentPersonalInfoStrategy implements PersonalInfoStrategy<PersonalStudentVO, StudentPersonalUpdateRequest> {

    private final StudentMapper studentMapper;
    private final ClassMapper classMapper;
    private final SemesterMapper semesterMapper;
    private final UserRemoteService userRemoteService;

    @Override
    public PersonalStudentVO buildPersonalInfo(UserInfoDTO userInfoDTO) {
        Student student = studentMapper.selectOne(
                new LambdaQueryWrapper<Student>()
                        .eq(Student::getStudentNo, userInfoDTO.getAccount()));

        if (student == null) {
            return null;
        }

        PersonalStudentVO vo = new PersonalStudentVO();
        vo.setAccount(userInfoDTO.getAccount());
        vo.setRealName(userInfoDTO.getRealName());
        vo.setGender(userInfoDTO.getGender() == GenderEnum.MALE ? 1 : 0);
        vo.setPhoneNumber(userInfoDTO.getPhoneNumber());
        vo.setStudentNo(student.getStudentNo());
        vo.setParentContact(student.getParentContact());

        if (student.getClassId() != null) {
            Class clazz = classMapper.selectById(student.getClassId());
            if (clazz != null) {
                vo.setClassName(clazz.getClassName());
            }
        }

        if (student.getSemesterId() != null) {
            Semester semester = semesterMapper.selectById(student.getSemesterId());
            if (semester != null) {
                vo.setEnrollmentTime(semester.getStartTime());
            }
        }

        return vo;
    }

    @Override
    public void updatePersonalInfo(UserInfoDTO userInfoDTO, StudentPersonalUpdateRequest request) {
        // 更新 user 表的 phoneNumber
        UserUpdateDTO userUpdateDTO = new UserUpdateDTO();
        userUpdateDTO.setId(userInfoDTO.getId());
        userUpdateDTO.setAccount(userInfoDTO.getAccount());
        userUpdateDTO.setPhoneNumber(request.getPhoneNumber());
        userRemoteService.updateUsers(Collections.singletonList(userUpdateDTO), RoleEnum.STUDENT);

        // 更新 student 表的 parentContact
        if (request.getParentContact() != null) {
            studentMapper.update(null,
                    new LambdaUpdateWrapper<Student>()
                            .eq(Student::getStudentNo, userInfoDTO.getAccount())
                            .set(Student::getParentContact, request.getParentContact()));
        }
    }
}