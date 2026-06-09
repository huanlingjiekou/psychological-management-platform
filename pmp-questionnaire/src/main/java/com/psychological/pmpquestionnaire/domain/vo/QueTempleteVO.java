package com.psychological.pmpquestionnaire.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "问卷模板信息")
public class QueTempleteVO {
    @Schema(description = "问卷编号")
    private String questionnaireNumber;

    @Schema(description = "模板名称")
    private String queTemplateName;

    @Schema(description = "描述")
    private String queTemDescription;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "题目列表")
    private List<QuestionVO> questions;
}