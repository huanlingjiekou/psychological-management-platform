package com.psychological.pmpinformationmanagement.domain.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "学生信息更新请求")
public class StudentUpdateRequest {

    @Schema(description = "班级ID")
    private Long classId;

    @Schema(description = "班级编号（用于前端选择，后端转换为classId）")
    private String classNumber;

    @Schema(description = "学期ID")
    private Long semesterId;

    @Schema(description = "姓名")
    private String studentName;

    @Schema(description = "手机号")
    private String phoneNumber;

    @Schema(description = "性别 (0:女 1:男)")
    private Integer gender;
}
