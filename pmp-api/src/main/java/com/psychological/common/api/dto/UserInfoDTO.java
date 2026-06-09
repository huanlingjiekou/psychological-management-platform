package com.psychological.common.api.dto;

import com.psychological.common.web.enums.GenderEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "用户信息DTO（不含密码）")
public class UserInfoDTO {

    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "账号")
    private String account;

    @Schema(description = "姓名")
    private String realName;

    @Schema(description = "性别")
    private GenderEnum gender;

    @Schema(description = "手机号")
    private String phoneNumber;

    @Schema(description = "辅导员编号")
    private String employeeId;

    @Schema(description = "角色ID")
    private Long roleId;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
