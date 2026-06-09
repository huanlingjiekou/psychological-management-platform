package com.psychological.common.web.enums;

import com.baomidou.mybatisplus.annotation.IEnum;
import lombok.Getter;

@Getter
public enum GenderEnum implements BaseEnum<Integer>, IEnum<Integer> {
    FEMALE(0, "女"),
    MALE(1, "男");

    private final Integer value;
    private final String desc;

    GenderEnum(Integer value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    public static GenderEnum of(Integer value) {
        if (value == null) {
            return null;
        }
        for (GenderEnum enumValue : values()) {
            if (enumValue.getValue().equals(value)) {
                return enumValue;
            }
        }
        return null;
    }

    public static String desc(Integer value) {
        GenderEnum enumValue = of(value);
        return enumValue != null ? enumValue.getDesc() : null;
    }
}
