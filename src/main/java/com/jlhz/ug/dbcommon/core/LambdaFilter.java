package com.jlhz.ug.dbcommon.core;

import com.jlhz.ug.dbcommon.util.SFunction;

import java.util.Arrays;
import java.util.Collection;

/**
 * Lambda 类型安全的过滤器构建工具类
 *
 * <p>用法示例：</p>
 * <pre>
 * // 传统字符串方式（容易拼写错误，无类型检查）
 * FilterItem.eq("userName", "张三")
 *
 * // Lambda 方式（类型安全，IDE 自动提示）
 * LambdaFilter.eq(User::getUserName, "张三")
 * LambdaFilter.between(User::getCreateTime, start, end)
 * LambdaFilter.like(User::getEmail, "@example.com")
 * </pre>
 */
public final class LambdaFilter {

    private LambdaFilter() {
        // 工具类，禁止实例化
    }

    /**
     * 等于 =
     */
    public static <T, R> FilterItem eq(SFunction<T, R> field, R value) {
        return FilterItem.eq(SFunction.getFieldName(field), value);
    }

    /**
     * 不等于 !=
     */
    public static <T, R> FilterItem ne(SFunction<T, R> field, R value) {
        return FilterItem.ne(SFunction.getFieldName(field), value);
    }

    /**
     * 大于 >
     */
    public static <T, R extends Comparable<R>> FilterItem gt(SFunction<T, R> field, R value) {
        return FilterItem.gt(SFunction.getFieldName(field), value);
    }

    /**
     * 大于等于 >=
     */
    public static <T, R extends Comparable<R>> FilterItem gte(SFunction<T, R> field, R value) {
        return FilterItem.gte(SFunction.getFieldName(field), value);
    }

    /**
     * 小于 <
     */
    public static <T, R extends Comparable<R>> FilterItem lt(SFunction<T, R> field, R value) {
        return FilterItem.lt(SFunction.getFieldName(field), value);
    }

    /**
     * 小于等于 <=
     */
    public static <T, R extends Comparable<R>> FilterItem lte(SFunction<T, R> field, R value) {
        return FilterItem.lte(SFunction.getFieldName(field), value);
    }

    /**
     * 范围 BETWEEN
     */
    public static <T, R extends Comparable<R>> FilterItem between(SFunction<T, R> field, R start, R end) {
        return FilterItem.between(SFunction.getFieldName(field), start, end);
    }

    /**
     * IN 查询
     */
    @SafeVarargs
    public static <T, R> FilterItem in(SFunction<T, R> field, R... values) {
        return FilterItem.in(SFunction.getFieldName(field), values);
    }

    /**
     * IN 查询（集合）
     */
    public static <T, R> FilterItem in(SFunction<T, R> field, Collection<R> values) {
        return FilterItem.in(SFunction.getFieldName(field), values);
    }

    /**
     * NOT IN 查询
     */
    @SafeVarargs
    public static <T, R> FilterItem nin(SFunction<T, R> field, R... values) {
        return FilterItem.nin(SFunction.getFieldName(field), values);
    }

    /**
     * 模糊匹配 LIKE
     */
    public static <T> FilterItem like(SFunction<T, String> field, String pattern) {
        return FilterItem.like(SFunction.getFieldName(field), pattern);
    }

    /**
     * 包含匹配（自动添加 %）
     */
    public static <T> FilterItem contains(SFunction<T, String> field, String value) {
        return FilterItem.contains(SFunction.getFieldName(field), value);
    }

    /**
     * 开头匹配（自动添加 %）
     */
    public static <T> FilterItem startsWith(SFunction<T, String> field, String prefix) {
        return FilterItem.startsWith(SFunction.getFieldName(field), prefix);
    }

    /**
     * 结尾匹配（自动添加 %）
     */
    public static <T> FilterItem endsWith(SFunction<T, String> field, String suffix) {
        return FilterItem.endsWith(SFunction.getFieldName(field), suffix);
    }

    /**
     * IS NULL
     */
    public static <T, R> FilterItem isNull(SFunction<T, R> field) {
        return FilterItem.isNull(SFunction.getFieldName(field));
    }

    /**
     * IS NOT NULL
     */
    public static <T, R> FilterItem isNotNull(SFunction<T, R> field) {
        return FilterItem.isNotNull(SFunction.getFieldName(field));
    }
}
