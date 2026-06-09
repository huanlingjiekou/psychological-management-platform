package com.psychological.common.api.dto;

import com.psychological.common.web.enums.GenderEnum;
import com.psychological.common.web.valid.EnumValid;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "用户更新DTO")
public class UserUpdateDTO {

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "用户ID不能为空")
    private Long id;

    @Schema(description = "账号")
    @NotBlank(message = "账号不能为空")
    private String account;

    @Schema(description = "姓名")
    private String realName;

    @Schema(description = "手机号")
    private String phoneNumber;

    @Schema(description = "性别 (0:女 1:男)")
    @EnumValid(enumeration = {0, 1}, message = "性别只能是0(女)或1(男)")
    private GenderEnum gender;
}
