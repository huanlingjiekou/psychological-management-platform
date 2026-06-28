package com.psychological.pmpquestionnaire.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.psychological.pmpquestionnaire.domain.po.QueTemplete;
import com.psychological.pmpquestionnaire.domain.req.QueTempleteCreateRequest;
import com.psychological.pmpquestionnaire.domain.vo.QueTempleteVO;
import com.psychological.pmpquestionnaire.service.IQueTempleteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "问卷模板管理")
@RestController
@RequestMapping("/que-templete")
@RequiredArgsConstructor
public class QueTempleteController {

    private final IQueTempleteService queTempleteService;

    @Operation(summary = "分页查询问卷模板列表")
    @GetMapping("/page")
    public IPage<QueTempleteVO> page(
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "size", defaultValue = "10") Integer size,
            @RequestParam(value = "queTemplateName", required = false) String queTemplateName,
            @RequestParam(value = "queTemDescription", required = false) String queTemDescription) {
        return queTempleteService.selectPageVO(new Page<>(page, size), queTemplateName, queTemDescription);
    }

    @Operation(summary = "获取模板选择列表")
    @GetMapping("/select")
    public List<QueTempleteVO> getSelectList() {
        return queTempleteService.selectAllVO();
    }

    @Operation(summary = "根据问卷编号查询问卷模板")
    @GetMapping("/{questionnaireNumber}")
    public QueTempleteVO getByQuestionnaireNumber(@PathVariable("questionnaireNumber") String questionnaireNumber) {
        return queTempleteService.selectByQuestionnaireNumber(questionnaireNumber);
    }

    @Operation(summary = "创建问卷模板")
    @PostMapping
    public String create(@RequestBody QueTempleteCreateRequest request) {
        return queTempleteService.create(request);
    }

    @Operation(summary = "更新问卷模板")
    @PutMapping("/{questionnaireNumber}")
    public void update(@PathVariable("questionnaireNumber") String questionnaireNumber, @RequestBody QueTempleteCreateRequest request) {
        queTempleteService.update(questionnaireNumber, request);
    }

    @Operation(summary = "删除问卷模板")
    @DeleteMapping("/{questionnaireNumber}")
    public void delete(@PathVariable("questionnaireNumber") String questionnaireNumber) {
        queTempleteService.deleteByQuestionnaireNumber(questionnaireNumber);
    }
}
