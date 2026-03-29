package com.jlhz.ug.dbcommon.jooq;

import com.jlhz.ug.dbcommon.core.FilterItem;
import com.jlhz.ug.dbcommon.core.FilterType;
import com.jlhz.ug.dbcommon.core.LogicType;
import com.jlhz.ug.dbcommon.core.SortItem;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;
import org.jooq.SelectJoinStep;
import org.jooq.SortField;
import org.jooq.Table;
import org.jooq.impl.DSL;

import java.util.ArrayList;
import java.util.List;

import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.name;

/**
 * jOOQ 过滤器查询构建器
 *
 * <p>将 db-common 的 FilterItem/SortItem 转换为 jOOQ 的 Condition/SortField</p>
 *
 * <p>使用示例：</p>
 * <pre>
 * // 单表查询
 * SelectConditionStep&lt;Record&gt; query = JooqFilterBuilder.builder(dsl)
 *     .select("id", "name", "status")
 *     .from("users")
 *     .where(filters)
 *     .build();
 *
 * // 多表关联查询
 * SelectConditionStep&lt;Record&gt; query = JooqFilterBuilder.builder(dsl)
 *     .select("u.id", "u.name", "d.name as dept_name")
 *     .from("users", "u")
 *     .leftJoin("departments", "dept_id", "id")
 *     .where(filters)
 *     .orderBy(sorts)
 *     .build();
 * </pre>
 */
public class JooqFilterBuilder {

    private final DSLContext dsl;
    private final List<String> selectFields = new ArrayList<>();
    private Table<?> mainTable;
    private String mainTableAlias;
    private final List<JoinClause> joins = new ArrayList<>();
    private Condition whereCondition = DSL.noCondition();
    private final List<SortField<?>> orderByFields = new ArrayList<>();
    private Integer limit;
    private Integer offset;

    /**
     * 关联子句
     */
    private static class JoinClause {
        final JoinCondition.Type type;
        final Table<?> table;
        final String alias;
        final String mainField;
        final String joinField;
        final List<JoinCondition.OnCondition> extraConditions;

        JoinClause(JoinCondition.Type type, Table<?> table, String alias,
                   String mainField, String joinField,
                   List<JoinCondition.OnCondition> extraConditions) {
            this.type = type;
            this.table = table;
            this.alias = alias;
            this.mainField = mainField;
            this.joinField = joinField;
            this.extraConditions = extraConditions != null ? extraConditions : List.of();
        }
    }

    private JooqFilterBuilder(DSLContext dsl) {
        this.dsl = dsl;
    }

    /**
     * 创建构建器
     */
    public static JooqFilterBuilder builder(DSLContext dsl) {
        return new JooqFilterBuilder(dsl);
    }

    // ==================== SELECT ====================

    /**
     * 选择字段
     */
    public JooqFilterBuilder select(String... fields) {
        for (String f : fields) {
            this.selectFields.add(f);
        }
        return this;
    }

    /**
     * 选择字段
     */
    public JooqFilterBuilder select(List<String> fields) {
        this.selectFields.addAll(fields);
        return this;
    }

    // ==================== FROM ====================

    /**
     * 主表
     */
    public JooqFilterBuilder from(String tableName) {
        this.mainTable = DSL.table(tableName);
        return this;
    }

    /**
     * 主表带别名
     */
    public JooqFilterBuilder from(String tableName, String alias) {
        this.mainTable = DSL.table(tableName).as(alias);
        this.mainTableAlias = alias;
        return this;
    }

    /**
     * 主表
     */
    public JooqFilterBuilder from(Table<?> table) {
        this.mainTable = table;
        return this;
    }

    // ==================== JOIN ====================

    /**
     * LEFT JOIN
     */
    public JooqFilterBuilder leftJoin(String tableName, String mainField, String joinField) {
        return join(JoinCondition.Type.LEFT, tableName, null, mainField, joinField, null);
    }

