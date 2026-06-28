package com.psychological.pmpkeyobjecttracking.domain.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "查询周报表请求")
public class QueryWeeklyReportRequest {

    @Schema(description = "重点关注附加信息ID")
    @NotNull(message = "重点关注附加信息ID不能为空")
    private Long addInfoId;

    @Schema(description = "需要查询的周次ID列表")
    @NotEmpty(message = "周次ID列表不能为空")
    @Size(max = 10, message = "周次ID列表最多包含10个元素")
    private List<Long> weekIds;
}
