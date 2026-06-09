package com.psychological.pmpinformationmanagement.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.psychological.common.api.dto.UserRegisterDTO;
import com.psychological.common.api.feign.UserRemoteService;
import com.psychological.common.web.annotation.RequireRole;
import com.psychological.common.web.enums.RoleEnum;
import com.psychological.common.web.util.UserContext;
import com.psychological.pmpinformationmanagement.domain.po.Instructor;
import com.psychological.pmpinformationmanagement.domain.req.InstructorRegisterRequest;
import com.psychological.pmpinformationmanagement.domain.vo.InstructorVO;
import com.psychological.pmpinformationmanagement.service.IInstructorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
                    dto.setEmployeeId(req.getInstructorNo());
                    return dto;
                })
                .toList();

        List<Long> userIds = userRemoteService.registerUsers(userDTOList, RoleEnum.COUNSELOR);

        instructorService.registerCounselors(requestList);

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

        if (instructorNo != null && !instructorNo.isEmpty()) {
            queryWrapper.like(Instructor::getInstructorNo, instructorNo);
        }
        if (instructorName != null && !instructorName.isEmpty()) {
            queryWrapper.like(Instructor::getInstructorName, instructorName);
        }

        IPage<Instructor> result = instructorService.page(pageParam, queryWrapper);
        return result.convert(this::convertToVO);
    }


    private InstructorVO convertToVO(Instructor po) {
        InstructorVO vo = new InstructorVO();
        vo.setId(String.valueOf(po.getId()));
        vo.setInstructorNo(po.getInstructorNo());
        vo.setInstructorName(po.getInstructorName());
        vo.setPhoneNumber(po.getPhoneNumber());
        vo.setCreateTime(po.getCreateTime());
        return vo;
    }
}