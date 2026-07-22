package com.psychological.pmpinformationmanagement.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.psychological.common.api.dto.UserRegisterDTO;
import com.psychological.common.api.feign.UserRemoteService;
import com.psychological.common.excel.ExcelUtils;
import com.psychological.common.web.annotation.RequireRole;
import com.psychological.common.web.enums.RoleEnum;
import com.psychological.common.web.util.UserContext;
import com.psychological.pmpinformationmanagement.domain.dto.InstructorExcelDTO;
import com.psychological.pmpinformationmanagement.domain.po.Instructor;
import com.psychological.pmpinformationmanagement.domain.req.InstructorRegisterRequest;
import com.psychological.pmpinformationmanagement.domain.req.InstructorUpdateRequest;
import com.psychological.pmpinformationmanagement.domain.vo.InstructorVO;
import com.psychological.pmpinformationmanagement.service.IInstructorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Tag(name = "辅导员管理")
@RestController
@RequestMapping("/instructor")
@RequiredArgsConstructor
public class InstructorController {

    private final IInstructorService instructorService;
    private final UserRemoteService userRemoteService;

    @Operation(summary = "注册辅导员")
    @PostMapping("/register")
    public List<Long> registerCounselors(@RequestBody List<InstructorRegisterRequest> requestList) {
        // 为每个辅导员生成编号
        requestList.forEach(req -> {
            String instructorNo = instructorService.generateInstructorNumber();
            req.setInstructorNo(instructorNo);
        });

        List<UserRegisterDTO> userDTOList = requestList.stream()
                .map(req -> {
                    UserRegisterDTO dto = new UserRegisterDTO();
                    dto.setAccount(req.getInstructorNo());
                    dto.setPassword(req.getPassword());
                    dto.setRealName(req.getInstructorName());
                    dto.setGender(req.getGender());
                    dto.setPhoneNumber(req.getPhoneNumber());
                    return dto;
                })
                .toList();

        List<Long> userIds = userRemoteService.registerUsers(userDTOList, RoleEnum.COUNSELOR);

        instructorService.registerCounselors(requestList, userIds);

        return userIds;
    }

    @Operation(summary = "分页查询辅导员列表")
    @GetMapping("/page")
    @RequireRole(RoleEnum.SCHOOL_ADMIN)
    public IPage<InstructorVO> page(
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "size", defaultValue = "10") Integer size,
            @RequestParam(value = "instructorNo", required = false) String instructorNo,
            @RequestParam(value = "instructorName", required = false) String instructorName) {

        Page<Instructor> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Instructor> queryWrapper = new LambdaQueryWrapper<>();

        // 注意：由于辅导员编号和姓名存储在user表中，这里无法直接在数据库层面过滤
        // 过滤逻辑将在转换后通过内存过滤实现

        IPage<Instructor> result = instructorService.page(pageParam, queryWrapper);
        
        // 批量获取用户信息
        List<Long> userIds = result.getRecords().stream()
                .map(Instructor::getUserId)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, com.psychological.common.api.dto.UserInfoDTO> userInfoMap = instructorService.batchGetUserInfo(userIds);

        IPage<InstructorVO> voPage = result.convert(po -> {
            InstructorVO vo = instructorService.convertToVO(po, userInfoMap);
            vo.setId(String.valueOf(po.getId()));
            return vo;
        });
        
        // 内存过滤：根据辅导员编号和姓名筛选
        if (instructorNo != null && !instructorNo.isEmpty()) {
            voPage.setRecords(voPage.getRecords().stream()
                    .filter(vo -> vo.getInstructorNo() != null && vo.getInstructorNo().contains(instructorNo))
                    .toList());
        }
        if (instructorName != null && !instructorName.isEmpty()) {
            voPage.setRecords(voPage.getRecords().stream()
                    .filter(vo -> vo.getInstructorName() != null && vo.getInstructorName().contains(instructorName))
                    .toList());
        }
        
        return voPage;
    }

    @Operation(summary = "导入辅导员Excel（解析预览）")
    @PostMapping("/import/preview")
    public List<InstructorExcelDTO> importInstructorPreview(@RequestParam("file") MultipartFile file) throws IOException {
        return ExcelUtils.read(file, InstructorExcelDTO.class);
    }

    @Operation(summary = "删除辅导员")
    @DeleteMapping("/{instructorNo}")
    public void deleteInstructor(@PathVariable("instructorNo") String instructorNo) {
        instructorService.deleteInstructor(instructorNo);
    }

    @Operation(summary = "更新辅导员信息")
    @PutMapping("/{instructorNo}")
    public void updateInstructor(
            @PathVariable("instructorNo") String instructorNo,
            @RequestBody InstructorUpdateRequest request) {
        instructorService.updateInstructor(instructorNo, request);
    }

    @Operation(summary = "确认导入辅导员数据")
    @PostMapping("/import/confirm")
    public List<Long> importInstructors(@RequestBody List<InstructorRegisterRequest> requestList) {
        requestList.forEach(req -> {
            String instructorNo = instructorService.generateInstructorNumber();
            req.setInstructorNo(instructorNo);
        });

        List<UserRegisterDTO> userDTOList = requestList.stream()
                .map(req -> {
                    UserRegisterDTO dto = new UserRegisterDTO();
                    dto.setAccount(req.getInstructorNo());
                    dto.setPassword(req.getPassword());
                    dto.setRealName(req.getInstructorName());
                    dto.setGender(req.getGender());
                    dto.setPhoneNumber(req.getPhoneNumber());
                    return dto;
                })
                .toList();

        List<Long> userIds = userRemoteService.registerUsers(userDTOList, RoleEnum.COUNSELOR);

        instructorService.registerCounselors(requestList, userIds);

        return userIds;
    }
}