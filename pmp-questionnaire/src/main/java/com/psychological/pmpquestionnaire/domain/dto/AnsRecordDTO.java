package com.psychological.pmpquestionnaire.domain.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class AnsRecordDTO {
    @Schema(description = "主键ID (雪花算法)")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;


    @Schema(description = "提交时间")
    private LocalDateTime submissionTime;

    @Schema(description = "问卷标题")
    private String title;

    @Schema(description = "问卷得分")
    private BigDecimal score;
}
