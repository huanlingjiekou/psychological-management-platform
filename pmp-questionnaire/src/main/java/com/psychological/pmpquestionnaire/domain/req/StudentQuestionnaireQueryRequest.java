package com.psychological.pmpquestionnaire.domain.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "学生问卷查询请求")
public class StudentQuestionnaireQueryRequest {

    @Schema(description = "页码")
    private Integer page;

    @Schema(description = "每页大小")
    private Integer size;

    @Schema(description = "模板名称")
    private String templateName;
}