package com.psychological.pmpkeyobjecttracking.controller;

import com.psychological.common.api.dto.AdditionalInfoOfKeyFocusDTO;
import com.psychological.common.api.dto.StudentInfoDTO;
import com.psychological.common.api.feign.StudentRemoteService;
import com.psychological.common.core.exception.BadRequestException;
import com.psychological.common.core.exception.BizIllegalException;
import com.psychological.pmpkeyobjecttracking.domain.po.AdditionalInfoOfKeyFocus;
import com.psychological.pmpkeyobjecttracking.domain.req.AddKeyFocusRequest;
import com.psychological.pmpkeyobjecttracking.domain.req.UpdateKeyFocusInfoRequest;
import com.psychological.pmpkeyobjecttracking.service.IAdditionalInfoOfKeyFocusService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * 重点关注对象附加信息表 前端控制器
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-06-22
 */
@RestController
@RequestMapping("/additional-info-of-key-focus")
@RequiredArgsConstructor
@Tag(name = "重点关注对象附加信息管理")
public class AdditionalInfoOfKeyFocusController {

    private final IAdditionalInfoOfKeyFocusService additionalInfoOfKeyFocusService;
    private final StudentRemoteService studentRemoteService;

    @PostMapping
    @Operation(summary = "添加重点关注对象")
    public void addKeyFocus(@RequestBody AddKeyFocusRequest request) {
        AdditionalInfoOfKeyFocus entity = new AdditionalInfoOfKeyFocus();
        entity.setStudentId(request.getStudentId());
        entity.setDescription(request.getDescription());
        additionalInfoOfKeyFocusService.save(entity);
    }

    @PutMapping("/info")
    @Operation(summary = "更新重点关注对象信息")
    public void updateKeyFocusInfo(@RequestBody UpdateKeyFocusInfoRequest request) {
        // 参数校验
        if (request.getStudentNo() == null || request.getStudentNo().trim().isEmpty()) {
            throw new BadRequestException("学号不能为空");
        }

        // 通过学号获取学生信息
        StudentInfoDTO studentInfo = studentRemoteService.getStudentInfoDTO(request.getStudentNo());
        if (studentInfo == null || studentInfo.getId() == null) {
            throw new BizIllegalException("未找到学号对应的学生信息");
        }

        // 根据学生ID查询并更新记录
        Long studentId = studentInfo.getId();
        AdditionalInfoOfKeyFocus entity = additionalInfoOfKeyFocusService.getByStudentId(studentId);
        if (entity == null) {
            throw new BizIllegalException("未找到该学生的重点关注记录");
        }

        // 更新字段
        entity.setDescription(request.getDescription());
        entity.setBasicInformation(request.getBasicInformation());
        entity.setConsultationIntention(request.getConsultationIntention());

        additionalInfoOfKeyFocusService.updateById(entity);
    }

    @GetMapping("/query")
    @Operation(summary = "根据学生ID查询重点关注对象附加信息")
    public AdditionalInfoOfKeyFocusDTO getByStudentId(
            @Parameter(description = "学生ID", required = true)
            @RequestParam("student_id") Long studentId) {
        return additionalInfoOfKeyFocusService.getByStudentIdWithDTO(studentId);
    }
}
