package com.psychological.pmpmessageinbottles.domain.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "漂流瓶历史查询请求")
public class BottleHistoryRequest {

    @Schema(description = "状态（待审核/处理中/已处理/已转交辅导员/不通过）")
    private String status;

    @Schema(description = "页码（从1开始）")
    private Integer pageNum = 1;

    @Schema(description = "每页大小")
    private Integer pageSize = 10;
}
