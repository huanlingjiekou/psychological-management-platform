package com.psychological.pmpinformationmanagement.domain.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.time.LocalDate;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 学生表
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-05-18
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("student")
@Schema(description = "学生表")
public class Student implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID (雪花算法)")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "学号 (冗余于user.account)")
    private String studentNo;

    @Schema(description = "学生姓名 (冗余于user.real_name)")
    private String studentName;

    @Schema(description = "性别 (冗余于user, 0:女 1:男)")
    private Integer gender;

    @Schema(description = "手机号 (冗余于user)")
    private String phoneNumber;

    @Schema(description = "所属班级ID (冗余于class.id)")
    private Long classId;

    @Schema(description = "学期ID (关联semester表)")
    private Long semesterId;

    @Schema(description = "是否为重点关注对象 (0:否, 1:是)")
    private Boolean isKeyFocus;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;


    /**
     * 是否有重点关注记录 (0:否, 1:是)
     * 冗余字段，用于减少关联查询，优化列表性能
     */
    @Schema(description = "是否有历史重点关注记录")
    private Integer isHistoryKeyFocus;

    /**
     * 家长联系方式
     */
    @Schema(description = "家长联系方式")
    private String parentContact;


}
