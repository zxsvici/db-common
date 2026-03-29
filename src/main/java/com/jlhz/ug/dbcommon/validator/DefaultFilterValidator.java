package com.jlhz.ug.dbcommon.validator;

import com.jlhz.ug.dbcommon.annotation.FilterField;
import com.jlhz.ug.dbcommon.annotation.Filterable;
import com.jlhz.ug.dbcommon.core.FilterItem;
import com.jlhz.ug.dbcommon.core.FilterType;
import com.jlhz.ug.dbcommon.core.PageRequest;
import com.jlhz.ug.dbcommon.exception.FilterException;
import com.jlhz.ug.dbcommon.metadata.EntityMetadata;
import com.jlhz.ug.dbcommon.metadata.EntityMetadataCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 默认过滤器验证器实现
 */
@Component
public class DefaultFilterValidator implements FilterValidator {

    private static final int MAX_OR_CONDITIONS = 10;
    private static final int MAX_LIKE_CONDITIONS = 5;
    private static final int MAX_IN_VALUES = 1000;
    private static final int MAX_FILTER_DEPTH = 5;

    @Autowired
    private EntityMetadataCache metadataCache;

    @Override
    public Mono<Void> validate(FilterItem filterItem, Class<?> entityClass) {
        if (filterItem == null) {
            return Mono.empty();
        }
        // 对单条 FilterItem 也要执行复杂性检查
        List<FilterItem> items = List.of(filterItem);
        return validateComplexity(items)
                .then(validateFilterItem(filterItem, entityClass, 0)
                        .then());
    }

    @Override
    public Mono<Void> validate(List<FilterItem> filterItems, Class<?> entityClass) {
        if (filterItems == null || filterItems.isEmpty()) {
            return Mono.empty();
        }

        // 验证复杂度
        return validateComplexity(filterItems)
                .thenMany(validateFilterItems(filterItems, entityClass, 0))
                .then();
    }

    @Override
    public Mono<Void> validate(PageRequest pageRequest, Class<?> entityClass) {
        if (pageRequest == null) {
            return Mono.empty();
        }

        Mono<Void> pageValidation = validatePageParams(pageRequest, entityClass);
        Mono<Void> filterValidation = validate(pageRequest.getFilters(), entityClass);
        Mono<Void> sortValidation = validateSorts(pageRequest.getSorts(), entityClass);

        return Mono.zip(pageValidation, filterValidation, sortValidation)
                .then();
    }

    @Override
    public Mono<Void> validateField(String field, Class<?> entityClass) {
        return Mono.fromCallable(() -> {
            EntityMetadata metadata = metadataCache.getMetadata(entityClass);

            // 检查字段是否在禁止列表中
            if (metadata.getDenyFields().contains(field)) {
                throw FilterException.permissionDenied(field);
            }

            // 检查字段是否在允许列表中
            if (!metadata.getAllowFields().isEmpty() && !metadata.getAllowFields().contains(field)) {
                throw FilterException.invalidField(field, "不在允许查询的字段列表中");
            }

            // 检查字段是否存在于实体中
            if (!metadata.hasField(field)) {
                throw FilterException.invalidField(field,
                        String.format("实体 %s 中不存在该字段，可用字段: %s",
                                entityClass.getSimpleName(),
                                String.join(", ", metadata.getAllFieldNames())));
            }

            return true;
        }).then();
    }

    @Override
    public Mono<Void> validateOperator(String field, String operator, Class<?> entityClass) {
        return Mono.fromCallable(() -> {
            EntityMetadata metadata = metadataCache.getMetadata(entityClass);
            FilterField filterField = metadata.getFilterField(field);

            if (filterField == null) {
                return true; // 没有 @FilterField 注解，允许所有操作符
            }

            FilterType[] allowedOperators = filterField.operators();
            if (allowedOperators.length == 0) {
                return true; // 未指定操作符，允许所有
            }

            FilterType operatorEnum;
            try {
                operatorEnum = FilterType.valueOf(operator);
            } catch (IllegalArgumentException e) {
                throw FilterException.unsupportedOperator(field, operator);
            }

            boolean supported = Arrays.stream(allowedOperators)
                    .anyMatch(o -> o == operatorEnum);

            if (!supported) {
                throw FilterException.unsupportedOperator(field, operator);
            }

            return true;
        }).then();
    }

