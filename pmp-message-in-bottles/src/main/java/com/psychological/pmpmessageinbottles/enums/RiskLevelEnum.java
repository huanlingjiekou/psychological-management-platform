package com.psychological.pmpmessageinbottles.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.psychological.common.web.enums.BaseEnum;
import lombok.Getter;

@Getter
public enum RiskLevelEnum implements BaseEnum<Integer> {
    NORMAL(0, "普通"),
    ATTENTION(1, "关注"),
    HIGH_RISK(2, "高危");

    @EnumValue
    private final Integer value;
    private final String desc;

    RiskLevelEnum(Integer value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    public static RiskLevelEnum of(Integer value) {
        if (value == null) {
            return null;
        }
        for (RiskLevelEnum enumObj : values()) {
            if (enumObj.getValue().equals(value)) {
                return enumObj;
            }
        }
        return null;
    }

    public static String desc(Integer value) {
        RiskLevelEnum enumObj = of(value);
        return enumObj != null ? enumObj.getDesc() : null;
    }
}