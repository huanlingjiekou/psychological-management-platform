package com.psychological.pmpmessageinbottles.domain.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "漂流瓶回复请求")
public class BottleReplyRequest {

    @NotNull(message = "漂流瓶ID不能为空")
    @Schema(description = "关联瓶子ID")
    private Long bottleId;

    @NotNull(message = "回复内容不能为空")
    @Size(max = 2000, message = "回复内容不能超过2000个字符")
    @Schema(description = "回复的具体内容")
    private String replyContent;

    @Schema(description = "是否为追问/后续沟通：0-首次回复, 1-后续追问")
    private Integer isFollowUp;
}
