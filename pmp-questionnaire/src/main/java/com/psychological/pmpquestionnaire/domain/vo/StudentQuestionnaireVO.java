package com.psychological.pmpquestionnaire.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "学生问卷信息")
public class StudentQuestionnaireVO {

    @Schema(description = "计划ID")
    private String id;

    @Schema(description = "回答记录ID")
    private String ansRecordId;

    @Schema(description = "问卷模板编号")
    private String queTempleteNumber;

    @Schema(description = "问卷模板名称")
    private String templateName;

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

    @Schema(description = "状态名称")
    private String statusName;

    @Schema(description = "是否完成")
    private String isFinished;


}