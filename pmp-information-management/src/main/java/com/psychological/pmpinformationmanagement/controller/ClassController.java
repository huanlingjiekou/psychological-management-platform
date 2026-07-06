package com.psychological.pmpinformationmanagement.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.psychological.common.api.dto.UserInfoDTO;
import com.psychological.common.api.feign.UserRemoteService;
import com.psychological.common.excel.ExcelUtils;
import com.psychological.common.core.exception.BadRequestException;
import com.psychological.pmpinformationmanagement.domain.dto.ClassExcelDTO;
import com.psychological.pmpinformationmanagement.domain.req.ClassRegisterRequest;
import com.psychological.pmpinformationmanagement.domain.vo.ClassImportPreviewVO;
import com.psychological.pmpinformationmanagement.domain.vo.ClassVO;
import com.psychological.pmpinformationmanagement.domain.vo.StudentVO;
import com.psychological.pmpinformationmanagement.service.IClassService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * <p>
 * 班级表 前端控制器
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-05-18
 */
@Tag(name = "班级管理")
@RestController
@RequestMapping("/class")
@RequiredArgsConstructor
@Slf4j
public class ClassController {

    private final IClassService classService;

    private final UserRemoteService userRemoteService;

    @Operation(summary = "查询班级列表")
    @GetMapping
    public List<ClassVO> list() {
        return classService.listForSelect();
    }

    @Operation(summary = "分页查询班级列表")
    @GetMapping("/page")
    public IPage<ClassVO> page(
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "size", defaultValue = "10") Integer size,
            @RequestParam(value = "classNumber", required = false) String classNumber,
            @RequestParam(value = "className", required = false) String className) {
        return classService.page(page, size, classNumber, className);
    }

    @Operation(summary = "新增班级")
    @PostMapping
    public ClassVO create(@RequestBody ClassRegisterRequest request) {
        return classService.createClass(request);
    }

    @Operation(summary = "编辑班级")
    @PutMapping("/{id}")
    public ClassVO update(@PathVariable("id") Long id, @RequestBody ClassRegisterRequest request) {
        return classService.updateClass(id, request);
    }

    @Operation(summary = "删除班级")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable("id") String id) {
        classService.removeById(id);
    }

    @Operation(summary = "获取班级学生列表")
    @GetMapping("/{id}/students")
    public IPage<StudentVO> getClassStudents(
            @PathVariable(value = "id") Long id,
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "size", defaultValue = "10") Integer size,
            @RequestParam(value = "studentNo", required = false) String studentNo,
            @RequestParam(value = "studentName", required = false) String studentName) {
        return classService.getClassStudents(page, size, id, studentNo, studentName);
    }

    @Operation(summary = "导入班级Excel（解析预览）")
    @PostMapping("/import/preview")
    public List<ClassImportPreviewVO> importClassPreview(@RequestParam("file") MultipartFile file) throws IOException {
        List<ClassExcelDTO> excelDTOList = ExcelUtils.read(file, ClassExcelDTO.class);
        
        return excelDTOList.stream().map(dto -> {
            ClassImportPreviewVO vo = new ClassImportPreviewVO();
            vo.setClassName(dto.getClassName());
            vo.setInstructorNo(dto.getInstructorNo());
            
            if (dto.getInstructorNo() == null || dto.getInstructorNo().trim().isEmpty()) {
                vo.setInstructorExists(true);
                vo.setErrorMessage(null);
                return vo;
            }
            
            try {
                UserInfoDTO userInfo = userRemoteService.getUserByAccount(dto.getInstructorNo());
                if (userInfo != null) {
                    vo.setInstructorName(userInfo.getRealName());
                    vo.setInstructorPhone(userInfo.getPhoneNumber());
                    vo.setInstructorExists(true);
                    vo.setErrorMessage(null);
                } else {
                    vo.setInstructorExists(false);
                    vo.setErrorMessage("辅导员编号 " + dto.getInstructorNo() + " 不存在");
                }
            } catch (Exception e) {
                log.error("查询辅导员信息失败，编号: {}", dto.getInstructorNo(), e);
                vo.setInstructorExists(false);
                vo.setErrorMessage("查询辅导员信息失败: " + e.getMessage());
            }
            
            return vo;
        }).toList();
    }

    @Operation(summary = "确认导入班级数据")
    @PostMapping("/import/confirm")
    public List<ClassVO> importClasses(@RequestBody List<ClassRegisterRequest> requestList) {
        for (ClassRegisterRequest request : requestList) {
            if (request.getInstructorNo() != null && !request.getInstructorNo().trim().isEmpty()) {
                UserInfoDTO userInfo = userRemoteService.getUserByAccount(request.getInstructorNo());
                if (userInfo == null) {
                    throw new BadRequestException("辅导员编号 " + request.getInstructorNo() + " 不存在，无法导入");
                }
            }
        }
        
        return requestList.stream()
                .map(classService::createClass)
                .toList();
    }
}
