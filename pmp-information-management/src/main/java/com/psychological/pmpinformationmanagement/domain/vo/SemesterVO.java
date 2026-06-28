package com.psychological.pmpinformationmanagement.domain.vo;

import com.psychological.common.web.annotation.LongToString;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 学期信息VO（精简版）
 */
@Data
@Schema(description = "学期信息VO")
public class SemesterVO {

    @Schema(description = "主键ID")
    @LongToString
    private Long id;

    @Schema(description = "学期名")
    private String semesterName;

    @Schema(description = "总周数")
    private Integer totalWeeks;
}
