package com.psychological.pmpmessageinbottles.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "我的回复VO")
public class MyReplyVO {

    @Schema(description = "漂流瓶ID")
    private Long bottleId;

    @Schema(description = "漂流瓶内容")
    private String bottleContent;

    @Schema(description = "心情标签")
    private String moodTag;

    @Schema(description = "交流回复内容")
    private String replyContent;

    @Schema(description = "漂流瓶创建时间")
    private LocalDateTime createTime;

    @Schema(description = "回复更新时间")
    private LocalDateTime updateTime;
}
