package com.psychological.common.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 更新重点关注对象信息DTO（用于Feign远程调用）
 */
@Data
@Schema(description = "更新重点关注对象信息DTO")
public class UpdateKeyFocusInfoDTO {

    @Schema(description = "学号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String studentNo;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "基本情况")
    private String basicInformation;

    @Schema(description = "咨询意愿")
    private String consultationIntention;
}
