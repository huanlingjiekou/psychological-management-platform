package com.psychological.pmpmessageinbottles.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "交流区VO")
public class DiscussionAreaVO {

    @Schema(description = "内容")
    private String replyContent;

    @Schema(description = "发言者身份：本人/对方")
    private String speaker;

    @Schema(description = "角色描述")
    private String roleDesc;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
