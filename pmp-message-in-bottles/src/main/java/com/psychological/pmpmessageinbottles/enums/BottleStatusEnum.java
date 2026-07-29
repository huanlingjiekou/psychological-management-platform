package com.psychological.pmpmessageinbottles.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.psychological.common.web.enums.BaseEnum;
import lombok.Getter;

@Getter
public enum BottleStatusEnum implements BaseEnum<Integer> {
    PENDING(0, "待审核"),
    PROCESSING(1, "处理中"),
    PROCESSED(2, "已处理"),
    TRANSFERRED_TO_INSTRUCTOR(3, "已转交辅导员"),
    REJECTED(4, "不通过");

    @EnumValue
    private final Integer value;
    private final String desc;

    BottleStatusEnum(Integer value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    public static BottleStatusEnum of(Integer value) {
        if (value == null) {
            return null;
        }
        for (BottleStatusEnum enumObj : values()) {
            if (enumObj.getValue().equals(value)) {
                return enumObj;
            }
        }
        return null;
    }

    public static String desc(Integer value) {
        BottleStatusEnum enumObj = of(value);
        return enumObj != null ? enumObj.getDesc() : null;
    }
}