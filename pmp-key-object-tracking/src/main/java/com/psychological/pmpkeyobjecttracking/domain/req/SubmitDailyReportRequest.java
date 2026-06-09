package com.psychological.pmpkeyobjecttracking.domain.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "提交每日报告请求")
public class SubmitDailyReportRequest {

    @Schema(description = "学号")
    private String studentNo;

    @Schema(description = "学期")
    private String semester;

    @Schema(description = "周数")
    private String week;

    @Schema(description = "日期")
    private String date;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "状态评价 (0:优, 1:良, 2:劣)")
    private Integer evaluationStatus;
}