    @Override
    public Mono<Void> validateValue(String field, Object value, Class<?> entityClass) {
        return Mono.fromCallable(() -> {
            EntityMetadata metadata = metadataCache.getMetadata(entityClass);
            Class<?> fieldType = metadata.getFieldType(field);

            if (fieldType == null || value == null) {
                return true;
            }

            // 类型转换检查
            if (!isCompatibleType(fieldType, value)) {
                throw FilterException.typeMismatch(field, fieldType, value.getClass());
            }

            // @FilterField 额外校验
            FilterField filterField = metadata.getFilterField(field);
            if (filterField != null && filterField.allowLike()) {
                if (value instanceof String && ((String) value).length() > filterField.maxLikeLength()) {
                    throw FilterException.invalidValue(field,
                            String.format("模糊查询值长度不能超过 %d", filterField.maxLikeLength()));
                }
            }

            return true;
        }).then();
    }

    // ==================== 私有方法 ====================

    private Mono<Boolean> validateFilterItem(FilterItem item, Class<?> entityClass, int depth) {
        if (depth > MAX_FILTER_DEPTH) {
            return Mono.error(FilterException.complexityExceeded(
                    "查询条件嵌套层级超过限制: " + MAX_FILTER_DEPTH));
        }

        if (item == null) {
            return Mono.just(true);
        }

        // 如果是组合条件（有 children 但没有 field），只验证 children
        if (item.getField() == null && item.getChildren() != null && !item.getChildren().isEmpty()) {
            return validateFilterItems(item.getChildren(), entityClass, depth + 1)
                    .thenReturn(true);
        }

        // 验证字段
        Mono<Void> fieldValidation = validateField(item.getField(), entityClass);

        // 验证操作符
        Mono<Void> operatorValidation = Mono.fromCallable(() -> {
            if (item.getOperator() != null) {
                validateOperator(item.getField(), item.getOperator().name(), entityClass).block();
            }
            return true;
        }).then();

        // 验证值
        Mono<Void> valueValidation = Mono.fromCallable(() -> {
            if (item.getValues() != null && item.getOperator() != null) {
                for (Object value : item.getValues()) {
                    validateValue(item.getField(), value, entityClass).block();
                }
            }
            return true;
        }).then();

        // 验证子条件
        Mono<Void> childrenValidation = Mono.fromCallable(() -> {
            if (item.getChildren() != null) {
                for (FilterItem child : item.getChildren()) {
                    validateFilterItem(child, entityClass, depth + 1).block();
                }
            }
            return true;
        }).then();

        return Mono.zip(fieldValidation, operatorValidation, valueValidation, childrenValidation)
                .thenReturn(true)
                .onErrorResume(e -> {
                    if (e instanceof FilterException) {
                        return Mono.error(e);
                    }
                    return Mono.error(new FilterException("验证失败: " + e.getMessage(), e));
                });
    }

    private Mono<Boolean> validateFilterItems(List<FilterItem> items, Class<?> entityClass, int depth) {
        if (items == null || items.isEmpty()) {
            return Mono.just(true);
        }

        return items.stream()
                .map(item -> validateFilterItem(item, entityClass, depth))
                .reduce(Mono.just(true), (m1, m2) -> m1.then(m2))
                .thenReturn(true);
    }

    private Mono<Void> validateComplexity(List<FilterItem> filterItems) {
        return Mono.fromCallable(() -> {
            // 扁平化所有条件（包括嵌套在 children 中的）
            List<FilterItem> allItems = flattenFilterItems(filterItems);

            int orCount = countOrConditions(allItems);
            if (orCount > MAX_OR_CONDITIONS) {
                throw FilterException.complexityExceeded(
                        String.format("OR 条件数量超过限制: %d (最大允许: %d)", orCount, MAX_OR_CONDITIONS));
            }

            int likeCount = countLikeConditions(allItems);
            if (likeCount > MAX_LIKE_CONDITIONS) {
                throw FilterException.complexityExceeded(
                        String.format("LIKE 条件数量超过限制: %d (最大允许: %d)", likeCount, MAX_LIKE_CONDITIONS));
            }

            // 检查 IN 值数量
            checkInValues(allItems);

            return true;
        }).then();
    }

