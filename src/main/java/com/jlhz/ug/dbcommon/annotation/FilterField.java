package com.jlhz.ug.dbcommon.annotation;

import com.jlhz.ug.dbcommon.core.FilterType;

import java.lang.annotation.*;

/**
 * 标记字段支持过滤查询
 */
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface FilterField {

    /**
     * 字段别名（用于查询）
     * 默认使用字段名
     */
    String value() default "";

    /**
     * 数据库列名
     * 默认驼峰转下划线
     */
    String column() default "";

    /**
     * 支持的操作符
     * 为空表示支持所有操作符
     */
    FilterType[] operators() default {};

    /**
     * 是否必填字段（查询时必须存在）
     */
    boolean required() default false;

    /**
     * 字段描述
     */
    String description() default "";

    /**
     * 是否允许模糊查询
     */
    boolean allowLike() default true;

    /**
     * 最大模糊查询长度（防止过长查询拖慢性能）
     */
    int maxLikeLength() default 100;
}
