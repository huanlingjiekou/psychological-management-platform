package com.psychological.pmpmessageinbottles.domain.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import com.psychological.pmpmessageinbottles.enums.RespondentRoleEnum;

/**
 * <p>
 * 回复内容表
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-06-29
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("bottle_reply")
@Schema(description = "回复内容表")
public class BottleReply implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID (雪花算法)")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "关联瓶子ID")
    private Long bottleId;

    @Schema(description = "回复人ID（可能是心理委员ID或辅导员ID）")
    private Long respondentId;

    @Schema(description = "回复人角色：1-心理委员, 2-辅导员")
    private RespondentRoleEnum respondentRole;

    @Schema(description = "回复的具体内容")
    private String replyContent;

    @Schema(description = "是否为追问/后续沟通：0-首次回复, 1-后续追问")
    private Integer isFollowUp;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;


}