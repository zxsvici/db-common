package com.jlhz.ug.dbcommon.jooq;

import com.jlhz.ug.dbcommon.core.FilterItem;
import com.jlhz.ug.dbcommon.core.FilterType;
import com.jlhz.ug.dbcommon.core.LogicType;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.impl.DSL;

import java.util.List;

import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.name;

/**
 * jOOQ 条件构建器工具类
 *
 * <p>将 FilterItem 转换为 jOOQ Condition</p>
 */
public class JooqConditionBuilder {

    /**
     * 构建条件
     */
    public static Condition build(DSLContext dsl, List<FilterItem> filters) {
        if (filters == null || filters.isEmpty()) {
            return DSL.noCondition();
        }

        Condition result = DSL.noCondition();

        for (FilterItem filter : filters) {
            Condition itemCondition = buildSingle(dsl, filter);

            LogicType logic = filter.getLogicType() != null ? filter.getLogicType() : LogicType.AND;

            if (logic == LogicType.OR) {
                result = result.or(itemCondition);
            } else {
                result = result.and(itemCondition);
            }
        }

        return result;
    }

    /**
     * 构建单个条件
     */
    @SuppressWarnings("unchecked")
    public static Condition buildSingle(DSLContext dsl, FilterItem filter) {
        // 处理嵌套条件
        if (filter.getChildren() != null && !filter.getChildren().isEmpty()) {
            Condition nested = build(dsl, filter.getChildren());
            return filter.isGrouped() ? DSL.condition(nested) : nested;
        }

        String fieldName = filter.getField();
        FilterType operator = filter.getOperator();
        List<Object> values = filter.getValues();
        Object value = values != null && !values.isEmpty() ? values.get(0) : null;

        Field<Object> field = (Field<Object>) resolveField(fieldName);

        return switch (operator) {
            case EQ -> value == null ? field.isNull() : field.eq(value);
            case NE -> value == null ? field.isNotNull() : field.ne(value);
            case GT -> field.gt(value);
            case GTE -> field.ge(value);
            case LT -> field.lt(value);
            case LTE -> field.le(value);
            case BETWEEN -> {
                if (values != null && values.size() >= 2) {
                    yield field.between(values.get(0), values.get(1));
                }
                yield DSL.noCondition();
            }
            case IN -> {
                if (values != null && !values.isEmpty()) {
                    yield field.in(values);
                }
                yield DSL.noCondition();
            }
            case NIN -> {
                if (values != null && !values.isEmpty()) {
                    yield field.notIn(values);
                }
                yield DSL.noCondition();
            }
            case LIKE -> {
                if (value != null) {
                    String pattern = value.toString();
                    if (!pattern.contains("%")) {
                        pattern = "%" + pattern + "%";
                    }
                    yield field.like(pattern);
                }
                yield DSL.noCondition();
            }
            case NOT_LIKE -> {
                if (value != null) {
                    String pattern = value.toString();
                    if (!pattern.contains("%")) {
                        pattern = "%" + pattern + "%";
                    }
                    yield field.notLike(pattern);
                }
                yield DSL.noCondition();
            }
            case IS_NULL -> field.isNull();
            case IS_NOT_NULL -> field.isNotNull();
            default -> DSL.noCondition();
        };
    }

    /**
     * 解析字段名
     */
    private static Field<?> resolveField(String fieldName) {
        // 处理带别名的字段：u.id 或 "u"."id"
        if (fieldName.contains(".")) {
            String[] parts = fieldName.split("\\.");
            if (parts.length == 2) {
                return field(name(parts[0], parts[1]));
            }
        }
        return field(name(fieldName));
    }
}
