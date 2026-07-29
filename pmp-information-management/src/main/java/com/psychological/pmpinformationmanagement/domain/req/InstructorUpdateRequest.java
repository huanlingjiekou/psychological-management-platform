package com.psychological.pmpinformationmanagement.domain.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "辅导员信息更新请求")
public class InstructorUpdateRequest {

    @Schema(description = "姓名")
    private String instructorName;

    @Schema(description = "手机号")
    private String phoneNumber;

    @Schema(description = "性别 (0:女 1:男)")
    private Integer gender;
}
