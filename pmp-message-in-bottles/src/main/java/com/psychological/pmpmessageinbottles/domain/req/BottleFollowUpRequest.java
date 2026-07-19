package com.psychological.pmpmessageinbottles.domain.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "漂流瓶追问请求")
public class BottleFollowUpRequest {

    @NotNull(message = "漂流瓶ID不能为空")
    @Schema(description = "关联瓶子ID")
    private Long bottleId;

    @NotNull(message = "追问内容不能为空")
    @Size(max = 2000, message = "追问内容不能超过2000个字符")
    @Schema(description = "追问的具体内容")
    private String replyContent;
}
