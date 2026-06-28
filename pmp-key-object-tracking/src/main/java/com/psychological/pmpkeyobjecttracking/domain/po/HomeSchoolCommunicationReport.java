package com.psychological.pmpkeyobjecttracking.domain.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 家校汇报表
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-06-22
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("home_school_communication_report")
@Schema(description = "家校汇报表")
public class HomeSchoolCommunicationReport implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID (雪花算法)")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "起始周ID（来源学期周）")
    private Long startSemesterWeeksId;

    @Schema(description = "结束周ID（来源学期周）")
    private Long endSemesterWeeksId;

    @Schema(description = "备注")
    private String note;

    @Schema(description = "家校沟通形式")
    private String communicationForm;

    @Schema(description = "家校沟通时间")
    private LocalDateTime communicationTime;

    @Schema(description = "关联重点关注信息ID（关联 additional_info_of_key_focus.id）")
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

}
