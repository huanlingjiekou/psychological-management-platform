package com.psychological.pmpinformationmanagement.domain.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "班级Excel导入DTO")
public class ClassExcelDTO {

    @ExcelProperty(value = "班级名称", index = 0)
    @Schema(description = "班级名称")
    private String className;

    @ExcelProperty(value = "辅导员编号", index = 1)
    @Schema(description = "辅导员编号")
    private String instructorNo;
}
