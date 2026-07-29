package com.psychological.pmpinformationmanagement.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "校管理员个人信息")
public class PersonalSchoolAdminVO {

    @Schema(description = "账号")
    private String account;

    @Schema(description = "姓名")
    private String realName;

    @Schema(description = "性别")
    private Integer gender;

    @Schema(description = "手机号")
    private String phoneNumber;
}