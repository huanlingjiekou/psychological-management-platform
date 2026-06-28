package com.psychological.pmpinformationmanagement.domain.vo;

import com.psychological.common.web.annotation.LongToString;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 班级VO
 */
@Data
@Schema(description = "班级信息")
public class ClassVO {

    @Schema(description = "主键ID")
    private String id;

    @Schema(description = "班级名")
    private String className;

    @Schema(description = "班级编号")
    private String classNumber;

    @Schema(description = "关联辅导员ID")
    @LongToString
    private Long instructorId;

    @Schema(description = "辅导员姓名")
    private String counselorName;

    @Schema(description = "状态 (0:正常, 1:解散, 2:毕业)")
    private Integer classStatus;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "年级")
    private String grade;

    @Schema(description = "专业")
    private String major;

    @Schema(description = "学生人数")
    private Integer studentCount;
}
