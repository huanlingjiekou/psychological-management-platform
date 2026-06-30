package com.psychological.pmpmessageinbottles.controller;

import com.psychological.pmpmessageinbottles.domain.po.CommitteeMemberConfig;
import com.psychological.pmpmessageinbottles.service.ICommitteeMemberConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "心理委员配置管理")
@RestController
@RequestMapping("/committee-member-config")
@RequiredArgsConstructor
public class CommitteeMemberConfigController {

    private final ICommitteeMemberConfigService committeeMemberConfigService;

    @Operation(summary = "通过学号添加心理委员配置")
    @PostMapping("/add/{studentNo}")
    public CommitteeMemberConfig addCommitteeMemberByStudentNo(@PathVariable String studentNo) {
        return committeeMemberConfigService.addCommitteeMemberByStudentNo(studentNo);
    }

    @Operation(summary = "取消心理委员职位")
    @PostMapping("/remove/{studentNo}")
    public CommitteeMemberConfig removeCommitteeMemberByStudentNo(@PathVariable String studentNo) {
        return committeeMemberConfigService.removeCommitteeMemberByStudentNo(studentNo);
    }
}