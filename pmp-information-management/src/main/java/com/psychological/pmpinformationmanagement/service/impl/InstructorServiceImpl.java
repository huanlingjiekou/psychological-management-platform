package com.psychological.pmpinformationmanagement.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.psychological.common.api.dto.UserInfoDTO;
import com.psychological.common.api.feign.UserRemoteService;
import com.psychological.common.core.exception.ForbiddenException;
import com.psychological.common.core.exception.UnauthorizedException;
import com.psychological.common.persistence.UniqueNumberGenerator;
import com.psychological.common.web.annotation.RequireRole;
import com.psychological.common.web.enums.RoleEnum;
import com.psychological.common.web.util.UserContext;
import com.psychological.pmpinformationmanagement.domain.po.Instructor;
import com.psychological.pmpinformationmanagement.domain.req.InstructorRegisterRequest;
import com.psychological.common.api.dto.InstructorInfoDTO;
import com.psychological.pmpinformationmanagement.mapper.InstructorMapper;
import com.psychological.pmpinformationmanagement.service.IInstructorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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
    public void registerCounselors(List<InstructorRegisterRequest> requestList) {
        List<Instructor> instructors = requestList.stream().map(req -> {
            Instructor instructor = new Instructor();
            // 使用Controller中已生成的编号
            instructor.setInstructorNo(req.getInstructorNo());
            instructor.setInstructorName(req.getInstructorName());
            instructor.setPhoneNumber(req.getPhoneNumber());
            return instructor;
        }).toList();

        saveBatch(instructors);
    }

    @Override
    public String generateInstructorNumber() {
        return uniqueNumberGenerator.generateInstructorNumber();
    }

    @Override
    public InstructorInfoDTO getInstructorInfoDTO() {

        UserInfoDTO currentUserInfo = userRemoteService.getCurrentUserInfo();
        Instructor instructor = lambdaQuery()
                .eq(Instructor::getInstructorNo,currentUserInfo.getAccount())
                .one();
        if (instructor == null) {
            return null;
        }
        InstructorInfoDTO dto = new InstructorInfoDTO();
        dto.setId(instructor.getId());
        dto.setInstructorNo(instructor.getInstructorNo());
        dto.setInstructorName(instructor.getInstructorName());
        dto.setPhoneNumber(instructor.getPhoneNumber());
        dto.setCreateTime(instructor.getCreateTime());

        return dto;
    }
}
