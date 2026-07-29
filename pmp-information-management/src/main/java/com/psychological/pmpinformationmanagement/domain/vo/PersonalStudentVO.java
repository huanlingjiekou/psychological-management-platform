package com.psychological.pmpinformationmanagement.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "学生个人信息")
public class PersonalStudentVO {

    @Schema(description = "账号")
    private String account;

    @Schema(description = "学生姓名")
    private String realName;

    @Schema(description = "性别")
    private Integer gender;

    @Schema(description = "手机号")
    private String phoneNumber;

    @Schema(description = "学号")
    private String studentNo;

    @Schema(description = "班级名称")
    private String className;

    @Schema(description = "入学时间")
    private LocalDate enrollmentTime;

    @Schema(description = "家长联系方式")
    private String parentContact;
}