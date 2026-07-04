package com.psychological.pmpmessageinbottles.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "漂流瓶VO")
public class BottleMessageVO {

    @Schema(description = "漂流瓶ID")
    private Long id;

    @Schema(description = "瓶子内容")
    private String content;

    @Schema(description = "心情标签")
    private String moodTag;
}
