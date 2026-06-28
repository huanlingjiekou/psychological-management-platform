package com.psychological.pmpinformationmanagement.domain.vo;

import com.psychological.common.web.annotation.LongToString;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

/**
 * 学期周次VO
 */
@Data
@Schema(description = "学期周次信息")
public class SemesterWeeksVO {

    @Schema(description = "主键ID")
    @LongToString
    private Long id;

    @Schema(description = "关联学期ID")
    @LongToString
    private Long semesterId;

    @Schema(description = "周数")
    private Integer weekNumber;

    @Schema(description = "本周开始日期")
    private LocalDate weekStartDate;

    @Schema(description = "本周结束日期")
    private LocalDate weekEndDate;
}
