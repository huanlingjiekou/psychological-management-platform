package com.psychological.pmpinformationmanagement.controller;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.psychological.common.api.dto.AdditionalInfoOfKeyFocusDTO;
import com.psychological.common.api.dto.KeyFocusRequest;
import com.psychological.common.api.dto.StudentInfoDTO;
import com.psychological.common.api.dto.UserRegisterDTO;
import com.psychological.common.api.feign.KeyFocusRemoteService;
import com.psychological.common.api.feign.UserRemoteService;
import com.psychological.common.excel.ExcelUtils;
import com.psychological.common.web.enums.RoleEnum;
import com.psychological.common.web.util.UserContext;
import com.psychological.pmpinformationmanagement.domain.dto.StudentDetailDTO;
import com.psychological.pmpinformationmanagement.domain.dto.StudentExcelDTO;
import com.psychological.pmpinformationmanagement.domain.req.StudentRegisterRequest;
import com.psychological.pmpinformationmanagement.domain.req.StudentUpdateRequest;
import com.psychological.pmpinformationmanagement.domain.vo.StudentVO;
import com.psychological.pmpinformationmanagement.domain.vo.StudentDetailVO;
import com.psychological.pmpinformationmanagement.domain.vo.SemesterVO;
import com.psychological.pmpinformationmanagement.domain.vo.SemesterListVO;
import com.psychological.pmpinformationmanagement.domain.vo.SemesterWeekOptionVO;
import com.psychological.pmpinformationmanagement.service.IStudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * <p>
 * 学生表 前端控制器
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-05-18
 */
@Tag(name = "学生管理")
@RestController
@RequestMapping("/student")
@RequiredArgsConstructor
public class StudentController {

    private final IStudentService studentService;
    private final UserRemoteService userRemoteService;
    private final KeyFocusRemoteService keyFocusRemoteService;

    @Operation(summary = "注册学生")
    @PostMapping("/register")
    public List<Long> registerStudents(@RequestBody List<StudentRegisterRequest> requestList) {
        List<UserRegisterDTO> userDTOList = requestList.stream()
                .map(req -> {
                    UserRegisterDTO dto = new UserRegisterDTO();
                    dto.setAccount(req.getStudentNo());
                    dto.setPassword(req.getPassword());
                    dto.setRealName(req.getStudentName());
                    dto.setGender(req.getGender());
                    dto.setPhoneNumber(req.getPhoneNumber());
                    return dto;
                })
                .toList();

        List<Long> userIds = userRemoteService.registerUsers(userDTOList, RoleEnum.STUDENT);

        studentService.registerStudents(requestList, userIds);

        return userIds;
    }

