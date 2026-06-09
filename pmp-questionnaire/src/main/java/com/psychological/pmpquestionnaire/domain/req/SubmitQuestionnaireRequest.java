package com.psychological.pmpquestionnaire.domain.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Map;

@Data
@Schema(description = "提交问卷请求")
public class SubmitQuestionnaireRequest {

    @Schema(description = "计划ID (雪花ID，使用字符串传递)")
    private String quePlanId;

    @Schema(description = "回答详情 (key: 问题ID, value: 答案)")
    private Map<String, Object> answers;
}
