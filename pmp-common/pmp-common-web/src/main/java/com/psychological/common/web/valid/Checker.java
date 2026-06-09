package com.psychological.common.web.valid;

public interface Checker<T> {
    default void check() {
    }

    default void check(T data) {
    }
}
