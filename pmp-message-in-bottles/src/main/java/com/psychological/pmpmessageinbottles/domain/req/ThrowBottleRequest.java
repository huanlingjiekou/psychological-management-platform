package com.psychological.pmpmessageinbottles.domain.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "抛送漂流瓶请求")
public class ThrowBottleRequest {

    @NotBlank(message = "瓶子内容不能为空")
    @Size(max = 2000, message = "瓶子内容不能超过2000个字符")
    @Schema(description = "瓶子内容")
    private String content;

    @Schema(description = "心情标签数组（如：[焦虑, 迷茫, 开心]）")
    private List<String> moodTags;
}