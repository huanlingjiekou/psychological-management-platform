package com.psychological.common.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

/**
 * 学期DTO
 */
@Data
@Schema(description = "学期信息")
public class SemesterDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "学期名")
    private String semesterName;

    @Schema(description = "开始时间")
    private LocalDate startTime;

    @Schema(description = "结束时间")
    private LocalDate endTime;

    @Schema(description = "总周数")
    private Integer totalWeeks;
}
