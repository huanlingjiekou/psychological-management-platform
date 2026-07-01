package com.psychological.common.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 学生信息DTO
 */
@Data
@Schema(description = "学生信息DTO")
public class StudentInfoDTO {

    @Schema(description = "学生ID")
    private Long id;

    @Schema(description = "用户ID (关联user表)")
    private Long userId;

    @Schema(description = "学号")
    private String studentNo;

    @Schema(description = "学生姓名")
    private String studentName;

    @Schema(description = "性别 (0:女, 1:男)")
    private Integer gender;

    @Schema(description = "手机号")
    private String phoneNumber;

    @Schema(description = "所属班级ID")
    private Long classId;

    @Schema(description = "班级名称")
    private String className;

    @Schema(description = "入学时间")
    private LocalDate enrollmentTime;

    @Schema(description = "是否为重点关注对象 (0:否, 1:是)")
    private Boolean isKeyFocus;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
