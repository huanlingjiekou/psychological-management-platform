package com.psychological.pmpkeyobjecttracking.domain.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 添加重点关注对象请求
 */
@Data
@Schema(description = "添加重点关注对象请求")
public class AddKeyFocusRequest {

    @Schema(description = "学生ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long studentId;

    @Schema(description = "描述", requiredMode = Schema.RequiredMode.REQUIRED)
    private String description;
}
