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
 * @since 2026-05-19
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

    @Schema(description = "来源student表 ID (逻辑外键)")
    private Long studentId;

    @Schema(description = "学号 (冗余于student)")
    private String studentNo;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;


}
