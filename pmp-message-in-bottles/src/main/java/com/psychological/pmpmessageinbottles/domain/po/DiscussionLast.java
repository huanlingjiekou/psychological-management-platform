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

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("biz_discussion_last")
@Schema(description = "交流区最后回复记录")
public class DiscussionLast implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "来源bottle_message表瓶子ID")
    private Long bottleId;

    @Schema(description = "来源discussion_area表交流ID（最后一条回复）")
    private Long discussionId;

    @Schema(description = "漂流瓶主人ID（发送者userId）")
    private Long senderUserId;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