    /**
     * LEFT JOIN 带别名
     */
    public JooqFilterBuilder leftJoin(String tableName, String alias, String mainField, String joinField) {
        return join(JoinCondition.Type.LEFT, tableName, alias, mainField, joinField, null);
    }

    /**
     * RIGHT JOIN
     */
    public JooqFilterBuilder rightJoin(String tableName, String mainField, String joinField) {
        return join(JoinCondition.Type.RIGHT, tableName, null, mainField, joinField, null);
    }

    /**
     * INNER JOIN
     */
    public JooqFilterBuilder innerJoin(String tableName, String mainField, String joinField) {
        return join(JoinCondition.Type.INNER, tableName, null, mainField, joinField, null);
    }

    /**
     * FULL JOIN
     */
    public JooqFilterBuilder fullJoin(String tableName, String mainField, String joinField) {
        return join(JoinCondition.Type.FULL, tableName, null, mainField, joinField, null);
    }

    /**
     * 通用关联方法
     */
    public JooqFilterBuilder join(JoinCondition joinCondition) {
        Table<?> table = DSL.table(joinCondition.getTableName());
        joins.add(new JoinClause(
                joinCondition.getType(),
                table,
                joinCondition.getAlias(),
                joinCondition.getMainField(),
                joinCondition.getJoinField(),
                joinCondition.getExtraConditions()
        ));
        return this;
    }

    private JooqFilterBuilder join(JoinCondition.Type type, String tableName, String alias,
                                    String mainField, String joinField,
                                    List<JoinCondition.OnCondition> extraConditions) {
        Table<?> table = DSL.table(tableName);
        joins.add(new JoinClause(type, table, alias, mainField, joinField, extraConditions));
        return this;
    }

    // ==================== WHERE ====================

    /**
     * 添加过滤条件
     */
    public JooqFilterBuilder where(List<FilterItem> filters) {
        if (filters != null && !filters.isEmpty()) {
            Condition filterCondition = buildFilterCondition(filters);
            this.whereCondition = this.whereCondition.and(filterCondition);
        }
        return this;
    }

    /**
     * 添加过滤条件
     */
    public JooqFilterBuilder where(FilterItem... filters) {
        if (filters != null && filters.length > 0) {
            return where(List.of(filters));
        }
        return this;
    }

    /**
     * 添加自定义条件
     */
    public JooqFilterBuilder where(Condition condition) {
        this.whereCondition = this.whereCondition.and(condition);
        return this;
    }

    // ==================== ORDER BY ====================

    /**
     * 添加排序
     */
    public JooqFilterBuilder orderBy(List<SortItem> sorts) {
        if (sorts != null) {
            for (SortItem sort : sorts) {
                this.orderByFields.add(buildSortField(sort));
            }
        }
        return this;
    }

    /**
     * 添加排序
     */
    public JooqFilterBuilder orderBy(SortItem... sorts) {
        if (sorts != null) {
            return orderBy(List.of(sorts));
        }
        return this;
    }

    /**
     * 添加自定义排序
     */
    public JooqFilterBuilder orderBy(SortField<?>... fields) {
        if (fields != null) {
            for (SortField<?> f : fields) {
                this.orderByFields.add(f);
            }
        }
        return this;
    }

    // ==================== LIMIT/OFFSET ====================

    /**
     * 设置分页
     */
    public JooqFilterBuilder limit(int limit) {
        this.limit = limit;
        return this;
    }

    /**
     * 设置偏移量
     */
    public JooqFilterBuilder offset(int offset) {
        this.offset = offset;
        return this;
    }

    /**
     * 设置分页
     */
    public JooqFilterBuilder page(int page, int size) {
        this.limit = size;
        this.offset = (page - 1) * size;
        return this;
    }

    // ==================== BUILD ====================

