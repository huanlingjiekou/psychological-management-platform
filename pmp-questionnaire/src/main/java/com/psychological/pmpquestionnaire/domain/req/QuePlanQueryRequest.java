package com.psychological.pmpquestionnaire.domain.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 问卷计划查询请求
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-05-19
 */
@Data
@Schema(description = "问卷计划查询请求")
public class QuePlanQueryRequest {

    @Schema(description = "计划名称")
    private String planName;

    @Schema(description = "状态")
    private Integer queStatus;
}
