package com.psychological.pmpinformationmanagement.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.psychological.pmpinformationmanagement.domain.dto.StudentDetailDTO;
import com.psychological.pmpinformationmanagement.domain.po.Student;
import com.baomidou.mybatisplus.extension.service.IService;
import com.psychological.pmpinformationmanagement.domain.req.StudentRegisterRequest;
import com.psychological.pmpinformationmanagement.domain.vo.SemesterWeekOptionVO;
import com.psychological.pmpinformationmanagement.domain.vo.StudentVO;
import com.psychological.common.api.dto.StudentInfoDTO;

import java.util.List;

/**
 * <p>
 * 学生表 服务类
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-05-18
 */
public interface IStudentService extends IService<Student> {

    void registerStudents(List<StudentRegisterRequest> requestList);

    IPage<StudentVO> pageStudents(Integer page, Integer size, String studentNo, String studentName, Long classId, Boolean isKeyFocus);

    StudentInfoDTO getStudentInfoByUserId(Long userId);

    StudentVO getStudentInfo(Long userId);

    StudentDetailDTO getCurrentStudentDetail(String studentNo);

    SemesterWeekOptionVO getSemesterWeekOptions(String studentNo);

    StudentInfoDTO getStudentInfoDTO(String studentNo);

    void setKeyFocus(String studentNo, Boolean isKeyFocus);

    StudentVO convertToVO(Student po);
}
