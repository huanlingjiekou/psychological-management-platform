package com.psychological.pmpmessageinbottles.controller;

import com.psychological.common.web.util.UserContext;
import com.psychological.pmpmessageinbottles.domain.po.BottleReply;
import com.psychological.pmpmessageinbottles.domain.req.BottleFollowUpRequest;
import com.psychological.pmpmessageinbottles.domain.req.BottleReplyRequest;
import com.psychological.pmpmessageinbottles.service.IBottleReplyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "漂流瓶回复管理")
@RestController
@RequestMapping("/bottle-reply")
@RequiredArgsConstructor
public class BottleReplyController {

    private final IBottleReplyService bottleReplyService;

    @Operation(summary = "提交漂流瓶回复")
    @PostMapping("/submit")
    public BottleReply submitReply(@RequestBody @Valid BottleReplyRequest request) {
        Long userId = UserContext.getUserId();
        Long roleId = UserContext.getRoleId();
        if (userId == null) {
            throw new RuntimeException("获取当前用户信息失败");
        }
        return bottleReplyService.submitReply(request, userId, roleId);
    }

    @Operation(summary = "用户追问（发送者本人）")
    @PostMapping("/follow-up/student")
    public BottleReply studentFollowUp(@RequestBody @Valid BottleFollowUpRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new RuntimeException("获取当前用户信息失败");
        }
        return bottleReplyService.studentFollowUp(request, userId);
    }

    @Operation(summary = "心理委员追问")
    @PostMapping("/follow-up/committee-member")
    public BottleReply committeeMemberFollowUp(@RequestBody @Valid BottleFollowUpRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new RuntimeException("获取当前用户信息失败");
        }
        return bottleReplyService.committeeMemberFollowUp(request, userId);
    }
}

