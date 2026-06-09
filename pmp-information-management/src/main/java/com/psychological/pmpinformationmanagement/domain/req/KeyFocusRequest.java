package com.psychological.pmpinformationmanagement.domain.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "设置重点关注对象请求")
public class KeyFocusRequest {

    @Schema(description = "学号")
    private String studentNo;

    @Schema(description = "是否为重点关注对象")
    private Boolean isKeyFocus;
}
