package com.jlhz.ug.dbcommon.exception;

/**
 * 过滤器异常
 */
public class FilterException extends RuntimeException {

    private final String field;
    private final String code;

    public FilterException(String message) {
        super(message);
        this.field = null;
        this.code = "FILTER_ERROR";
    }

    public FilterException(String code, String message) {
        super(message);
        this.field = null;
        this.code = code;
    }

    public FilterException(String field, String code, String message) {
        super(message);
        this.field = field;
        this.code = code;
    }

    public FilterException(String message, Throwable cause) {
        super(message, cause);
        this.field = null;
        this.code = "FILTER_ERROR";
    }

    public String getField() {
        return field;
    }

    public String getCode() {
        return code;
    }

    // 工厂方法
    public static FilterException invalidField(String field, String message) {
        return new FilterException(field, "INVALID_FIELD",
                String.format("字段 '%s' 无效: %s", field, message));
    }

    public static FilterException unsupportedOperator(String field, String operator) {
        return new FilterException(field, "UNSUPPORTED_OPERATOR",
                String.format("字段 '%s' 不支持操作符 '%s'", field, operator));
    }

    public static FilterException invalidValue(String field, String message) {
        return new FilterException(field, "INVALID_VALUE",
                String.format("字段 '%s' 值无效: %s", field, message));
    }

    public static FilterException typeMismatch(String field, Class<?> expected, Class<?> actual) {
        return new FilterException(field, "TYPE_MISMATCH",
                String.format("字段 '%s' 类型不匹配, 期望: %s, 实际: %s",
                        field, expected.getSimpleName(), actual.getSimpleName()));
    }

    public static FilterException complexityExceeded(String message) {
        return new FilterException("COMPLEXITY_EXCEEDED", message);
    }

    public static FilterException permissionDenied(String field) {
        return new FilterException(field, "PERMISSION_DENIED",
                String.format("没有权限查询字段 '%s'", field));
    }
}
