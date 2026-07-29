package com.psychological.pmpmessageinbottles.domain.vo;

import com.psychological.common.web.annotation.LongToString;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "漂流瓶VO")
public class BottleMessageVO {

    @Schema(description = "漂流瓶ID")
    @LongToString  
    private Long id;

    @Schema(description = "内容")
    private String content;

    @Schema(description = "心情标签")
    private String moodTag;


}
