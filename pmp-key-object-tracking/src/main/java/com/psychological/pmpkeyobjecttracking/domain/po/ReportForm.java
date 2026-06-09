package com.psychological.pmpkeyobjecttracking.domain.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.time.LocalDate;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 报告表
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-05-19
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("report_form")
@Schema(description = "报告表")
public class ReportForm implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID (雪花算法)")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "来源student表 ID (逻辑外键)")
    private Long studentId;

    @Schema(description = "学号 (冗余于student)")
    private String studentNo;

    @Schema(description = "当日描述")
    private String dailyDescription;

    @Schema(description = "状态评价 (0:优, 1:良, 2:劣)")
    private Integer evaluationStatus;

    @Schema(description = "状态 (0:缺填, 1:正常, 2:补填)")
    private Integer reportStatus;

    @Schema(description = "上报日期")
    private LocalDate reportDate;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;


}
