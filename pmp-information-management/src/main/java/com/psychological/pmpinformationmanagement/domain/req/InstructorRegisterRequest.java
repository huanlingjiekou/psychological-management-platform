package com.psychological.pmpinformationmanagement.domain.req;

import com.psychological.common.web.enums.GenderEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "辅导员注册请求")
public class InstructorRegisterRequest {

    @Schema(description = "辅导员编号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String instructorNo;

    @Schema(description = "密码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String password;

    @Schema(description = "辅导员姓名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String instructorName;

    @Schema(description = "性别", requiredMode = Schema.RequiredMode.REQUIRED)
    private GenderEnum gender;

    @Schema(description = "手机号")
    private String phoneNumber;
}
