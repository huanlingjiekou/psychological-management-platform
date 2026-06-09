package com.psychological.pmpauth.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@Schema(description = "菜单VO")
public class MenuVO implements Serializable {

    @Schema(description = "菜单ID")
    private String id;

    @Schema(description = "菜单名称")
    private String name;

    @Schema(description = "菜单路径")
    private String path;

    @Schema(description = "菜单图标")
    private String icon;

    @Schema(description = "菜单类型: 1-目录, 2-菜单, 3-按钮")
    private Integer type;

    @Schema(description = "子菜单")
    private List<MenuVO> children;
}
