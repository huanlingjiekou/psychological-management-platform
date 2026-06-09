package com.psychological.pmpquestionnaire.domain.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AnsRecordVO {


    @Schema(description = "主键ID (雪花算法)")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private String id;


    @Schema(description = "计划名称")
    private String planName;


    @Schema(description = "分数")
    private BigDecimal score;

    @Schema(description = "提交时间")
    private LocalDateTime submissionTime;

}
