package com.psychological.pmpinformationmanagement.domain.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.psychological.common.web.enums.GenderEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "学生Excel导入DTO")
public class StudentExcelDTO {

    @ExcelProperty(value = "学号", index = 0)
    @Schema(description = "学号")
    private String studentNo;

    @ExcelProperty(value = "密码", index = 1)
    @Schema(description = "密码")
    private String password;

    @ExcelProperty(value = "姓名", index = 2)
    @Schema(description = "学生姓名")
    private String studentName;

    @ExcelProperty(value = "性别", index = 3)
    @Schema(description = "性别 (男/女)")
    private String genderStr;

    @ExcelProperty(value = "手机号", index = 4)
    @Schema(description = "手机号")
    private String phoneNumber;

    public GenderEnum getGender() {
        if ("男".equals(genderStr) || "1".equals(genderStr)) {
            return GenderEnum.MALE;
        } else if ("女".equals(genderStr) || "0".equals(genderStr)) {
            return GenderEnum.FEMALE;
        }
        return null;
    }
}
