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
 * 辅导员表
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-05-18
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("instructor")
@Schema(description = "辅导员表")
public class Instructor implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID (雪花算法)")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "辅导员编号 (冗余于user.account)")
    private String instructorNo;

    @Schema(description = "辅导员姓名 (冗余于user.real_name)")
    private String instructorName;

    @Schema(description = "手机号 (冗余于user.phone)")
    private String phoneNumber;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;


}
