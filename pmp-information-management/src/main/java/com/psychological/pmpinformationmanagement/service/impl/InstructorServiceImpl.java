package com.psychological.pmpinformationmanagement.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.psychological.common.api.dto.UserInfoDTO;
import com.psychological.common.api.dto.UserRegisterDTO;
import com.psychological.common.api.feign.UserRemoteService;
import com.psychological.common.core.exception.ForbiddenException;
import com.psychological.common.core.exception.UnauthorizedException;
import com.psychological.common.persistence.UniqueNumberGenerator;
import com.psychological.common.web.annotation.RequireRole;
import com.psychological.common.web.enums.RoleEnum;
import com.psychological.common.web.util.UserContext;
import com.psychological.pmpinformationmanagement.domain.po.Instructor;
import com.psychological.pmpinformationmanagement.domain.req.InstructorRegisterRequest;
import com.psychological.pmpinformationmanagement.domain.req.InstructorUpdateRequest;
import com.psychological.pmpinformationmanagement.domain.vo.InstructorVO;
import com.psychological.common.api.dto.InstructorInfoDTO;
import com.psychological.pmpinformationmanagement.mapper.InstructorMapper;
import com.psychological.pmpinformationmanagement.service.IInstructorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 辅导员表 服务实现类
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-05-18
 */
@Service
@RequiredArgsConstructor
public class InstructorServiceImpl extends ServiceImpl<InstructorMapper, Instructor> implements IInstructorService {

    private final UniqueNumberGenerator uniqueNumberGenerator;
    private final UserRemoteService userRemoteService;

    @Override
    @Transactional
    @RequireRole(RoleEnum.SCHOOL_ADMIN)
    public void registerCounselors(List<InstructorRegisterRequest> requestList, List<Long> userIds) {
        List<Instructor> instructors = new java.util.ArrayList<>();
        for (int i = 0; i < requestList.size(); i++) {
            InstructorRegisterRequest req = requestList.get(i);
            Long userId = userIds.get(i);

            Instructor instructor = new Instructor();
            instructor.setUserId(userId);
            instructors.add(instructor);
        }

        saveBatch(instructors);
    }

    @Override
    public String generateInstructorNumber() {
        return uniqueNumberGenerator.generateInstructorNumber();
    }

    @Override
    public InstructorInfoDTO getInstructorInfoDTO() {

        UserInfoDTO currentUserInfo = userRemoteService.getCurrentUserInfo();
        if (currentUserInfo == null) {
            return null;
        }

        Instructor instructor = lambdaQuery()
                .eq(Instructor::getUserId, currentUserInfo.getId())
                .one();
        if (instructor == null) {
            return null;
        }
        InstructorInfoDTO dto = new InstructorInfoDTO();
        dto.setId(instructor.getId());
        dto.setUserId(instructor.getUserId());
        dto.setCreateTime(instructor.getCreateTime());

        // 从远程服务获取用户信息填充
        dto.setInstructorNo(currentUserInfo.getAccount());
        dto.setInstructorName(currentUserInfo.getRealName());
        dto.setPhoneNumber(currentUserInfo.getPhoneNumber());

        return dto;
    }

    @Override
    public InstructorVO convertToVO(Instructor po) {
        return convertToVO(po, new HashMap<>());
    }

    public InstructorVO convertToVO(Instructor po, Map<Long, UserInfoDTO> userInfoMap) {
        InstructorVO vo = new InstructorVO();
        vo.setUserId(po.getUserId());
        vo.setCreateTime(po.getCreateTime());

        // 从远程服务获取用户信息填充
        if (po.getUserId() != null && userInfoMap.containsKey(po.getUserId())) {
            UserInfoDTO userInfo = userInfoMap.get(po.getUserId());
            if (userInfo != null) {
                vo.setInstructorNo(userInfo.getAccount());
                vo.setInstructorName(userInfo.getRealName());
                vo.setPhoneNumber(userInfo.getPhoneNumber());
            }
        }

        return vo;
    }

    public Map<Long, UserInfoDTO> batchGetUserInfo(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return new HashMap<>();
        }
        List<UserInfoDTO> userInfoList = userRemoteService.getUsersByIds(userIds);
        Map<Long, UserInfoDTO> map = new HashMap<>();
        if (userInfoList != null) {
            for (UserInfoDTO dto : userInfoList) {
                if (dto != null && dto.getId() != null) {
                    map.put(dto.getId(), dto);
                }
            }
        }
        return map;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteInstructor(String instructorNo) {
        UserInfoDTO userInfo = userRemoteService.getUserByAccount(instructorNo);
        if (userInfo == null) {
            throw new com.psychological.common.core.exception.BadRequestException("辅导员不存在，编号：" + instructorNo);
        }

        Instructor instructor = lambdaQuery()
                .eq(Instructor::getUserId, userInfo.getId())
                .one();
        if (instructor == null) {
            throw new com.psychological.common.core.exception.BadRequestException("辅导员信息不存在，编号：" + instructorNo);
        }

        removeById(instructor.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateInstructor(String instructorNo, InstructorUpdateRequest request) {
        UserInfoDTO userInfo = userRemoteService.getUserByAccount(instructorNo);
        if (userInfo == null) {
            throw new com.psychological.common.core.exception.BadRequestException("辅导员不存在，编号：" + instructorNo);
        }

        com.psychological.common.api.dto.UserUpdateDTO userUpdateDTO = new com.psychological.common.api.dto.UserUpdateDTO();
        userUpdateDTO.setId(userInfo.getId());
        userUpdateDTO.setAccount(instructorNo);

        if (request.getInstructorName() != null && !request.getInstructorName().isEmpty()) {
            userUpdateDTO.setRealName(request.getInstructorName());
        }
        if (request.getPhoneNumber() != null) {
            userUpdateDTO.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getGender() != null) {
            userUpdateDTO.setGender(request.getGender() == 1
                    ? com.psychological.common.web.enums.GenderEnum.MALE
                    : com.psychological.common.web.enums.GenderEnum.FEMALE);
        }

        userRemoteService.updateUsers(List.of(userUpdateDTO), RoleEnum.COUNSELOR);
    }
}
