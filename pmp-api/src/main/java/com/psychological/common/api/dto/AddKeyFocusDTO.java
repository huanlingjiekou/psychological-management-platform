package com.psychological.common.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 添加重点关注对象DTO（用于Feign远程调用）
 */
@Data
@Schema(description = "添加重点关注对象DTO")
public class AddKeyFocusDTO {

    @Schema(description = "学生ID（student表ID）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long studentId;

    @Schema(description = "描述")
    private String description;
}
