package com.psychological.pmpmessageinbottles.domain.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 心理委员配置表
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-06-29
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("committee_member_config")
@Schema(description = "心理委员配置表")
public class CommitteeMemberConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID (雪花算法)")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;


    @Schema(description = "心理委员对应用户id")
    private Long userId;

    @Schema(description = "负责管理的班级代码/ID")
    private String targetClassCode;


    @Schema(description = "状态：1-在职, 0-离职/撤销")
    private Integer status;

    @Schema(description = "任职开始时间")
    private LocalDateTime joinTime;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;


}