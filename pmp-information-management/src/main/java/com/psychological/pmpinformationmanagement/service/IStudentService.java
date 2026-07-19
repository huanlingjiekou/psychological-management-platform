package com.psychological.pmpinformationmanagement.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.psychological.pmpinformationmanagement.domain.dto.StudentDetailDTO;
import com.psychological.pmpinformationmanagement.domain.po.Student;
import com.baomidou.mybatisplus.extension.service.IService;
import com.psychological.pmpinformationmanagement.domain.req.StudentRegisterRequest;
import com.psychological.pmpinformationmanagement.domain.req.StudentUpdateRequest;
import com.psychological.pmpinformationmanagement.domain.vo.SemesterVO;
import com.psychological.pmpinformationmanagement.domain.vo.SemesterListVO;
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

    void registerStudents(List<StudentRegisterRequest> requestList, List<Long> userIds);

    IPage<StudentVO> pageStudents(Integer page, Integer size, String studentNo, String studentName, Long classId, Boolean isKeyFocus);

    StudentInfoDTO getStudentInfoByUserId(Long userId);

    StudentVO getStudentInfo(Long userId);

    StudentDetailDTO getCurrentStudentDetail(String studentNo);

    SemesterWeekOptionVO getSemesterWeekOptions(String studentNo);

    StudentInfoDTO getStudentInfoDTO(String studentNo);

    /**
     * 设置/取消重点关注对象（同时更新历史记录标记）
     * @param studentNo 学号
     * @param isKeyFocus 是否为重点关注对象
     */
    void setKeyFocus(String studentNo, Boolean isKeyFocus);

    /**
     * 设置重点关注对象并标记历史记录
     * @param studentNo 学号
     * @param isKeyFocus 是否为重点关注对象
     */
    void updateKeyFocusWithHistory(String studentNo, Boolean isKeyFocus);

    StudentVO convertToVO(Student po);

    /**
     * 根据学号获取学生入学学期及其未来4年的学期列表
     * @param studentNo 学号
     * @return 学期列表包装VO
     */
    SemesterListVO getFutureSemestersByStudentNo(String studentNo);

    /**
     * 更新学生信息（仅本微服务字段）
     * @param studentNo 学号
     * @param request 更新请求
     * @return 更新后的学生VO
     */
    StudentVO updateStudent(String studentNo, StudentUpdateRequest request);

    /**
     * 删除学生
     * @param studentNo 学号
     */
    void deleteStudent(String studentNo);
}
