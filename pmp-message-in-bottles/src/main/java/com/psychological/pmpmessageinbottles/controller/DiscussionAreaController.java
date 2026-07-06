package com.psychological.pmpmessageinbottles.controller;

import com.psychological.common.web.util.UserContext;
import com.psychological.pmpmessageinbottles.domain.po.DiscussionArea;
import com.psychological.pmpmessageinbottles.domain.req.DiscussionRequest;
import com.psychological.pmpmessageinbottles.service.IDiscussionAreaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "漂流瓶交流区")
@RestController
@RequestMapping("/discussion-area")
@RequiredArgsConstructor
public class DiscussionAreaController {

    private final IDiscussionAreaService discussionAreaService;

    @Operation(summary = "发送交流消息")
    @PostMapping("/submit")
    public DiscussionArea submitDiscussion(@RequestBody @Valid DiscussionRequest request) {
        Long userId = UserContext.getUserId();
        Long roleId = UserContext.getRoleId();
        if (userId == null) {
            throw new RuntimeException("获取当前用户信息失败");
        }
        return discussionAreaService.submitDiscussion(request, userId, roleId);
    }

    @Operation(summary = "获取瓶子的交流记录")
    @GetMapping("/bottle/{bottleId}")
    public List<DiscussionArea> getDiscussionsByBottleId(@PathVariable("bottleId") Long bottleId) {
        return discussionAreaService.getDiscussionsByBottleId(bottleId);
    }

    @Operation(summary = "获取用户的交流记录")
    @GetMapping("/user/{userId}")
    public List<DiscussionArea> getDiscussionsByUserId(@PathVariable("userId") Long userId) {
        return discussionAreaService.getDiscussionsByUserId(userId);
    }
}
