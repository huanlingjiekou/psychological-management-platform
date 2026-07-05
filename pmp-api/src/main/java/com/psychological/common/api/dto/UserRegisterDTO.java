package com.psychological.common.api.dto;

import com.psychological.common.web.enums.GenderEnum;
import com.psychological.common.web.valid.EnumValid;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "统一用户注册DTO")
public class UserRegisterDTO {

    @Schema(description = "账号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String account;

    @Schema(description = "密码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String password;

    @Schema(description = "姓名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String realName;

    @Schema(description = "性别 (0:女 1:男)", requiredMode = Schema.RequiredMode.REQUIRED)
    @EnumValid(enumeration = {0, 1}, message = "性别只能是0(女)或1(男)")
    private GenderEnum gender;

    @Schema(description = "辅导员编号 (仅注册辅导员时需要)")
    private String employeeId;

    @Schema(description = "手机号")
    private String phoneNumber;
}
