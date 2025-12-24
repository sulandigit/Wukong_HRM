package com.kakarote.common.field.constant;

import lombok.Getter;

/**
 * Currently supported Elasticsearch field types
 * 目前支持的es字段类型
 *
 * @author zhangzhiwei
 */
@Getter
public enum EsFieldTypeEnum {
    /**
     * Plain single-line text
     * 普通单行文本
     */
    KEYWORD(1),
    /**
     * Date
     * 日期
     */
    DATE(2),
    /**
     * Number
     * 数字
     */
    NUMBER(3),
    /**
     * Nested type
     * 嵌套类型
     */
    NESTED(4),
    /**
     * Date time
     * 日期时间
     */
    DATETIME(5),
    /**
     * Multi-line text
     * 多行文本
     */
    TEXT(6),
    /**
     * Flattened type
     * 关联类型
     */
    FLATTENED(7);

    /**
     * Index
     * 下标
     */
    private final int index;

    EsFieldTypeEnum(int index) {
        this.index = index;
    }

    /**
     * Parse enum by index
     * 根据下标获取枚举
     *
     * @param index Index
     * @return Enum value
     */
    public static EsFieldTypeEnum parse(int index) {
        for (EsFieldTypeEnum value : EsFieldTypeEnum.values()) {
            if (value.index == index) {
                return value;
            }
        }
        return EsFieldTypeEnum.KEYWORD;
    }
}