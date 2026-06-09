package com.psychological.pmpinformationmanagement.domain.po;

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
 * 班级表
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-05-18
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("class")
@Schema(description = "班级表")
public class Class implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID (雪花算法)")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "班级名")
    private String className;

    @Schema(description = "班级编号")
    private String classNumber;

    @Schema(description = "关联辅导员ID (逻辑外键)")
    private Long instructorId;

    @Schema(description = "状态 (0:正常, 1:解散, 2:毕业)")
    private Integer classStatus;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;


}
