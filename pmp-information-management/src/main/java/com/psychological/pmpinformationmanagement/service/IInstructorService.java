package com.psychological.pmpinformationmanagement.service;

import com.psychological.pmpinformationmanagement.domain.po.Instructor;
import com.baomidou.mybatisplus.extension.service.IService;
import com.psychological.pmpinformationmanagement.domain.req.InstructorRegisterRequest;
import com.psychological.common.api.dto.InstructorInfoDTO;

import java.util.List;

/**
 * <p>
 * 辅导员表 服务类
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-05-18
 */
public interface IInstructorService extends IService<Instructor> {

    void registerCounselors(List<InstructorRegisterRequest> requestList);

    String generateInstructorNumber();

    InstructorInfoDTO getInstructorInfoDTO();
}