    @Operation(summary = "分页查询学生列表")
    @GetMapping("/page")
    public IPage<StudentVO> page(
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "size", defaultValue = "10") Integer size,
            @RequestParam(value = "studentNo", required = false) String studentNo,
            @RequestParam(value = "studentName", required = false) String studentName,
            @RequestParam(value = "classId", required = false) Long classId,
            @RequestParam(value = "isKeyFocus", required = false) Boolean isKeyFocus) {
        return studentService.pageStudents(page, size, studentNo, studentName, classId, isKeyFocus);
    }

    @Operation(summary = "获取当前学生信息（前端VO）")
    @GetMapping("/info")
    public StudentVO getCurrentStudentInfo() {
        Long userId = UserContext.getUserId();
        return studentService.getStudentInfo(userId);
    }

    @Operation(summary = "获取当前学生信息（Feign调用DTO）")
    @GetMapping("/info/dto")
    public StudentInfoDTO getCurrentStudentInfoDTO() {
        Long userId = UserContext.getUserId();
        return studentService.getStudentInfoByUserId(userId);
    }

    @Operation(summary = "通过studentNo获取当前学生信息（Feign调用DTO）")
    @GetMapping("/info/dto/{studentNo}")
    public StudentInfoDTO getStudentInfoDTO(@PathVariable("studentNo") String studentNo) {
        return studentService.getStudentInfoDTO(studentNo);
    }

    @Operation(summary = "通过userId获取学生信息")
    @GetMapping("/info/user/{userId}")
    public StudentInfoDTO getStudentInfoByUserId(@PathVariable("userId") Long userId) {
        return studentService.getStudentInfoByUserId(userId);
    }

    @Operation(summary = "更新学生信息")
    @PutMapping("/{studentNo}")
    public StudentVO updateStudent(
            @PathVariable("studentNo") String studentNo,
            @RequestBody StudentUpdateRequest request) {
        return studentService.updateStudent(studentNo, request);
    }

    @Operation(summary = "删除学生")
    @DeleteMapping("/{studentNo}")
    public void deleteStudent(@PathVariable("studentNo") String studentNo) {
        studentService.deleteStudent(studentNo);
    }

    @Operation(summary = "获取学生详情")
    @GetMapping("/info/detail/{studentNo}")
    public StudentDetailVO getStudentDetail(@PathVariable(value = "studentNo") String studentNo) {
        StudentDetailDTO currentStudentDetail = studentService.getCurrentStudentDetail(studentNo);
        
        // 如果查询不到学生信息，返回空VO
        if (currentStudentDetail == null) {
            return new StudentDetailVO();
        }
        
        StudentDetailVO studentDetailVO = BeanUtil.toBean(currentStudentDetail, StudentDetailVO.class);

        // 如果是重点关注对象或有历史重点关注记录，获取附加信息
        if (Boolean.TRUE.equals(currentStudentDetail.getIsKeyFocus())
                || (currentStudentDetail.getIsHistoryKeyFocus() != null && currentStudentDetail.getIsHistoryKeyFocus() == 1)) {
            StudentInfoDTO studentInfoDTO = studentService.getStudentInfoDTO(studentNo);
            if (studentInfoDTO != null && studentInfoDTO.getId() != null) {
                AdditionalInfoOfKeyFocusDTO keyFocusInfo = keyFocusRemoteService.getByStudentId(studentInfoDTO.getId());
                studentDetailVO.setKeyFocusInfo(keyFocusInfo);
            }
        }

        return studentDetailVO;
    }

    @Operation(summary = "获取学期和周数选项")
    @GetMapping("/info/semester-week/{studentNo}")
    public SemesterWeekOptionVO getSemesterWeekOptions(@PathVariable(value = "studentNo") String studentNo) {
        return studentService.getSemesterWeekOptions(studentNo);
    }

    @Operation(summary = "获取学生入学学期及未来4年的学期列表")
    @GetMapping("/info/future-semesters/{studentNo}")
    public SemesterListVO getFutureSemesters(@PathVariable(value = "studentNo") String studentNo) {
        return studentService.getFutureSemestersByStudentNo(studentNo);
    }

    @Operation(summary = "设置重点关注对象并标记历史记录")
    @PostMapping("/key-focus/history")
    public void updateKeyFocusWithHistory(@RequestBody KeyFocusRequest request) {
        studentService.updateKeyFocusWithHistory(request.getStudentNo(), request.getIsKeyFocus());
    }

    @Operation(summary = "导入学生Excel（解析预览）")
    @PostMapping("/import/preview")
    public List<StudentExcelDTO> importStudentPreview(@RequestParam("file") MultipartFile file) throws IOException {
        return ExcelUtils.read(file, StudentExcelDTO.class);
    }

    @Operation(summary = "确认导入学生数据")
    @PostMapping("/import/confirm")
    public List<Long> importStudents(@RequestBody List<StudentRegisterRequest> requestList) {
        List<UserRegisterDTO> userDTOList = requestList.stream()
                .map(req -> {
                    UserRegisterDTO dto = new UserRegisterDTO();
                    dto.setAccount(req.getStudentNo());
                    dto.setPassword(req.getPassword());
                    dto.setRealName(req.getStudentName());
                    dto.setGender(req.getGender());
                    dto.setPhoneNumber(req.getPhoneNumber());
                    return dto;
                })
                .toList();

        List<Long> userIds = userRemoteService.registerUsers(userDTOList, RoleEnum.STUDENT);

        studentService.registerStudents(requestList, userIds);

        return userIds;
    }
}
