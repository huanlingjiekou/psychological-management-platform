package com.psychological.pmpinformationmanagement.domain.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "班级注册请求")
public class ClassRegisterRequest {

    @Schema(description = "班级名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String className;

    @Schema(description = "辅导员编号")
    private String instructorNo;

    @Schema(description = "状态 (0:正常, 1:解散, 2:毕业)")
    private Integer classStatus;
}
