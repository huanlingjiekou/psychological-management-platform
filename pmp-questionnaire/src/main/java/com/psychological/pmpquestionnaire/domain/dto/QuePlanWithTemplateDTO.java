package com.psychological.pmpquestionnaire.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 问卷计划关联模板查询DTO
 */
@Data
@Schema(description = "问卷计划关联模板信息")
public class QuePlanWithTemplateDTO {

    @Schema(description = "计划主键ID")
    private Long id;

    @Schema(description = "问卷模板ID")
    private Long queTempleteId;

    @Schema(description = "问卷模板编号")
    private String questionnaireNumber;

    @Schema(description = "问卷模板名称")
    private String queTemplateName;

    @Schema(description = "计划名称")
    private String planName;

    @Schema(description = "计划描述")
    private String projectDescription;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "状态 (0:未开始, 1:进行, 2:暂停, 3:结束)")
    private Integer queStatus;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "是否完成")
    private String isFinished;
}
