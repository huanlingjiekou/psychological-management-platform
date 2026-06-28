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
 * 重点关注对象附加信息表
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-06-22
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("additional_info_of_key_focus")
@Schema(description = "重点关注对象附加信息表")
public class AdditionalInfoOfKeyFocus implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID (雪花算法)")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "来源Student表ID")
    private Long studentId;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "基本情况")
    private String basicInformation;

    @Schema(description = "咨询意愿")
    private String consultationIntention;

    @Schema(description = "加入周报时间")
    private LocalDateTime addWeeklyReportingTime;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;


}
