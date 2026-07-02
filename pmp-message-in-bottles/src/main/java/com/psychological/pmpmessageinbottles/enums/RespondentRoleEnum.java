package com.psychological.pmpmessageinbottles.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.psychological.common.web.enums.BaseEnum;
import lombok.Getter;

@Getter
public enum RespondentRoleEnum implements BaseEnum<Integer> {
    COMMITTEE_MEMBER(1, "心理委员"),
    INSTRUCTOR(2, "辅导员"),
    STUDENT(3, "用户本人");

    @EnumValue
    private final Integer value;
    private final String desc;

    RespondentRoleEnum(Integer value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    public static RespondentRoleEnum of(Integer value) {
        if (value == null) {
            return null;
        }
        for (RespondentRoleEnum enumObj : values()) {
            if (enumObj.getValue().equals(value)) {
                return enumObj;
            }
        }
        return null;
    }

    public static String desc(Integer value) {
        RespondentRoleEnum enumObj = of(value);
        return enumObj != null ? enumObj.getDesc() : null;
    }
}