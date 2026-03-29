package com.jlhz.ug.dbcommon.mongo;

import com.jlhz.ug.dbcommon.core.FilterItem;
import com.jlhz.ug.dbcommon.core.FilterType;
import com.jlhz.ug.dbcommon.core.LogicType;
import com.jlhz.ug.dbcommon.core.SortItem;
import com.jlhz.ug.dbcommon.metadata.EntityMetadata;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * MongoDB 过滤器查询构建器
 */
public class MongoFilterBuilder {

    private final EntityMetadata metadata;
    private Criteria criteria;
    private final List<Sort.Order> orders = new ArrayList<>();
    private int offset = 0;
    private int limit = Integer.MAX_VALUE;

    public MongoFilterBuilder(EntityMetadata metadata) {
        this.metadata = metadata;
        this.criteria = new Criteria();
    }

    /**
     * 添加过滤条件
     */
    public MongoFilterBuilder withFilters(List<FilterItem> filters) {
        if (filters == null || filters.isEmpty()) {
            return this;
        }

        // 添加软删除条件
        if (metadata.getFilterable().softDelete()) {
            String deleteField = metadata.getFilterable().softDeleteField();
            criteria = criteria.and(deleteField).is(false);
        }

        // 构建过滤条件
        Criteria filterCriteria = buildCriteria(filters);
        if (filterCriteria != null) {
            criteria = criteria.andOperator(filterCriteria);
        }

        return this;
    }

    /**
     * 添加排序
     */
    public MongoFilterBuilder withSorts(List<SortItem> sorts) {
        if (sorts == null || sorts.isEmpty()) {
            // 使用默认排序
            String defaultSort = metadata.getFilterable().defaultSortField();
            if (!defaultSort.isEmpty()) {
                orders.add(new Sort.Order(
                        metadata.getFilterable().defaultSortDesc()
                                ? Sort.Direction.DESC
                                : Sort.Direction.ASC,
                        defaultSort
                ));
            }
            return this;
        }

        // 按优先级排序
        List<SortItem> sortedSorts = sorts.stream()
                .sorted(java.util.Comparator.comparingInt(SortItem::getPriority))
                .collect(Collectors.toList());

        for (SortItem sort : sortedSorts) {
            orders.add(new Sort.Order(
                    sort.isAsc() ? Sort.Direction.ASC : Sort.Direction.DESC,
                    sort.getField()
            ));
        }

        return this;
    }

    /**
     * 设置分页
     */
    public MongoFilterBuilder withPage(int page, int size) {
        this.offset = (page - 1) * size;
        this.limit = size;
        return this;
    }

    /**
     * 设置偏移量
     */
    public MongoFilterBuilder withOffset(int offset) {
        this.offset = offset;
        return this;
    }

    /**
     * 设置限制
     */
    public MongoFilterBuilder withLimit(int limit) {
        this.limit = limit;
        return this;
    }

    /**
     * 构建 Query
     */
    public Query build() {
        Query query = new Query(criteria);

        if (!orders.isEmpty()) {
            query = query.with(Sort.by(orders));
        }

        if (limit != Integer.MAX_VALUE) {
            query = query.skip(offset).limit(limit);
        }

        return query;
    }

    /**
     * 构建计数 Query（不带分页）
     */
    public Query buildCountQuery() {
        return new Query(criteria);
    }

    /**
     * 获取 Criteria（用于聚合管道）
     */
    public Criteria getCriteria() {
        return criteria;
    }

    // ==================== 私有方法 ====================

    private Criteria buildCriteria(List<FilterItem> filters) {
        if (filters == null || filters.isEmpty()) {
            return null;
        }

        List<Criteria> criteriaList = new ArrayList<>();

        for (FilterItem filter : filters) {
            Criteria itemCriteria = buildSingleCriteria(filter);
            if (itemCriteria != null) {
                criteriaList.add(itemCriteria);
            }
        }

        if (criteriaList.isEmpty()) {
            return null;
        }

        // 处理 AND/OR 逻辑
        Criteria result = null;
        for (int i = 0; i < filters.size(); i++) {
            FilterItem filter = filters.get(i);
            Criteria itemCriteria = buildSingleCriteria(filter);

            if (itemCriteria == null) {
                continue;
            }

            if (result == null) {
                result = itemCriteria;
            } else {
                LogicType logicType = filter.getLogicType() != null ? filter.getLogicType() : LogicType.AND;
                if (logicType == LogicType.OR) {
                    result = new Criteria().orOperator(result, itemCriteria);
                } else {
                    result = new Criteria().andOperator(result, itemCriteria);
                }
            }
        }

        return result;
    }

    private Criteria buildSingleCriteria(FilterItem filter) {
        // 处理子条件
        if (filter.getChildren() != null && !filter.getChildren().isEmpty()) {
            Criteria childrenCriteria = buildCriteria(filter.getChildren());
            if (filter.isGrouped() && childrenCriteria != null) {
                return new Criteria().andOperator(childrenCriteria);
            }
            return childrenCriteria;
        }

        if (filter.getField() == null || filter.getOperator() == null) {
            return null;
        }

        String field = filter.getField();
        FilterType operator = filter.getOperator();
        List<Object> values = filter.getValues();
        Object value = values != null && !values.isEmpty() ? values.get(0) : null;

        return switch (operator) {
            case EQ -> Criteria.where(field).is(value);
            case NE -> Criteria.where(field).ne(value);
            case GT -> Criteria.where(field).gt(value);
            case GTE -> Criteria.where(field).gte(value);
            case LT -> Criteria.where(field).lt(value);
            case LTE -> Criteria.where(field).lte(value);
            case BETWEEN -> {
                if (values != null && values.size() >= 2) {
                    yield Criteria.where(field).gte(values.get(0)).lte(values.get(1));
                }
                yield null;
            }
            case IN -> {
                if (values != null && !values.isEmpty()) {
                    yield Criteria.where(field).in(values);
                }
                yield null;
            }
            case NIN -> {
                if (values != null && !values.isEmpty()) {
                    yield Criteria.where(field).nin(values);
                }
                yield null;
            }
            case LIKE -> {
                if (value != null) {
                    String pattern = value.toString();
                    if (!pattern.contains("%")) {
                        pattern = ".*" + Pattern.quote(pattern) + ".*";
                    } else {
                        // 转换 SQL LIKE 模式为正则
                        pattern = pattern.replace("%", ".*").replace("_", ".");
                    }
                    yield Criteria.where(field).regex(pattern, "i");
                }
                yield null;
            }
            case NOT_LIKE -> {
                if (value != null) {
                    String pattern = value.toString();
                    if (!pattern.contains("%")) {
                        pattern = ".*" + Pattern.quote(pattern) + ".*";
                    } else {
                        pattern = pattern.replace("%", ".*").replace("_", ".");
                    }
                    // MongoDB 不支持直接的 NOT LIKE，使用 $not $regex
                    yield Criteria.where(field).not().regex(pattern, "i");
                }
                yield null;
            }
            case IS_NULL -> Criteria.where(field).isNull();
            case IS_NOT_NULL -> Criteria.where(field).ne(null);
            case REGEX -> {
                if (value != null) {
                    yield Criteria.where(field).regex(value.toString(), "i");
                }
                yield null;
            }
            case JSON_CONTAINS, ARRAY_CONTAINS -> {
                if (value != null) {
                    // MongoDB 数组包含查询
                    yield Criteria.where(field).in(value);
                }
                yield null;
            }
            default -> null;
        };
    }
}
