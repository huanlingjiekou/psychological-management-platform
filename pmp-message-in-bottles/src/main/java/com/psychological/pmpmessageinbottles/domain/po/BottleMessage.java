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

import com.psychological.pmpmessageinbottles.enums.BottleStatusEnum;
import com.psychological.pmpmessageinbottles.enums.RiskLevelEnum;

/**
 * <p>
 * 漂流瓶消息主表
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-06-29
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("bottle_message")
@Schema(description = "漂流瓶消息主表")
public class BottleMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID (雪花算法)")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "发送者学号（来自用户微服务）")
    private Long senderStudentId;

    @Schema(description = "瓶子内容")
    private String content;

    @Schema(description = "心情标签（如：焦虑-迷茫-开心）")
    private String moodTag;

    @Schema(description = "风险等级：0-普通, 1-关注, 2-高危")
    private RiskLevelEnum riskLevel;

    @Schema(description = "当前认领的心理委员ID（关联 committee_member_config.id）")
    private Long responderCmId;

    @Schema(description = "最终介入的辅导员ID（来自用户微服务）")
    private Long finalInstructorId;

    @Schema(description = "状态机：0-待审核, 1-处理中, 2-已处理, 3-已转交辅导员")
    private BottleStatusEnum status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;


}