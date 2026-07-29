package com.psychological.pmpmessageinbottles.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.psychological.common.web.util.UserContext;
import com.psychological.pmpmessageinbottles.domain.po.BottleMessage;
import com.psychological.pmpmessageinbottles.domain.req.ThrowBottleRequest;
import com.psychological.pmpmessageinbottles.domain.vo.BottleMessageDetailVO;
import com.psychological.pmpmessageinbottles.domain.vo.BottleMessageHistoryVO;
import com.psychological.pmpmessageinbottles.domain.vo.BottleMessageVO;
import com.psychological.pmpmessageinbottles.service.IBottleMessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "漂流瓶消息管理")
@RestController
@RequestMapping("/bottle-message")
@RequiredArgsConstructor
public class BottleMessageController {

    private final IBottleMessageService bottleMessageService;

    @Operation(summary = "抛送漂流瓶")
    @PostMapping("/throw")
    public BottleMessage throwBottle(@Valid @RequestBody ThrowBottleRequest request) {
        return bottleMessageService.throwBottle(request);
    }

    @Operation(summary = "查询用户抛送漂流瓶历史（分页）")
    @GetMapping("/history")
    public IPage<BottleMessageHistoryVO> getBottleHistory(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new RuntimeException("获取当前用户信息失败");
        }

        Page<BottleMessage> page = new Page<>(pageNum, pageSize);
        return bottleMessageService.getBottleHistory(userId, status, page);
    }

    @Operation(summary = "获取漂流瓶详情")
    @GetMapping("/detail/{bottleId}")
    public BottleMessageDetailVO getBottleDetail(@PathVariable Long bottleId) {
        Long userId = UserContext.getUserId();
        Long roleId = UserContext.getRoleId();
        if (userId == null) {
            throw new RuntimeException("获取当前用户信息失败");
        }
        return bottleMessageService.getBottleDetail(bottleId, userId, roleId);
    }

    // @Operation(summary = "查询我回复过的漂流瓶（分页）")
    // @GetMapping("/replied")
    // public IPage<BottleMessageHistoryVO> getRepliedBottleHistory(
    //         @RequestParam(defaultValue = "1") Integer pageNum,
    //         @RequestParam(defaultValue = "10") Integer pageSize) {
    //     Long userId = UserContext.getUserId();
    //     Long roleId = UserContext.getRoleId();
    //     if (userId == null) {
    //         throw new RuntimeException("获取当前用户信息失败");
    //     }

    //     Page<BottleMessage> page = new Page<>(pageNum, pageSize);
    //     return bottleMessageService.getRepliedBottleHistory(userId, roleId, page);
    // }

    @Operation(summary = "通过班级ID查询漂流瓶（分页）")
    @GetMapping("/class/{classId}")
    public IPage<BottleMessageVO> getBottleByClassId(
            @PathVariable Long classId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<BottleMessage> page = new Page<>(pageNum, pageSize);
        return bottleMessageService.getBottleByClassId(classId, page);
    }
}