    /**
     * 扁平化所有 FilterItem，包括嵌套在 children 中的
     */
    private List<FilterItem> flattenFilterItems(List<FilterItem> items) {
        List<FilterItem> result = new ArrayList<>();
        if (items == null) return result;

        for (FilterItem item : items) {
            result.add(item);
            if (item.getChildren() != null) {
                result.addAll(flattenFilterItems(item.getChildren()));
            }
        }
        return result;
    }

    private Mono<Void> validatePageParams(PageRequest pageRequest, Class<?> entityClass) {
        return Mono.fromCallable(() -> {
            EntityMetadata metadata = metadataCache.getMetadata(entityClass);
            Filterable filterable = metadata.getFilterable();

            if (pageRequest.getSize() > filterable.maxPageSize()) {
                throw FilterException.invalidValue("size",
                        String.format("每页大小不能超过 %d", filterable.maxPageSize()));
            }

            if (pageRequest.getPage() < 1) {
                throw FilterException.invalidValue("page", "页码必须大于等于 1");
            }

            return true;
        }).then();
    }

    private Mono<Void> validateSorts(List<com.jlhz.ug.dbcommon.core.SortItem> sorts, Class<?> entityClass) {
        if (sorts == null || sorts.isEmpty()) {
            return Mono.empty();
        }

        return sorts.stream()
                .map(sort -> validateField(sort.getField(), entityClass))
                .reduce(Mono.empty(), (m1, m2) -> m1.then(m2));
    }

    private int countOrConditions(List<FilterItem> items) {
        if (items == null) return 0;
        int count = 0;
        for (FilterItem item : items) {
            if (item.getLogicType() == com.jlhz.ug.dbcommon.core.LogicType.OR) {
                count++;
            }
            if (item.getChildren() != null) {
                count += countOrConditions(item.getChildren());
            }
        }
        return count;
    }

    private int countLikeConditions(List<FilterItem> items) {
        if (items == null) return 0;
        int count = 0;
        for (FilterItem item : items) {
            if (item.getOperator() == FilterType.LIKE || item.getOperator() == FilterType.NOT_LIKE) {
                count++;
            }
            if (item.getChildren() != null) {
                count += countLikeConditions(item.getChildren());
            }
        }
        return count;
    }

    private void checkInValues(List<FilterItem> items) {
        if (items == null) return;
        for (FilterItem item : items) {
            if ((item.getOperator() == FilterType.IN || item.getOperator() == FilterType.NIN)
                    && item.getValues() != null
                    && item.getValues().size() > MAX_IN_VALUES) {
                throw FilterException.invalidValue(item.getField(),
                        String.format("IN 操作符值数量不能超过 %d", MAX_IN_VALUES));
            }
            if (item.getChildren() != null) {
                checkInValues(item.getChildren());
            }
        }
    }

    private boolean isCompatibleType(Class<?> fieldType, Object value) {
        if (fieldType.isInstance(value)) {
            return true;
        }

        // 处理基本类型的包装类
        if (fieldType.isPrimitive()) {
            fieldType = wrapPrimitive(fieldType);
        }

        // 处理数字类型之间的转换
        if (Number.class.isAssignableFrom(fieldType) && value instanceof Number) {
            return true;
        }

        // 处理 String 与其他类型的转换（尝试解析）
        if (value instanceof String) {
            return canParseTo((String) value, fieldType);
        }

        return false;
    }

    private Class<?> wrapPrimitive(Class<?> primitiveType) {
        if (primitiveType == int.class) return Integer.class;
        if (primitiveType == long.class) return Long.class;
        if (primitiveType == double.class) return Double.class;
        if (primitiveType == boolean.class) return Boolean.class;
        if (primitiveType == float.class) return Float.class;
        if (primitiveType == short.class) return Short.class;
        if (primitiveType == byte.class) return Byte.class;
        return primitiveType;
    }

    private boolean canParseTo(String value, Class<?> targetType) {
        try {
            if (targetType == Integer.class || targetType == int.class) {
                Integer.parseInt(value);
            } else if (targetType == Long.class || targetType == long.class) {
                Long.parseLong(value);
            } else if (targetType == Double.class || targetType == double.class) {
                Double.parseDouble(value);
            } else if (targetType == Boolean.class || targetType == boolean.class) {
                Boolean.parseBoolean(value);
            }
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
