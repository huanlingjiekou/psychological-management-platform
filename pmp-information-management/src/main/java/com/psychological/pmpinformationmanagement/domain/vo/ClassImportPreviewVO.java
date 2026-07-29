package com.psychological.pmpinformationmanagement.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "班级导入预览VO")
public class ClassImportPreviewVO {

    @Schema(description = "班级名称")
    private String className;

    @Schema(description = "辅导员编号")
    private String instructorNo;

    @Schema(description = "辅导员姓名")
    private String instructorName;

    @Schema(description = "辅导员手机号")
    private String instructorPhone;

    @Schema(description = "辅导员是否存在")
    private Boolean instructorExists;

    @Schema(description = "错误信息")
    private String errorMessage;
}
