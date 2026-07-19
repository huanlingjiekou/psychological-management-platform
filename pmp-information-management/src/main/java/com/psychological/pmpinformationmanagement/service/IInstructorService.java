package com.psychological.pmpinformationmanagement.service;

import com.psychological.pmpinformationmanagement.domain.po.Instructor;
import com.baomidou.mybatisplus.extension.service.IService;
import com.psychological.pmpinformationmanagement.domain.req.InstructorRegisterRequest;
import com.psychological.pmpinformationmanagement.domain.req.InstructorUpdateRequest;
import com.psychological.common.api.dto.InstructorInfoDTO;
import com.psychological.pmpinformationmanagement.domain.vo.InstructorVO;

import java.util.List;
import java.util.Map;
import com.psychological.common.api.dto.UserInfoDTO;

/**
 * <p>
 * 辅导员表 服务类
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-05-18
 */
public interface IInstructorService extends IService<Instructor> {

    void registerCounselors(List<InstructorRegisterRequest> requestList, List<Long> userIds);

    String generateInstructorNumber();

    InstructorInfoDTO getInstructorInfoDTO();

    InstructorVO convertToVO(Instructor po);

    InstructorVO convertToVO(Instructor po, Map<Long, UserInfoDTO> userInfoMap);

    Map<Long, UserInfoDTO> batchGetUserInfo(List<Long> userIds);

    /**
     * 删除辅导员
     * @param instructorNo 辅导员编号
     */
    void deleteInstructor(String instructorNo);

    /**
     * 更新辅导员信息（user表字段）
     * @param instructorNo 辅导员编号
     * @param request 更新请求
     */
    void updateInstructor(String instructorNo, InstructorUpdateRequest request);
}
