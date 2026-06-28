package com.psychological.pmpkeyobjecttracking.domain.po;

import java.math.BigDecimal;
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
 * 周报表
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-06-22
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("weekly_report")
@Schema(description = "周报表")
public class WeeklyReport implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID (雪花算法)")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "学期周次ID")
    private Long semesterWeeksId;

    @Schema(description = "下一步拟采取措施")
    private String nextStep;

    @Schema(description = "本周分值")
    private BigDecimal weekScore;

    @Schema(description = "睡眠饮食情况")
    private String sleepDiet;

    @Schema(description = "学习状态")
    private String learningState;

    @Schema(description = "近况概述")
    private String overviewOfRecent;

    @Schema(description = "人际关系")
    private String interpersonalRelationships;

    @Schema(description = "危机情况")
    private String crisisSituation;

    @Schema(description = "重要生活事件")
    private String importantEvents;

    @Schema(description = "自助或求助行为")
    private String seekingHelp;

    @Schema(description = "重点关注附加信息ID（关联 additional_info_of_key_focus.id）")
    private Long addInfoId;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "状态（0：未填，1：已填，2：缺填）")
    private Integer status;




}
