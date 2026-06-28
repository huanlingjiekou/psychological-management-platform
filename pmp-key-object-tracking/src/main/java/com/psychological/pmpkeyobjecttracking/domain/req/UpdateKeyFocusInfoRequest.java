package com.psychological.pmpkeyobjecttracking.domain.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 更新重点关注对象信息请求
 */
@Data
@Schema(description = "更新重点关注对象信息请求")
public class UpdateKeyFocusInfoRequest {

    @Schema(description = "学号", required = true)
    private String studentNo;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "基本情况")
    private String basicInformation;

    @Schema(description = "咨询意愿")
    private String consultationIntention;
}
