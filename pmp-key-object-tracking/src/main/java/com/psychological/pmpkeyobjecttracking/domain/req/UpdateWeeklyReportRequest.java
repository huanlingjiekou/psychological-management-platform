package com.psychological.pmpkeyobjecttracking.domain.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "更新周报表请求")
public class UpdateWeeklyReportRequest {

    @Schema(description = "周报表ID")
    private Long id;

    @Schema(description = "下一步拟采取措施")
    private String nextStep;

    @Schema(description = "本周分值")
    private BigDecimal weekScore;

    @Schema(description = "睡眠饮食情况")
    private String sleepDiet;

    @Schema(description = "学习状态")
    private String learningState;

    @Schema(description = "近况概述")
    private String overviewOfRecent;

    @Schema(description = "人际关系")
    private String interpersonalRelationships;

    @Schema(description = "危机情况")
    private String crisisSituation;

    @Schema(description = "重要生活事件")
    private String importantEvents;

    @Schema(description = "自助或求助行为")
    private String seekingHelp;

    @Schema(description = "重点关注附加信息ID（关联 additional_info_of_key_focus.id）")
    private Long addInfoId;
}