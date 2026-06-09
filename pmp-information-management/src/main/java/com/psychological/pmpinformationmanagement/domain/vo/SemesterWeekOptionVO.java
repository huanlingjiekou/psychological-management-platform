package com.psychological.pmpinformationmanagement.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "学期和周数选项")
public class SemesterWeekOptionVO {

    @Schema(description = "可选学期列表")
    private List<String> semesters;

    @Schema(description = "可选周数列表")
    private List<String> weeks;

    @Schema(description = "默认选中的学期")
    private String defaultSemester;

    @Schema(description = "默认选中的周数")
    private String defaultWeek;
}
