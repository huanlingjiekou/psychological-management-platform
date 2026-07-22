package com.psychological.pmpmessageinbottles.controller;

import cn.hutool.http.server.HttpServerRequest;
import com.psychological.common.web.util.UserContext;
import com.psychological.pmpmessageinbottles.domain.po.BottleMessage;
import com.psychological.pmpmessageinbottles.domain.po.CommitteeMemberConfig;
import com.psychological.pmpmessageinbottles.service.ICommitteeMemberConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Enumeration;
import java.util.List;

import static com.psychological.common.api.config.FeignRequestInterceptor.FEIGN_REQUEST_HEADER;

@Slf4j
@Tag(name = "心理委员配置管理")
@RestController
@RequestMapping("/committee-member-config")
@RequiredArgsConstructor
public class CommitteeMemberConfigController {

    private final ICommitteeMemberConfigService committeeMemberConfigService;

    @Operation(summary = "通过学号添加心理委员配置")
    @PostMapping("/add/{studentNo}")
    public CommitteeMemberConfig addCommitteeMemberByStudentNo(@PathVariable String studentNo) {
        return  committeeMemberConfigService.addCommitteeMemberByStudentNo(studentNo);
    }

    @Operation(summary = "取消心理委员职位")
    @PostMapping("/remove/{studentNo}")
    public CommitteeMemberConfig removeCommitteeMemberByStudentNo(@PathVariable String studentNo) {

        return committeeMemberConfigService.removeCommitteeMemberByStudentNo(studentNo);
    }

    @Operation(summary = "转交漂流瓶给辅导员")
    @PostMapping("/transfer/{bottleId}")
    public BottleMessage transferBottleToInstructor(@PathVariable Long bottleId) {
        Long userId = UserContext.getUserId();
        Long roleId = UserContext.getRoleId();
        if (userId == null) {
            throw new RuntimeException("获取当前用户信息失败");
        }
        return committeeMemberConfigService.transferBottleToInstructor(bottleId, userId, roleId);
    }
}