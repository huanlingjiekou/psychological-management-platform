package com.psychological.pmpinformationmanagement.domain.vo;

import com.psychological.common.web.annotation.LongToString;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 周次信息VO（精简版）
 */
@Data
@Schema(description = "周次信息VO")
public class WeekNumberVO {

    @Schema(description = "主键ID")
    @LongToString
    private Long id;

    @Schema(description = "周数")
    private Integer weekNumber;

    @Schema(description = "周次开始日期")
    private String weekStartDate;

    @Schema(description = "周次结束日期")
    private String weekEndDate;
}
