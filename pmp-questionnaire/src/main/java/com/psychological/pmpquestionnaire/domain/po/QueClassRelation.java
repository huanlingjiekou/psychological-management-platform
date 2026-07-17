package com.psychological.pmpquestionnaire.domain.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("que_class_relation")
@Schema(description = "问卷计划与班级关联表")
public class QueClassRelation implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID (自增)")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "班级ID")
    private Long classId;

    @Schema(description = "问卷计划ID")
    private Long quePlanId;
}
