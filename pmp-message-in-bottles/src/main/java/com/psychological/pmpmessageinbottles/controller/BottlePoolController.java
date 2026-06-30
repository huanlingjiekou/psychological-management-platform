package com.psychological.pmpmessageinbottles.controller;

import com.psychological.common.api.dto.StudentInfoDTO;
import com.psychological.common.api.feign.StudentRemoteService;
import com.psychological.common.web.enums.RoleEnum;
import com.psychological.common.web.util.UserContext;
import com.psychological.pmpmessageinbottles.service.IBottlePoolService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "漂流瓶池管理")
@RestController
@RequestMapping("/bottle-pool")
@RequiredArgsConstructor
public class BottlePoolController {

    private final IBottlePoolService bottlePoolService;
    private final StudentRemoteService studentRemoteService;

    @Operation(summary = "从重点漂流池获取瓶子")
    @GetMapping("/key")
    public Long pollFromKeyPool() {
        return bottlePoolService.pollFromKeyPool();
    }

    @Operation(summary = "从普通漂流池获取瓶子")
    @GetMapping("/normal")
    public Long pollFromNormalPool() {
        return bottlePoolService.pollFromNormalPool();
    }

    @Operation(summary = "心理委员抽取漂流瓶")
    @PostMapping("/counselor/draw")
    public Long counselorDrawBottle() {
        StudentInfoDTO currentStudent = studentRemoteService.getCurrentStudentInfo();
        if (currentStudent == null || currentStudent.getStudentNo() == null) {
            throw new RuntimeException("获取当前学生信息失败");
        }

        return bottlePoolService.counselorDrawBottle(currentStudent.getStudentNo());
    }

    @Operation(summary = "心理委员完成回答")
    @PostMapping("/counselor/complete")
    public void counselorCompleteAnswer(@RequestParam Long bottleId) {
        StudentInfoDTO currentStudent = studentRemoteService.getCurrentStudentInfo();
        if (currentStudent == null || currentStudent.getStudentNo() == null) {
            throw new RuntimeException("获取当前学生信息失败");
        }

        bottlePoolService.counselorCompleteAnswer(bottleId, currentStudent.getStudentNo());
    }

    @Operation(summary = "辅导员抽取漂流瓶")
    @PostMapping("/instructor/draw")
    public Long instructorDrawBottle() {
        Long roleId = UserContext.getRoleId();
        if (!RoleEnum.COUNSELOR.getValue().equals(roleId)) {
            throw new RuntimeException("无权限：仅辅导员可抽取");
        }

        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new RuntimeException("获取当前用户信息失败");
        }

        return bottlePoolService.instructorDrawBottle(userId);
    }

    @Operation(summary = "辅导员完成处理")
    @PostMapping("/instructor/complete")
    public void instructorCompleteAnswer(@RequestParam Long bottleId) {
        Long roleId = UserContext.getRoleId();
        if (!RoleEnum.COUNSELOR.getValue().equals(roleId)) {
            throw new RuntimeException("无权限：仅辅导员可操作");
        }

        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new RuntimeException("获取当前用户信息失败");
        }

        bottlePoolService.instructorCompleteAnswer(bottleId, userId);
    }
}
