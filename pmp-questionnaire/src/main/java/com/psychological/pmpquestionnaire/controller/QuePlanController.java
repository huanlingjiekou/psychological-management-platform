package com.psychological.pmpquestionnaire.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.psychological.pmpquestionnaire.domain.dto.QuePlanWithTemplateDTO;
import com.psychological.pmpquestionnaire.domain.req.QuePlanCreateRequest;
import com.psychological.pmpquestionnaire.domain.req.QuePlanQueryRequest;
import com.psychological.pmpquestionnaire.domain.vo.QuePlanVO;
import com.psychological.pmpquestionnaire.service.IQuePlanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "问卷计划管理")
@RestController
@RequestMapping("/que-plan")
@RequiredArgsConstructor
public class QuePlanController {

    private final IQuePlanService quePlanService;

    @Operation(summary = "管理员分页查询问卷计划列表")
    @GetMapping("/page")
    public IPage<QuePlanVO> page(
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "size", defaultValue = "10") Integer size,
            QuePlanQueryRequest request) {
        return quePlanService.selectQuePlanPage(new Page<>(page, size), request.getPlanName(), request.getQueStatus());
    }

    @Operation(summary = "创建问卷计划")
    @PostMapping
    public String create(@RequestBody QuePlanCreateRequest request) {
        return quePlanService.createPlan(request);
    }

    @Operation(summary = "更新问卷计划")
    @PutMapping("/{id}")
    public void update(@PathVariable("id") Long id, @RequestBody QuePlanCreateRequest request) {
        quePlanService.updatePlan(id, request);
    }

    @Operation(summary = "删除问卷计划")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable("id") Long id) {
        quePlanService.removeById(id);
    }
}
