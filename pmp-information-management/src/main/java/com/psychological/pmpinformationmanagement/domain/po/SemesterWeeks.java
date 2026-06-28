package com.psychological.pmpinformationmanagement.domain.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.time.LocalDate;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 学期周次明细表
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-06-17
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("semester_weeks")
@Schema(description = "学期周次明细表")
public class SemesterWeeks implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID (雪花算法)")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "关联学期ID (逻辑外键)")
    private Long semesterId;

    @Schema(description = "周数")
    private Integer weekNumber;

    @Schema(description = "本周开始日期")
    private LocalDate weekStartDate;

    @Schema(description = "本周结束日期")
    private LocalDate weekEndDate;


}