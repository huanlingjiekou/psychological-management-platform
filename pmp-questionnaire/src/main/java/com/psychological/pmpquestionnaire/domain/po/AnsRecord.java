package com.psychological.pmpquestionnaire.domain.po;

import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 回答记录表
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-05-19
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("ans_record")
@Schema(description = "回答记录表")
public class AnsRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID (雪花算法)")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "来源que_plan表 (关联计划ID)")
    private Long quePlanId;

    @Schema(description = "来源student表 (关联学生ID)")
    private Long studentId;

    @Schema(description = "来源que_templete表 (冗余模板ID)")
    private Long queTempleteId;

    @Schema(description = "回答JSON (具体答题内容)")
    private String ansDetail;

    @Schema(description = "分数")
    private BigDecimal score;

    @Schema(description = "提交时间")
    private LocalDateTime submissionTime;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;


}
