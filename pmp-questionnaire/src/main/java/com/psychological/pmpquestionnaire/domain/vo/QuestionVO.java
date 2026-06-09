package com.psychological.pmpquestionnaire.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "题目信息")
public class QuestionVO {
    @Schema(description = "题目ID")
    private String id;

    @Schema(description = "题目类型：single-单选，multiple-多选，fill-填空")
    private String type;

    @Schema(description = "题目内容")
    private String content;

    @Schema(description = "选项列表（填空题为 null）")
    private List<String> options;

    @Schema(description = "是否必填")
    private Boolean required;
}
