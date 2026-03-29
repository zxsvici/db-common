package com.jlhz.ug.dbcommon.core;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 过滤条件项 - 响应式查询核心模型
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FilterItem {

    /**
     * 字段名称 (支持嵌套路径: user.name)
     */
    private String field;

    /**
     * 操作符
     */
    private FilterType operator;

    /**
     * 值列表
     */
    private List<Object> values;

    /**
     * 逻辑连接符 (AND/OR)
     */
    private LogicType logicType;

    /**
     * 子条件列表（用于复杂嵌套查询）
     */
    private List<FilterItem> children;

    /**
     * 条件组标记（用于分组括号）
     */
    private boolean grouped;

    // ==================== 静态工厂方法 ====================

    public static FilterItem eq(String field, Object value) {
        return FilterItem.builder()
                .field(field)
                .operator(FilterType.EQ)
                .values(singletonList(value))
                .logicType(LogicType.AND)
                .build();
    }

    public static FilterItem ne(String field, Object value) {
        return FilterItem.builder()
                .field(field)
                .operator(FilterType.NE)
                .values(singletonList(value))
                .logicType(LogicType.AND)
                .build();
    }

    public static FilterItem gt(String field, Object value) {
        return FilterItem.builder()
                .field(field)
                .operator(FilterType.GT)
                .values(singletonList(value))
                .logicType(LogicType.AND)
                .build();
    }

    public static FilterItem gte(String field, Object value) {
        return FilterItem.builder()
                .field(field)
                .operator(FilterType.GTE)
                .values(singletonList(value))
                .logicType(LogicType.AND)
                .build();
    }

    public static FilterItem lt(String field, Object value) {
        return FilterItem.builder()
                .field(field)
                .operator(FilterType.LT)
                .values(singletonList(value))
                .logicType(LogicType.AND)
                .build();
    }

    public static FilterItem lte(String field, Object value) {
        return FilterItem.builder()
                .field(field)
                .operator(FilterType.LTE)
                .values(singletonList(value))
                .logicType(LogicType.AND)
                .build();
    }

    public static FilterItem between(String field, Object start, Object end) {
        return FilterItem.builder()
                .field(field)
                .operator(FilterType.BETWEEN)
                .values(Arrays.asList(start, end))
                .logicType(LogicType.AND)
                .build();
    }

    public static FilterItem in(String field, Object... values) {
        return FilterItem.builder()
                .field(field)
                .operator(FilterType.IN)
                .values(flattenValues(values))
                .logicType(LogicType.AND)
                .build();
    }

    public static FilterItem in(String field, Collection<?> values) {
        return FilterItem.builder()
                .field(field)
                .operator(FilterType.IN)
                .values(new ArrayList<>(values))
                .logicType(LogicType.AND)
                .build();
    }

    public static FilterItem nin(String field, Object... values) {
        return FilterItem.builder()
                .field(field)
                .operator(FilterType.NIN)
                .values(flattenValues(values))
                .logicType(LogicType.AND)
                .build();
    }

    public static FilterItem like(String field, String pattern) {
        return FilterItem.builder()
                .field(field)
                .operator(FilterType.LIKE)
                .values(singletonList(pattern))
                .logicType(LogicType.AND)
                .build();
    }

    public static FilterItem contains(String field, String pattern) {
        return like(field, "%" + pattern + "%");
    }

    public static FilterItem startsWith(String field, String prefix) {
        return like(field, prefix + "%");
    }

    public static FilterItem endsWith(String field, String suffix) {
        return like(field, "%" + suffix);
    }

    public static FilterItem isNull(String field) {
        return FilterItem.builder()
                .field(field)
                .operator(FilterType.IS_NULL)
                .values(new ArrayList<>())
                .logicType(LogicType.AND)
                .build();
    }

    public static FilterItem isNotNull(String field) {
        return FilterItem.builder()
                .field(field)
                .operator(FilterType.IS_NOT_NULL)
                .values(new ArrayList<>())
                .logicType(LogicType.AND)
                .build();
    }

    public static FilterItem regex(String field, String pattern) {
        return FilterItem.builder()
                .field(field)
                .operator(FilterType.REGEX)
                .values(singletonList(pattern))
                .logicType(LogicType.AND)
                .build();
    }

    public static FilterItem jsonContains(String field, Object value) {
        return FilterItem.builder()
                .field(field)
                .operator(FilterType.JSON_CONTAINS)
                .values(singletonList(value))
                .logicType(LogicType.AND)
                .build();
    }

    public static FilterItem arrayContains(String field, Object value) {
        return FilterItem.builder()
                .field(field)
                .operator(FilterType.ARRAY_CONTAINS)
                .values(singletonList(value))
                .logicType(LogicType.AND)
                .build();
    }

    // ==================== 条件组合方法 ====================

    public FilterItem and(FilterItem... items) {
        if (this.children == null) {
            this.children = new ArrayList<>();
        }
        // 如果当前条件还没有作为子条件添加，先添加自己
        if (this.children.isEmpty() && this.field != null) {
            // 将自己复制为一个子条件（保留原始逻辑）
            FilterItem self = FilterItem.builder()
                    .field(this.field)
                    .operator(this.operator)
                    .values(new ArrayList<>(this.values != null ? this.values : new ArrayList<>()))
                    .logicType(LogicType.AND)
                    .build();
            this.children.add(self);
        }
        for (FilterItem item : items) {
            item.setLogicType(LogicType.AND);
            this.children.add(item);
        }
        // 清空当前条件，表示现在这是一个组合条件
        this.field = null;
        this.operator = null;
        this.values = null;
        return this;
    }

    public FilterItem or(FilterItem... items) {
        if (this.children == null) {
            this.children = new ArrayList<>();
        }
        // 如果当前条件还没有作为子条件添加，先添加自己
        if (this.children.isEmpty() && this.field != null) {
            // 将自己复制为一个子条件（保留原始逻辑）
            FilterItem self = FilterItem.builder()
                    .field(this.field)
                    .operator(this.operator)
                    .values(new ArrayList<>(this.values != null ? this.values : new ArrayList<>()))
                    .logicType(LogicType.OR)
                    .build();
            this.children.add(self);
        }
        for (FilterItem item : items) {
            item.setLogicType(LogicType.OR);
            this.children.add(item);
        }
        // 清空当前条件，表示现在这是一个组合条件
        this.field = null;
        this.operator = null;
        this.values = null;
        return this;
    }

    public FilterItem group() {
        this.grouped = true;
        return this;
    }

    // ==================== 工具方法 ====================

    private static List<Object> singletonList(Object value) {
        List<Object> list = new ArrayList<>(1);
        list.add(value);
        return list;
    }

    private static List<Object> flattenValues(Object[] values) {
        List<Object> result = new ArrayList<>();
        for (Object value : values) {
            if (value instanceof Collection) {
                result.addAll((Collection<?>) value);
            } else if (value != null) {
                result.add(value);
            }
        }
        return result;
    }

    /**
     * 获取单个值（用于单值操作符）
     */
    public Object getValue() {
        if (values == null || values.isEmpty()) {
            return null;
        }
        return values.get(0);
    }

    /**
     * 校验当前 FilterItem 是否有效
     */
    public boolean isValid() {
        if (field == null || field.isBlank()) {
            return false;
        }
        if (operator == null) {
            return false;
        }
        if (operator.requiresValue() && (values == null || values.isEmpty())) {
            return false;
        }
        if (operator.requiresMultipleValues() && (values == null || values.size() < 2)) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "FilterItem{" +
                "field='" + field + '\'' +
                ", operator=" + operator +
                ", values=" + values +
                ", logicType=" + logicType +
                ", grouped=" + grouped +
                '}';
    }

    // 显式 getter 方法
    public String getField() {
        return field;
    }

    public FilterType getOperator() {
        return operator;
    }

    public List<Object> getValues() {
        return values;
    }

    public LogicType getLogicType() {
        return logicType;
    }

    public List<FilterItem> getChildren() {
        return children;
    }

    public boolean isGrouped() {
        return grouped;
    }

    // 显式 builder 方法
    public static FilterItemBuilder builder() {
        return new FilterItemBuilder();
    }

    public static class FilterItemBuilder {
        private String field;
        private FilterType operator;
        private List<Object> values;
        private LogicType logicType = LogicType.AND;
        private List<FilterItem> children;
        private boolean grouped;

        public FilterItemBuilder field(String field) {
            this.field = field;
            return this;
        }

        public FilterItemBuilder operator(FilterType operator) {
            this.operator = operator;
            return this;
        }

        public FilterItemBuilder values(List<Object> values) {
            this.values = values;
            return this;
        }

        public FilterItemBuilder logicType(LogicType logicType) {
            this.logicType = logicType;
            return this;
        }

        public FilterItemBuilder children(List<FilterItem> children) {
            this.children = children;
            return this;
        }

        public FilterItemBuilder grouped(boolean grouped) {
            this.grouped = grouped;
            return this;
        }

        public FilterItem build() {
            FilterItem item = new FilterItem();
            item.field = this.field;
            item.operator = this.operator;
            item.values = this.values;
            item.logicType = this.logicType;
            item.children = this.children;
            item.grouped = this.grouped;
            return item;
        }
    }
}
