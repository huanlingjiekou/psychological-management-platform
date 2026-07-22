package com.psychological.pmpmessageinbottles.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

import com.psychological.common.web.annotation.LongToString;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "漂流瓶详情VO")
public class BottleMessageDetailVO {

    @Schema(description = "漂流瓶ID")
    @LongToString
    private Long id;

    @Schema(description = "内容")
    private String content;

    @Schema(description = "心情标签")
    private String moodTag;

    @Schema(description = "状态描述")
    private String statusDesc;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "回复")
    private BottleReplyVO reply;

    @Schema(description = "交流区记录")
    private List<DiscussionAreaVO> discussions;
}
