package com.psychological.pmpauth.domain.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import java.io.Serializable;
import com.psychological.common.web.enums.GenderEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 用户表
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-05-17
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("user")
@Schema(description = "用户表")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private Long id;

    @TableField("account")
    @Schema(description = "账号")
    private String account;

    @TableField("password")
    @Schema(description = "密码")
    private String password;

    @TableField("real_name")
    @Schema(description = "姓名")
    private String realName;

    @TableField("phone_number")
    @Schema(description = "手机号")
    private String phoneNumber;

    @TableField("gender")
    @Schema(description = "性别 (0:女 1:男)")
    private GenderEnum gender;

    @TableField("role_id")
    @Schema(description = "关联角色ID (逻辑外键)")
    private Long roleId;

    @TableField("create_time")
    @Schema(description = "创建时间")
    private LocalDateTime createTime;


}
