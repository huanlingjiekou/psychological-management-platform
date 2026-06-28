package com.psychological.pmpinformationmanagement.domain.vo;

import com.psychological.common.web.annotation.LongToString;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

/**
 * 当前学期周信息VO
 */
@Data
@Schema(description = "当前学期周信息")
public class CurrentSemesterWeekVO {

    @Schema(description = "学期ID")
    @LongToString
    private Long semesterId;

    @Schema(description = "学期名")
    private String semesterName;

    @Schema(description = "学期开始时间")
    private LocalDate semesterStartTime;

    @Schema(description = "学期结束时间")
    private LocalDate semesterEndTime;

    @Schema(description = "学期总周数")
    private Integer semesterTotalWeeks;

    @Schema(description = "周次ID")
    @LongToString
    private Long weekId;

    @Schema(description = "周数")
    private Integer weekNumber;

    @Schema(description = "本周开始日期")
    private LocalDate weekStartDate;

    @Schema(description = "本周结束日期")
    private LocalDate weekEndDate;

    @Schema(description = "当前时间为该学期的第几周")
    private Integer currentWeekOfSemester;
}
