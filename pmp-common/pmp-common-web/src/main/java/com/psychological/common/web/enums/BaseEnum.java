package com.psychological.common.web.enums;

public interface BaseEnum<T> {
    T getValue();

    String getDesc();

    default boolean equalsValue(T value) {
        if (value == null) {
            return false;
        }
        return getValue().equals(value);
    }
}
