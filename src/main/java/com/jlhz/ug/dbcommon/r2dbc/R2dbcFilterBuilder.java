package com.jlhz.ug.dbcommon.r2dbc;

import com.jlhz.ug.dbcommon.core.FilterItem;
import com.jlhz.ug.dbcommon.core.FilterType;
import com.jlhz.ug.dbcommon.core.LogicType;
import com.jlhz.ug.dbcommon.core.SortItem;
import com.jlhz.ug.dbcommon.metadata.EntityMetadata;
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.data.relational.core.query.Query;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * R2DBC 过滤器查询构建器
 */
public class R2dbcFilterBuilder {

    private final EntityMetadata metadata;
    private Criteria criteria;
    private final List<org.springframework.data.domain.Sort.Order> orders = new ArrayList<>();
    private int offset = 0;
    private int limit = Integer.MAX_VALUE;

    public R2dbcFilterBuilder(EntityMetadata metadata) {
        this.metadata = metadata;
        this.criteria = Criteria.empty();
    }

    /**
     * 添加过滤条件
     */
    public R2dbcFilterBuilder withFilters(List<FilterItem> filters) {
        if (filters == null || filters.isEmpty()) {
            return this;
        }

        // 添加软删除条件
        if (metadata.getFilterable().softDelete()) {
            String deleteField = metadata.getFilterable().softDeleteField();
            Criteria softDeleteCriteria = Criteria.where(metadata.getColumnName(deleteField))
                    .is(false);
            criteria = criteria.and(softDeleteCriteria);
        }

        // 构建过滤条件
        Criteria filterCriteria = buildCriteria(filters);
        if (filterCriteria != null && filterCriteria != Criteria.empty()) {
            criteria = criteria.and(filterCriteria);
        }

        return this;
    }

    /**
     * 添加排序
     */
    public R2dbcFilterBuilder withSorts(List<SortItem> sorts) {
        if (sorts == null || sorts.isEmpty()) {
            // 使用默认排序
            String defaultSort = metadata.getFilterable().defaultSortField();
            if (!defaultSort.isEmpty()) {
                orders.add(new org.springframework.data.domain.Sort.Order(
                        metadata.getFilterable().defaultSortDesc()
                                ? org.springframework.data.domain.Sort.Direction.DESC
                                : org.springframework.data.domain.Sort.Direction.ASC,
                        metadata.getColumnName(defaultSort)
                ));
            }
            return this;
        }

        // 按优先级排序
        List<SortItem> sortedSorts = sorts.stream()
                .sorted(java.util.Comparator.comparingInt(SortItem::getPriority))
                .collect(Collectors.toList());

        for (SortItem sort : sortedSorts) {
            orders.add(new org.springframework.data.domain.Sort.Order(
                    sort.isAsc()
                            ? org.springframework.data.domain.Sort.Direction.ASC
                            : org.springframework.data.domain.Sort.Direction.DESC,
                    metadata.getColumnName(sort.getField())
            ));
        }

        return this;
    }

    /**
     * 设置分页
     */
    public R2dbcFilterBuilder withPage(int page, int size) {
        this.offset = (page - 1) * size;
        this.limit = size;
        return this;
    }

    /**
     * 设置偏移量
     */
    public R2dbcFilterBuilder withOffset(int offset) {
        this.offset = offset;
        return this;
    }

    /**
     * 设置限制
     */
    public R2dbcFilterBuilder withLimit(int limit) {
        this.limit = limit;
        return this;
    }

    /**
     * 构建 Query
     */
    public Query build() {
        Query query = Query.query(criteria);

        if (!orders.isEmpty()) {
            query = query.sort(org.springframework.data.domain.Sort.by(orders));
        }

        if (limit != Integer.MAX_VALUE) {
            query = query.limit(limit).offset(offset);
        }

        return query;
    }

    /**
     * 构建计数 Query（不带分页）
     */
    public Query buildCountQuery() {
        return Query.query(criteria);
    }

    // ==================== 私有方法 ====================

    private Criteria buildCriteria(List<FilterItem> filters) {
        if (filters == null || filters.isEmpty()) {
            return Criteria.empty();
        }

        Criteria result = null;

        for (int i = 0; i < filters.size(); i++) {
            FilterItem filter = filters.get(i);
            Criteria itemCriteria = buildSingleCriteria(filter);

            if (itemCriteria == null) {
                continue;
            }

            LogicType logicType = filter.getLogicType() != null ? filter.getLogicType() : LogicType.AND;

            if (result == null) {
                result = itemCriteria;
            } else if (logicType == LogicType.OR) {
                result = result.or(itemCriteria);
            } else {
                result = result.and(itemCriteria);
            }
        }

        return result != null ? result : Criteria.empty();
    }

    private Criteria buildSingleCriteria(FilterItem filter) {
        // 处理子条件
        if (filter.getChildren() != null && !filter.getChildren().isEmpty()) {
            Criteria childrenCriteria = buildCriteria(filter.getChildren());
            if (filter.isGrouped()) {
                // 分组条件
                return childrenCriteria;
            }
            return childrenCriteria;
        }

        if (filter.getField() == null || filter.getOperator() == null) {
            return null;
        }

        String column = metadata.getColumnName(filter.getField());
        FilterType operator = filter.getOperator();
        List<Object> values = filter.getValues();
        Object value = values != null && !values.isEmpty() ? values.get(0) : null;

        return switch (operator) {
            case EQ -> Criteria.where(column).is(value);
            case NE -> Criteria.where(column).not(value);
            case GT -> Criteria.where(column).greaterThan(value);
            case GTE -> Criteria.where(column).greaterThanOrEquals(value);
            case LT -> Criteria.where(column).lessThan(value);
            case LTE -> Criteria.where(column).lessThanOrEquals(value);
            case BETWEEN -> {
                if (values != null && values.size() >= 2) {
                    yield Criteria.where(column).between(values.get(0), values.get(1));
                }
                yield null;
            }
            case IN -> {
                if (values != null && !values.isEmpty()) {
                    yield Criteria.where(column).in(values);
                }
                yield null;
            }
            case NIN -> {
                if (values != null && !values.isEmpty()) {
                    yield Criteria.where(column).notIn(values);
                }
                yield null;
            }
            case LIKE -> {
                if (value != null) {
                    String pattern = value.toString();
                    // 如果 pattern 不包含 %，添加前后模糊匹配
                    if (!pattern.contains("%")) {
                        pattern = "%" + pattern + "%";
                    }
                    yield Criteria.where(column).like(pattern);
                }
                yield null;
            }
            case NOT_LIKE -> {
                if (value != null) {
                    String pattern = value.toString();
                    if (!pattern.contains("%")) {
                        pattern = "%" + pattern + "%";
                    }
                    // NOT LIKE 需要使用 and 条件取反
                    yield Criteria.where(column).notLike(pattern);
                }
                yield null;
            }
            case IS_NULL -> Criteria.where(column).isNull();
            case IS_NOT_NULL -> Criteria.where(column).isNotNull();
            case REGEX -> {
                // R2DBC 不直接支持正则，使用 LIKE 替代
                if (value != null) {
                    yield Criteria.where(column).like("%" + value + "%");
                }
                yield null;
            }
            default -> null;
        };
    }
}
