package com.psychological.pmpkeyobjecttracking.domain.vo;

import com.psychological.common.web.annotation.LongToString;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "家校沟通报告VO")
public class HomeSchoolCommunicationReportVO {

    @Schema(description = "主键ID")
    @LongToString
    private Long id;

    @Schema(description = "起始周ID（来源学期周）")
    @LongToString
    private Long startSemesterWeeksId;

    @Schema(description = "结束周ID（来源学期周）")
    @LongToString
    private Long endSemesterWeeksId;

    @Schema(description = "备注")
    private String note;

    @Schema(description = "家校沟通形式")
    private String communicationForm;

    @Schema(description = "家校沟通时间")
    private LocalDateTime communicationTime;

    @Schema(description = "关联重点关注信息ID")
    @LongToString
    private Long addInfoId;

    @Schema(description = "家校沟通内容记录")
    private String recordOfCommunication;

    @Schema(description = "家校沟通参与者")
    private String participantsInCommunication;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "状态（0：未填，1：已填，2：缺填）")
    private Integer status;

    @Schema(description = "是否可修改（当前时间在周次区间内时为true）")
    private Boolean editable;
}