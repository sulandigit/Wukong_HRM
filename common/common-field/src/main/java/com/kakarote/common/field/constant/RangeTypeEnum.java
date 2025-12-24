package com.kakarote.common.field.constant;

import lombok.Getter;

/**
 * Enum for range query operations
 * 区间查询所使用的枚举
 *
 * @author admin
 */
@Getter
public enum RangeTypeEnum {

    /**
     * Greater than
     * 大于
     */
    GT("大于"),

    /**
     * Greater than or equal to
     * 大于等于
     */
    GTE("大于等于"),

    /**
     * Less than
     * 小于
     */
    LT("小于"),

    /**
     * Less than or equal to
     * 小于等于
     */
    LTE("小于等于");

    private final String name;

    RangeTypeEnum(String name) {
        this.name = name;
    }
}