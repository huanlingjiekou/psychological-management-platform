package com.psychological.pmpinformationmanagement.domain.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "班级注册请求")
public class ClassRegisterRequest {

    @Schema(description = "班级名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String className;

    @Schema(description = "班级编号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String classNumber;

    @Schema(description = "辅导员编号")
    private String instructorNo;
}
