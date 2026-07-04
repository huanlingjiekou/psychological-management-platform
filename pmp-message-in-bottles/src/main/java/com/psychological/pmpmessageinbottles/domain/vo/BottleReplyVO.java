package com.psychological.pmpmessageinbottles.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "漂流瓶回复VO")
public class BottleReplyVO {

    @Schema(description = "回复内容")
    private String replyContent;

    @Schema(description = "发言者身份：本人/对方")
    private String speaker;

    @Schema(description = "是否为追问：0-首次回复, 1-后续追问")
    private Integer isFollowUp;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
