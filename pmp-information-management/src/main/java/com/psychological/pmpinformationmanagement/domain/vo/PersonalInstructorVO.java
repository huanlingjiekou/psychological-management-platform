package com.psychological.pmpinformationmanagement.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "辅导员个人信息")
public class PersonalInstructorVO {

    @Schema(description = "账号")
    private String account;

    @Schema(description = "辅导员姓名")
    private String realName;

    @Schema(description = "性别")
    private Integer gender;

    @Schema(description = "手机号")
    private String phoneNumber;

    @Schema(description = "辅导员编号")
    private String employeeId;
}