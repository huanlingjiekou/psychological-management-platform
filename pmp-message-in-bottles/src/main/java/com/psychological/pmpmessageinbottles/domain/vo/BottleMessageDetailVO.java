package com.psychological.pmpmessageinbottles.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "漂流瓶详情VO")
public class BottleMessageDetailVO {

    @Schema(description = "漂流瓶ID")
    private Long id;

    @Schema(description = "瓶子内容")
    private String content;

    @Schema(description = "心情标签")
    private String moodTag;

    @Schema(description = "状态描述")
    private String statusDesc;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "回复列表（仅已处理状态返回）")
    private List<BottleReplyVO> replies;
}
