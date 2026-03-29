package com.jlhz.ug.dbcommon.core;

import lombok.Getter;

/**
 * 过滤操作符枚举
 */
@Getter
public enum FilterType {

    /**
     * 相等 =
     */
    EQ("EQ", "等于", "="),

    /**
     * 不相等 !=
     */
    NE("NE", "不等于", "!="),

    /**
     * 大于 >
     */
    GT("GT", "大于", ">"),

    /**
     * 大于等于 >=
     */
    GTE("GTE", "大于等于", ">="),

    /**
     * 小于 <
     */
    LT("LT", "小于", "<"),

    /**
     * 小于等于 <=
     */
    LTE("LTE", "小于等于", "<="),

    /**
     * 范围 BETWEEN
     */
    BETWEEN("BETWEEN", "范围", "BETWEEN"),

    /**
     * 包含 IN
     */
    IN("IN", "包含", "IN"),

    /**
     * 不包含 NOT IN
     */
    NIN("NIN", "不包含", "NOT IN"),

    /**
     * 模糊匹配 LIKE
     */
    LIKE("LIKE", "模糊匹配", "LIKE"),

    /**
     * 不匹配 NOT LIKE
     */
    NOT_LIKE("NOT_LIKE", "不匹配", "NOT LIKE"),

    /**
     * 为空 IS NULL
     */
    IS_NULL("IS_NULL", "为空", "IS NULL"),

    /**
     * 不为空 IS NOT NULL
     */
    IS_NOT_NULL("IS_NOT_NULL", "不为空", "IS NOT NULL"),

    /**
     * 正则匹配 REGEXP (MySQL) / ~ (PostgreSQL)
     */
    REGEX("REGEX", "正则匹配", "REGEXP"),

    /**
     * JSON包含 (PostgreSQL/MongoDB)
     */
    JSON_CONTAINS("JSON_CONTAINS", "JSON包含", "JSON_CONTAINS"),

    /**
     * 数组包含 (PostgreSQL/MongoDB)
     */
    ARRAY_CONTAINS("ARRAY_CONTAINS", "数组包含", "ARRAY_CONTAINS");

    private final String code;
    private final String name;
    private final String operator;

    FilterType(String code, String name, String operator) {
        this.code = code;
        this.name = name;
        this.operator = operator;
    }

    /**
     * 是否需要值的操作符
     */
    public boolean requiresValue() {
        return this != IS_NULL && this != IS_NOT_NULL;
    }

    /**
     * 是否需要多个值
     */
    public boolean requiresMultipleValues() {
        return this == BETWEEN || this == IN || this == NIN;
    }

    /**
     * 字符串操作符
     */
    public boolean isStringOperation() {
        return this == LIKE || this == NOT_LIKE || this == REGEX;
    }

    /**
     * 根据code获取枚举
     */
    public static FilterType fromCode(String code) {
        for (FilterType value : values()) {
            if (value.code.equalsIgnoreCase(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown filter type: " + code);
    }
}
