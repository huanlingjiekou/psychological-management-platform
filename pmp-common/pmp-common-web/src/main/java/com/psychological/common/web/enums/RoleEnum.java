package com.psychological.common.web.enums;

import lombok.Getter;

@Getter
public enum RoleEnum implements BaseEnum<Long> {
    COUNSELOR(1L, "辅导员"),
    STUDENT(2L, "学生"),
    SCHOOL_ADMIN(3L, "校管理"),
    ;

    private final Long value;
    private final String desc;

    RoleEnum(Long value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    public static RoleEnum of(Long value) {
        if (value == null) {
            return null;
        }
        for (RoleEnum roleEnum : values()) {
            if (roleEnum.getValue().equals(value)) {
                return roleEnum;
            }
        }
        return null;
    }

    public static String desc(Long value) {
        RoleEnum roleEnum = of(value);
        return roleEnum != null ? roleEnum.getDesc() : null;
    }
}
