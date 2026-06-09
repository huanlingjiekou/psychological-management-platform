package com.psychological.pmpinformationmanagement.domain.req;

import com.psychological.common.web.enums.GenderEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "学生注册请求")
public class StudentRegisterRequest {

    @Schema(description = "学号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String studentNo;

    @Schema(description = "密码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String password;

    @Schema(description = "学生姓名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String studentName;

    @Schema(description = "性别", requiredMode = Schema.RequiredMode.REQUIRED)
    private GenderEnum gender;

    @Schema(description = "手机号")
    private String phoneNumber;

    @Schema(description = "班级编号")
    private String classNumber;

    @Schema(description = "入学时间")
    private LocalDate enrollmentTime;
}
