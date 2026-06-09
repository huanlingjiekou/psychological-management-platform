package com.psychological.pmpquestionnaire.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * <p>
 * 问卷计划 VO
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-05-19
 */
@Data
@Schema(description = "问卷计划信息")
public class QuePlanVO {

    @Schema(description = "主键ID")
    private String id;

    @Schema(description = "问卷模板编号")
    private String queTempleteNumber;

    @Schema(description = "问卷模板名称")
    private String templateName;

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

    @Schema(description = "状态名称")
    private String statusName;

    @Schema(description = "完成率")
    private String completionRate;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
