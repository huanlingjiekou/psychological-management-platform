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

    @Operation(summary = "获取漂流瓶")
    @PostMapping("/draw")
    public Long drawBottle() {
        Long roleId = UserContext.getRoleId();
        Long userId = UserContext.getUserId();
        
        if (userId == null) {
            throw new RuntimeException("获取当前用户信息失败");
        }
        
        boolean isCounselor = RoleEnum.COUNSELOR.getValue().equals(roleId);
        boolean isStudent = RoleEnum.STUDENT.getValue().equals(roleId);
        
        if (!isCounselor && !isStudent) {
            throw new RuntimeException("无权限：当前角色不可抽取漂流瓶");
        }
        
        if (isStudent) {
            StudentInfoDTO currentStudent = studentRemoteService.getCurrentStudentInfo();
            if (currentStudent == null || currentStudent.getStudentNo() == null) {
                throw new RuntimeException("获取当前学生信息失败");
            }
        }
        
        return bottlePoolService.drawBottle(userId, isCounselor);
    }

    @Operation(summary = "完成漂流瓶回答")
    @PostMapping("/complete")
    public void completeBottle(@RequestParam Long bottleId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new RuntimeException("获取当前用户信息失败");
        }
        
        bottlePoolService.completeAnswer(bottleId, userId);
    }
}
