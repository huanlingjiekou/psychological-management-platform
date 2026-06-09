package com.psychological.pmpquestionnaire.domain.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "创建问卷模板请求")
public class QueTempleteCreateRequest {
    @Schema(description = "模板名称")
    private String queTemplateName;

    @Schema(description = "描述")
    private String queTemDescription;

    @Schema(description = "题目列表")
    private List<QuestionItem> questions;

    @Data
    @Schema(description = "题目项")
    public static class QuestionItem {
        @Schema(description = "题目ID")
        private String id;

        @Schema(description = "题目类型：single-单选，multiple-多选，fill-填空")
        private String type;

        @Schema(description = "题目内容")
        private String content;

        @Schema(description = "选项列表（单选/多选）")
        private List<String> options;

        @Schema(description = "是否必填")
        private Boolean required;
    }
}