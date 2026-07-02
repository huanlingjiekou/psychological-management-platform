package com.psychological.pmpmessageinbottles.domain.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.psychological.pmpmessageinbottles.enums.ClassBottleRelationStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("class_bottle_relation")
@Schema(description = "班级-漂流瓶关联表")
public class ClassBottleRelation implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "关联漂流瓶主表ID")
    private Long bottleId;

    @Schema(description = "发送者所属的班级ID")
    private Long classId;

    @Schema(description = "发送者的用户ID")
    private Long userId;

    @Schema(description = "处理状态: 0-待处理(上报), 1-已处理/已阅, 2-已归档")
    private ClassBottleRelationStatusEnum status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
