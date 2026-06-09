package com.psychological.pmpquestionnaire.domain.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 问卷计划表
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-05-19
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("que_plan")
@Schema(description = "问卷计划表")
public class QuePlan implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID (雪花算法)")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "问卷模板ID (关联que_templete.id)")
    private Long queTempleteId;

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

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