    /**
     * 构建查询
     */
    @SuppressWarnings("unchecked")
    public SelectJoinStep<Record> build() {
        // 构建 SELECT
        SelectJoinStep<Record> query;
        if (selectFields.isEmpty()) {
            query = dsl.select().from(mainTable);
        } else {
            Field<?>[] fields = selectFields.stream()
                    .map(this::parseField)
                    .toArray(Field[]::new);
            query = dsl.select(fields).from(mainTable);
        }

        // 构建 JOIN
        for (JoinClause join : joins) {
            query = applyJoin(query, join);
        }

        return query;
    }

    /**
     * 构建完整查询（包含 WHERE）
     */
    public Select<Record> buildWithWhere() {
        SelectJoinStep<Record> query = build();
        return query.where(whereCondition);
    }

    /**
     * 构建完整查询（包含所有条件）
     */
    public Select<Record> buildFull() {
        Select<Record> query = buildWithWhere();

        // 添加 ORDER BY
        if (!orderByFields.isEmpty()) {
            query = query.orderBy(orderByFields);
        }

        // 添加分页
        if (limit != null) {
            if (offset != null) {
                query = query.limit(offset, limit);
            } else {
                query = query.limit(limit);
            }
        }

        return query;
    }

    // ==================== 私有方法 ====================

    private Field<?> parseField(String fieldName) {
        // 处理带别名的字段：u.id 或 "u"."id"
        if (fieldName.contains(".")) {
            String[] parts = fieldName.split("\\.");
            if (parts.length == 2) {
                return field(name(parts[0], parts[1]));
            }
        }
        return field(name(fieldName));
    }

    @SuppressWarnings("unchecked")
    private SelectJoinStep<Record> applyJoin(SelectJoinStep<Record> query, JoinClause join) {
        Table<?> joinTable = join.alias != null ? join.table.as(join.alias) : join.table;

        // 构建 ON 条件
        Field<Object> mainField = (Field<Object>) resolveField(join.mainField);
        Field<Object> joinField = (Field<Object>) resolveField(join.alias != null ? join.alias + "." + join.joinField : join.joinField);

        Condition onCondition = mainField.eq(joinField);

        // 添加额外关联条件
        for (JoinCondition.OnCondition extra : join.extraConditions) {
            Field<Object> extraMain = (Field<Object>) resolveField(extra.getMainField());
            Field<Object> extraJoin = (Field<Object>) resolveField(join.alias != null ? join.alias + "." + extra.getJoinField() : extra.getJoinField());
            onCondition = onCondition.and(extraMain.eq(extraJoin));
        }

        return switch (join.type) {
            case LEFT -> query.leftJoin(joinTable).on(onCondition);
            case RIGHT -> query.rightJoin(joinTable).on(onCondition);
            case INNER -> query.innerJoin(joinTable).on(onCondition);
            case FULL -> query.fullJoin(joinTable).on(onCondition);
        };
    }

    private Field<?> resolveField(String fieldName) {
        if (fieldName.contains(".")) {
            String[] parts = fieldName.split("\\.");
            return field(name(parts[0], parts[1]));
        }
        return field(name(fieldName));
    }

    private Condition buildFilterCondition(List<FilterItem> filters) {
        Condition result = DSL.noCondition();

        for (FilterItem filter : filters) {
            Condition itemCondition = buildSingleCondition(filter);

            LogicType logic = filter.getLogicType() != null ? filter.getLogicType() : LogicType.AND;

            if (logic == LogicType.OR) {
                result = result.or(itemCondition);
            } else {
                result = result.and(itemCondition);
            }
        }

        return result;
    }

    @SuppressWarnings("unchecked")
    private Condition buildSingleCondition(FilterItem filter) {
        if (filter.getChildren() != null && !filter.getChildren().isEmpty()) {
            // 嵌套条件
            Condition nested = buildFilterCondition(filter.getChildren());
            return nested;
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

    private SortField<?> buildSortField(SortItem sort) {
        Field<?> field = resolveField(sort.getField());
        return sort.isAsc() ? field.asc() : field.desc();
    }
}
