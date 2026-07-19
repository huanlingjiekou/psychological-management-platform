package com.psychological.pmpinformationmanagement.domain.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "个人信息更新基础请求")
public class BasePersonalUpdateRequest {

    @Schema(description = "手机号")
    private String phoneNumber;
}