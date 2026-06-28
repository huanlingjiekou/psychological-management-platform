package com.psychological.pmpkeyobjecttracking.domain.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "更新家校沟通报告请求")
public class UpdateHomeSchoolCommunicationReportRequest {

    @Schema(description = "家校沟通报告ID")
    private Long id;

    @Schema(description = "备注")
    private String note;

    @Schema(description = "家校沟通形式")
    private String communicationForm;

    @Schema(description = "家校沟通时间")
    private LocalDateTime communicationTime;

    @Schema(description = "家校沟通内容记录")
    private String recordOfCommunication;

    @Schema(description = "家校沟通参与者")
    private String participantsInCommunication;
}
