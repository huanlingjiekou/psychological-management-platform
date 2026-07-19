package com.psychological.common.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

import com.psychological.common.web.annotation.LongToString;

@Data
@Schema(description = "重点关注对象附加信息DTO")
public class AdditionalInfoOfKeyFocusDTO {

    @LongToString
    @Schema(description = "主键ID")
    private Long id;

    @LongToString
    @Schema(description = "来源Student表ID")
    private Long studentId;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "基本情况")
    private String basicInformation;

    @Schema(description = "咨询意愿")
    private String consultationIntention;

    @Schema(description = "加入周报时间")
    private LocalDateTime addWeeklyReportingTime;
}