package com.psychological.pmpquestionnaire.domain.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Schema(description = "学生问卷记录VO")
public class StudentQuestionnaireRecordVO {

    @Schema(description = "主键ID (雪花算法)")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private String id;

    @Schema(description = "提交日期")
    private LocalDate date;

    @Schema(description = "问卷标题")
    private String title;

    @Schema(description = "问卷得分")
    private BigDecimal score;
}
