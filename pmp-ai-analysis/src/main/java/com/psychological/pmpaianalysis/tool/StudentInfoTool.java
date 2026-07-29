package com.psychological.pmpaianalysis.tool;

import com.psychological.common.api.dto.StudentInfoDTO;
import com.psychological.common.api.feign.StudentRemoteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.Param;
import org.springframework.stereotype.Component;

/**
 * 学生信息查询工具
 * 供 AI 模型调用的工具方法
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StudentInfoTool {

    private final StudentRemoteService studentRemoteService;

    /**
     * 根据学号查询学生信息
     * AI 可通过此工具查询指定学号的学生详细信息，包括姓名、班级、性别、是否重点关注等。
     *
     * @param studentNo 学生学号
     * @return 学生信息描述文本
     */
    @Tool(description = "根据学号查询学生的详细信息，包括姓名、班级、性别和是否重点关注等")
    public String queryStudentInfo(
            @Param(description = "学生的学号，通常是数字字符串，例如：2026001")
            String studentNo) {

        log.info("调用学生信息查询工具: studentNo={}", studentNo);

        if (studentNo == null || studentNo.trim().isEmpty()) {
            return "学号不能为空，请提供有效的学号进行查询。";
        }

        try {
            StudentInfoDTO student = studentRemoteService.getStudentInfoDTO(studentNo);

            if (student == null) {
                return String.format("学号 %s 不存在，或者该学生不在你的管理范围。", studentNo);
            }

            return formatStudentInfo(student);

        } catch (Exception e) {
            log.error("查询学生信息异常: studentNo={}", studentNo, e);
            return String.format("查询学号 %s 的学生信息时发生异常: %s", studentNo, e.getMessage());
        }
    }

    /**
     * 格式化学生信息为可读文本
     */
    private String formatStudentInfo(StudentInfoDTO student) {
        StringBuilder sb = new StringBuilder();
        sb.append("学生信息查询结果：\n");
        sb.append(String.format("  学号：%s\n", student.getStudentNo()));
        sb.append(String.format("  姓名：%s\n", student.getStudentName() != null ? student.getStudentName() : "未知"));
        sb.append(String.format("  性别：%s\n", student.getGender() != null ? (student.getGender() == 1 ? "男" : "女") : "未知"));
        sb.append(String.format("  所属班级：%s\n", student.getClassName() != null ? student.getClassName() : "未知"));
        sb.append(String.format("  是否重点关注：%s", student.getIsKeyFocus() != null && student.getIsKeyFocus() ? "是" : "否"));
        return sb.toString();
    }
}
