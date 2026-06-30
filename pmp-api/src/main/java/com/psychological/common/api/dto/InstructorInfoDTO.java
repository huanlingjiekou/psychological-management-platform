package com.psychological.common.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 辅导员信息DTO
 */
@Data
@Schema(description = "辅导员信息DTO")
public class InstructorInfoDTO {

    @Schema(description = "辅导员ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "辅导员编号 (来自user.account)")
    private String instructorNo;

    @Schema(description = "辅导员姓名")
    private String instructorName;

    @Schema(description = "手机号")
    private String phoneNumber;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
