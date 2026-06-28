package com.psychological.pmpinformationmanagement.domain.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "学生个人信息更新请求")
public class StudentPersonalUpdateRequest extends BasePersonalUpdateRequest {

    @Schema(description = "家长联系方式")
    private String parentContact;
}