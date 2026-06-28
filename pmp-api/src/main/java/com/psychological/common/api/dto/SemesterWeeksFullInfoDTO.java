package com.psychological.common.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

/**
 * 学期周次完整信息DTO
 */
@Data
@Schema(description = "学期周次完整信息")
public class SemesterWeeksFullInfoDTO {

    @Schema(description = "周次ID")
    private Long id;

    @Schema(description = "关联学期ID")
    private Long semesterId;

    @Schema(description = "学期名")
    private String semesterName;

    @Schema(description = "学期开始时间")
    private LocalDate semesterStartTime;

    @Schema(description = "学期结束时间")
    private LocalDate semesterEndTime;

    @Schema(description = "学期总周数")
    private Integer semesterTotalWeeks;

    @Schema(description = "周数")
    private Integer weekNumber;

    @Schema(description = "本周开始日期")
    private LocalDate weekStartDate;

    @Schema(description = "本周结束日期")
    private LocalDate weekEndDate;
}
