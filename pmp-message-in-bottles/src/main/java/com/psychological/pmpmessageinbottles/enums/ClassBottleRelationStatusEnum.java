package com.psychological.pmpmessageinbottles.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.psychological.common.web.enums.BaseEnum;
import lombok.Getter;

@Getter
public enum ClassBottleRelationStatusEnum implements BaseEnum<Integer> {
    PENDING(0, "待处理(上报)"),
    PROCESSED(1, "已处理/已阅"),
    ARCHIVED(2, "已归档");

    @EnumValue
    private final Integer value;
    private final String desc;

    ClassBottleRelationStatusEnum(Integer value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    public static ClassBottleRelationStatusEnum of(Integer value) {
        if (value == null) {
            return null;
        }
        for (ClassBottleRelationStatusEnum enumObj : values()) {
            if (enumObj.getValue().equals(value)) {
                return enumObj;
            }
        }
        return null;
    }

    public static String desc(Integer value) {
        ClassBottleRelationStatusEnum enumObj = of(value);
        return enumObj != null ? enumObj.getDesc() : null;
    }
}
