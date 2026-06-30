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
import com.psychological.pmpmessageinbottles.enums.RespondentRoleEnum;

/**
 * <p>
 * 审核与操作日志表
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-06-29
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("bottle_audit_log")
@Schema(description = "审核与操作日志表")
public class BottleAuditLog implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID (雪花算法)")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "关联瓶子ID")
    private Long bottleId;

    @Schema(description = "操作人ID（心理委员或辅导员）")
    private Long operatorId;

    @Schema(description = "操作人角色：1-心理委员, 2-辅导员")
    private RespondentRoleEnum operatorRole;

    @Schema(description = "动作类型：VIEW_REAL_NAME-查看实名, MARK_HIGH_RISK-标记高危, TRANSFER-转交, FORCE_CLOSE-强制结单")
    private String actionType;

    @Schema(description = "操作对象BottleMessage表或者BottleReply表")
    private String targetObject;

    @Schema(description = "操作时的IP地址")
    private String ipAddress;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;


}