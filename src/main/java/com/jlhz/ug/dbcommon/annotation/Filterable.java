package com.jlhz.ug.dbcommon.annotation;

import java.lang.annotation.*;

/**
 * 标记实体支持过滤器查询，并指定可查询字段
 */
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Filterable {

    /**
     * 允许查询的字段列表
     * 为空表示允许所有字段（需配合 denyFields 使用）
     */
    String[] allowFields() default {};

    /**
     * 禁止查询的字段列表
     * 优先级高于 allowFields
     */
    String[] denyFields() default {};

    /**
     * 默认排序字段
     */
    String defaultSortField() default "";

    /**
     * 是否默认降序
     */
    boolean defaultSortDesc() default true;

    /**
     * 最大每页大小限制
     */
    int maxPageSize() default 1000;

    /**
     * 默认每页大小
     */
    int defaultPageSize() default 20;

    /**
     * 是否强制添加 deleted=false 条件
     */
    boolean softDelete() default true;

    /**
     * 软删除字段名
     */
    String softDeleteField() default "deleted";
}
