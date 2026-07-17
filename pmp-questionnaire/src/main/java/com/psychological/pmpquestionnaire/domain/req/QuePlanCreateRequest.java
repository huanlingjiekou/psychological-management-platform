package com.psychological.pmpquestionnaire.domain.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 问卷计划创建/更新请求
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-05-19
 */
@Data
@Schema(description = "问卷计划创建/更新请求")
public class QuePlanCreateRequest {

    @Schema(description = "问卷模板编号")
    private String queTempleteNumber;

    @Schema(description = "计划名称")
    private String planName;

    @Schema(description = "计划描述")
    private String projectDescription;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "状态 (0:未开始, 1:进行, 2:暂停, 3:结束)")
    private Integer queStatus;

    @Schema(description = "班级ID列表")
    private List<Long> classIds;
}
