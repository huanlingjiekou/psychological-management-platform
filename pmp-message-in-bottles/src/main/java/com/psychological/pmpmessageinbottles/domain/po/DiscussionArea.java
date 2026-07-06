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

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("discussion_area")
@Schema(description = "交流区")
public class DiscussionArea implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "来源user表用户ID")
    private Long userId;

    @Schema(description = "来源bottle_message表瓶子ID")
    private Long bottleId;

    @Schema(description = "回复角色")
    private RespondentRoleEnum respondentRole;

    @Schema(description = "回复内容")
    private String replyContent;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
