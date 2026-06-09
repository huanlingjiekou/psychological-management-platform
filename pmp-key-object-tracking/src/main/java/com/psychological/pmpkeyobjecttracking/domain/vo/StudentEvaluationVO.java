package com.psychological.pmpkeyobjecttracking.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "学生评估VO")
public class StudentEvaluationVO {

    @Schema(description = "星期几")
    private String day;

    @Schema(description = "状态评价")
    private String status;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "上报状态 (0:缺填, 1:正常, 2:补填)")
    private Integer reportStatus;
}
