package com.psychological.common.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

/**
 * 学期周次DTO
 */
@Data
@Schema(description = "学期周次信息")
public class SemesterWeeksDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "关联学期ID")
    private Long semesterId;

    @Schema(description = "周数")
    private Integer weekNumber;

    @Schema(description = "本周开始日期")
    private LocalDate weekStartDate;

    @Schema(description = "本周结束日期")
    private LocalDate weekEndDate;
}
