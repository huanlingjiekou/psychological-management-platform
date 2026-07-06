package com.psychological.pmpinformationmanagement.domain.vo;

import com.psychological.common.api.dto.AdditionalInfoOfKeyFocusDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 学生详情VO
 */
@Data
@Schema(description = "学生详情")
public class StudentDetailVO {

    @Schema(description = "主键ID")
    private String id;

    @Schema(description = "学号")
    private String studentNo;

    @Schema(description = "学生姓名")
    private String studentName;

    @Schema(description = "性别 (0:女, 1:男)")
    private Integer gender;

    @Schema(description = "手机号")
    private String phoneNumber;

    @Schema(description = "所属班级ID")
    private String classId;

    @Schema(description = "班级名称")
    private String className;

    @Schema(description = "入学时间")
    private LocalDate enrollmentTime;

    @Schema(description = "是否为重点关注对象 (0:否, 1:是)")
    private Boolean isKeyFocus;

    @Schema(description = "是否有历史重点关注记录 (0:否, 1:是)")
    private Integer isHistoryKeyFocus;

    @Schema(description = "重点关注原因")
    private String focusReason;

    @Schema(description = "重点关注对象附加信息")
    private AdditionalInfoOfKeyFocusDTO keyFocusInfo;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
