package com.psychological.pmpinformationmanagement.domain.vo;

import com.psychological.common.web.annotation.LongToString;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 学期列表包装VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "学期列表包装VO")
public class SemesterListVO {

    @Schema(description = "学期列表")
    private List<SemesterVO> semesters;

    @Schema(description = "默认学期ID（当前时间所在学期或最晚的学期）")
    @LongToString
    private Long defaultSemesterId;
}