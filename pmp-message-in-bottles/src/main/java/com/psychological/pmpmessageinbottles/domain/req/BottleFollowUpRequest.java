package com.psychological.pmpmessageinbottles.domain.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "漂流瓶追问请求")
public class BottleFollowUpRequest {

    @NotNull(message = "漂流瓶ID不能为空")
    @Schema(description = "漂流瓶ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long bottleId;

    @NotBlank(message = "追问内容不能为空")
    @Schema(description = "追问内容", requiredMode = Schema.RequiredMode.REQUIRED)
    private String replyContent;
}
