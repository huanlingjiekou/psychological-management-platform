package com.psychological.pmpauth.domain.dto;

import com.psychological.common.web.enums.GenderEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "用户信息DTO")
public class UserDTO implements Serializable {

    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "账号")
    private String account;

    @Schema(description = "姓名")
    private String realName;

    @Schema(description = "手机号")
    private String phoneNumber;

    @Schema(description = "性别")
    private GenderEnum gender;

    @Schema(description = "角色ID")
    private Long roleId;
}
