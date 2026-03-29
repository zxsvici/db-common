package com.jlhz.ug.dbcommon.core;

import com.jlhz.ug.dbcommon.util.SFunction;

/**
 * Lambda 类型安全的排序构建工具类
 *
 * <p>用法示例：</p>
 * <pre>
 * // 传统字符串方式
 * SortItem.asc("createTime")
 *
 * // Lambda 方式（类型安全）
 * LambdaSort.asc(User::getCreateTime)
 * LambdaSort.desc(User::getUpdateTime, 1)
 * </pre>
 */
public final class LambdaSort {

    private LambdaSort() {
        // 工具类，禁止实例化
    }

    /**
     * 升序排序
     */
    public static <T, R> SortItem asc(SFunction<T, R> field) {
        return SortItem.asc(SFunction.getFieldName(field));
    }

    /**
     * 升序排序（指定优先级）
     */
    public static <T, R> SortItem asc(SFunction<T, R> field, int priority) {
        return SortItem.asc(SFunction.getFieldName(field), priority);
    }

    /**
     * 降序排序
     */
    public static <T, R> SortItem desc(SFunction<T, R> field) {
        return SortItem.desc(SFunction.getFieldName(field));
    }

    /**
     * 降序排序（指定优先级）
     */
    public static <T, R> SortItem desc(SFunction<T, R> field, int priority) {
        return SortItem.desc(SFunction.getFieldName(field), priority);
    }
}
