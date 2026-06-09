package com.psychological.pmpquestionnaire.domain.po;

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
 * 问卷模板表
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-05-19
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("que_templete")
@Schema(description = "问卷模板表")
public class QueTemplete implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID (雪花算法)")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "问卷编号")
    private String questionnaireNumber;

    @Schema(description = "问卷模板名称")
    private String queTemplateName;

    @Schema(description = "问卷模板描述")
    private String queTemDescription;

    @Schema(description = "问卷题目JSON (存储题目结构)")
    private String queTitle;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;


}
