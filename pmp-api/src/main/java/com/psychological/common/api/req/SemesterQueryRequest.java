package com.psychological.common.api.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

/**
 * 查询学期列表请求
 */
@Data
@Schema(description = "查询学期列表请求")
public class SemesterQueryRequest {

    @Schema(description = "查询之后的几个学期", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer durationSemester;

    @Schema(description = "学期时间锚点，所落在的学期也算为查询目标", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate semesterPoint;
}
