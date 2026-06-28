package com.psychological.pmpinformationmanagement.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.psychological.pmpinformationmanagement.domain.req.ClassRegisterRequest;
import com.psychological.pmpinformationmanagement.domain.vo.ClassVO;
import com.psychological.pmpinformationmanagement.domain.vo.StudentVO;
import com.psychological.pmpinformationmanagement.service.IClassService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 班级表 前端控制器
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-05-18
 */
@Tag(name = "班级管理")
@RestController
@RequestMapping("/class")
@RequiredArgsConstructor
public class ClassController {

    private final IClassService classService;

    @Operation(summary = "查询班级列表")
    @GetMapping
    public List<ClassVO> list() {
        return classService.listForSelect();
    }

    @Operation(summary = "分页查询班级列表")
    @GetMapping("/page")
    public IPage<ClassVO> page(
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "size", defaultValue = "10") Integer size,
            @RequestParam(value = "classNumber", required = false) String classNumber,
            @RequestParam(value = "className", required = false) String className) {
        return classService.page(page, size, classNumber, className);
    }

    @Operation(summary = "新增班级")
    @PostMapping
    public ClassVO create(@RequestBody ClassRegisterRequest request) {
        return classService.createClass(request);
    }

    @Operation(summary = "编辑班级")
    @PutMapping("/{id}")
    public ClassVO update(@PathVariable("id") Long id, @RequestBody ClassRegisterRequest request) {
        return classService.updateClass(id, request);
    }

    @Operation(summary = "删除班级")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable("id") String id) {
        classService.removeById(id);
    }

    @Operation(summary = "获取班级学生列表")
    @GetMapping("/{id}/students")
    public IPage<StudentVO> getClassStudents(
            @PathVariable(value = "id") Long id,
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "size", defaultValue = "10") Integer size,
            @RequestParam(value = "studentNo", required = false) String studentNo,
            @RequestParam(value = "studentName", required = false) String studentName) {
        return classService.getClassStudents(page, size, id, studentNo, studentName);
    }
}
