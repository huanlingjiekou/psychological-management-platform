package com.psychological.pmpinformationmanagement.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "辅导员信息")
public class InstructorVO {
    @Schema(description = "主键ID")
    private String id;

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