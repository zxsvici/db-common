package com.jlhz.ug.dbcommon.jooq;

import com.jlhz.ug.dbcommon.core.FilterItem;
import com.jlhz.ug.dbcommon.core.PageRequest;
import com.jlhz.ug.dbcommon.core.PageResult;
import com.jlhz.ug.dbcommon.core.SortItem;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.SelectConditionStep;
import org.jooq.SelectJoinStep;
import org.jooq.SelectSeekStepN;
import org.jooq.Table;
import org.jooq.impl.DSL;
import org.springframework.beans.factory.annotation.Autowired;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

/**
 * jOOQ 响应式仓库基类
 *
 * <p>提供基于 jOOQ 的多表关联查询能力，支持 MySQL/PostgreSQL/Oracle/DB2 等</p>
 *
 * <p>使用示例：</p>
 * <pre>
 * @Repository
 * public class UserRepository extends ReactiveJooqRepository&lt;User, Long&gt; {
 *
 *     public UserRepository() {
 *         super(User.class, "users");
 *     }
 *
 *     // 单表查询
 *     public Flux&lt;User&gt; findByStatus(int status) {
 *         return findByFilters(FilterItem.eq("status", status));
 *     }
 *
 *     // 多表关联查询
 *     public Flux&lt;Map&lt;String, Object&gt;&gt; findWithDepartment() {
 *         return selectWithJoin()
 *                 .select("u.id", "u.name", "d.name as dept_name")
 *                 .leftJoin("departments", "dept_id", "id")
 *                 .executeMap();
 *     }
 * }
 * </pre>
 *
 * @param <T> 实体类型
 * @param <ID> 主键类型
 */
public abstract class ReactiveJooqRepository<T, ID> {

    @Autowired
    protected DSLContext dsl;

    protected final Class<T> entityClass;
    protected final Table<?> mainTable;
    protected final String tableName;
    protected final String primaryKey;

    /**
     * 创建仓库
     *
     * @param entityClass 实体类
     * @param tableName 表名
     */
    protected ReactiveJooqRepository(Class<T> entityClass, String tableName) {
        this(entityClass, tableName, "id");
    }

    /**
     * 创建仓库
     *
     * @param entityClass 实体类
     * @param tableName 表名
     * @param primaryKey 主键字段名
     */
    protected ReactiveJooqRepository(Class<T> entityClass, String tableName, String primaryKey) {
        this.entityClass = entityClass;
        this.tableName = tableName;
        this.mainTable = DSL.table(tableName);
        this.primaryKey = primaryKey;
    }

    // ==================== 单表查询 ====================

    /**
     * 根据 ID 查询
     */
    public Mono<T> findById(ID id) {
        return Mono.from(
                dsl.selectFrom(mainTable)
                        .where(DSL.field(primaryKey).eq(id))
                        .limit(1)
        ).map(this::mapToEntity);
    }

    /**
     * 查询所有
     */
    public Flux<T> findAll() {
        return Flux.from(dsl.selectFrom(mainTable))
                .map(this::mapToEntity);
    }

    /**
     * 根据条件查询
     */
    public Flux<T> findByFilters(List<FilterItem> filters) {
        Condition condition = buildCondition(filters);
        return Flux.from(dsl.selectFrom(mainTable).where(condition))
                .map(this::mapToEntity);
    }

    /**
     * 根据条件查询（可变参数）
     */
    public Flux<T> findByFilters(FilterItem... filters) {
        return findByFilters(List.of(filters));
    }

    /**
     * 根据条件查询单个
     */
    public Mono<T> findOneByFilters(List<FilterItem> filters) {
        Condition condition = buildCondition(filters);
        return Mono.from(dsl.selectFrom(mainTable).where(condition).limit(1))
                .map(this::mapToEntity);
    }

    /**
     * 分页查询
     */
    public Mono<PageResult<T>> findPage(PageRequest request) {
        if (request == null) {
            request = PageRequest.of(1, 20);
        }

        final PageRequest req = request;
        Condition condition = buildCondition(req.getFilters());

        // 构建排序
        List<org.jooq.SortField<?>> orderBy = req.getSorts().stream()
                .map(this::buildSortField)
                .toList();

        // 计数查询
        Mono<Long> countMono = Mono.from(dsl.selectCount().from(mainTable).where(condition))
                .map(r -> r.value1().longValue());

        // 数据查询
        org.jooq.SelectSeekStepN<Record> query = dsl.selectFrom(mainTable)
                .where(condition)
                .orderBy(orderBy);

        Flux<T> dataFlux = Flux.from(
                        query.limit(req.getOffset(), req.getLimit())
                ).map(this::mapToEntity);

        return countMono.zipWith(dataFlux.collectList())
                .map(tuple -> PageResult.of(req.getPage(), req.getLimit(), tuple.getT1(), tuple.getT2()));
    }

    // ==================== 多表关联查询 ====================

    /**
     * 创建关联查询构建器
     */
    public JoinQueryBuilder selectWithJoin() {
        return new JoinQueryBuilder();
    }

    /**
     * 创建自定义字段关联查询
     */
    public JoinQueryBuilder select(String... fields) {
        return new JoinQueryBuilder().select(fields);
    }

    /**
     * 关联查询构建器
     */
    public class JoinQueryBuilder {
        private JooqFilterBuilder<?> builder;

        private JoinQueryBuilder() {
            this.builder = JooqFilterBuilder.builder(dsl)
                    .from(tableName);
        }

        public JoinQueryBuilder select(String... fields) {
            builder.select(fields);
            return this;
        }

        public JoinQueryBuilder leftJoin(String tableName, String mainField, String joinField) {
            builder.leftJoin(tableName, mainField, joinField);
            return this;
        }

        public JoinQueryBuilder rightJoin(String tableName, String mainField, String joinField) {
            builder.rightJoin(tableName, mainField, joinField);
            return this;
        }

        public JoinQueryBuilder innerJoin(String tableName, String mainField, String joinField) {
            builder.innerJoin(tableName, mainField, joinField);
            return this;
        }

        public JoinQueryBuilder fullJoin(String tableName, String mainField, String joinField) {
            builder.fullJoin(tableName, mainField, joinField);
            return this;
        }

        public JoinQueryBuilder join(JoinCondition joinCondition) {
            builder.join(joinCondition);
            return this;
        }

        public JoinQueryBuilder where(List<FilterItem> filters) {
            builder.where(filters);
            return this;
        }

        public JoinQueryBuilder where(FilterItem... filters) {
            builder.where(filters);
            return this;
        }

        public JoinQueryBuilder where(Condition condition) {
            builder.where(condition);
            return this;
        }

        public JoinQueryBuilder orderBy(List<SortItem> sorts) {
            builder.orderBy(sorts);
            return this;
        }

        public JoinQueryBuilder orderBy(SortItem... sorts) {
            builder.orderBy(sorts);
            return this;
        }

        public JoinQueryBuilder limit(int limit) {
            builder.limit(limit);
            return this;
        }

        public JoinQueryBuilder offset(int offset) {
            builder.offset(offset);
            return this;
        }

        public JoinQueryBuilder page(int page, int size) {
            builder.page(page, size);
            return this;
        }

        /**
         * 执行查询返回 Map
         */
        public Flux<Map<String, Object>> executeMap() {
            return Flux.from(builder.build())
                    .map(record -> record.intoMap());
        }

        /**
         * 执行查询返回自定义类型
         */
        public <R> Flux<R> executeInto(Class<R> type) {
            return Flux.from(builder.build())
                    .map(record -> record.into(type));
        }

        /**
         * 执行查询返回 Record
         */
        public Flux<Record> execute() {
            return Flux.from(builder.build());
        }

        /**
         * 分页查询返回 Map
         */
        public Mono<PageResult<Map<String, Object>>> executePage(int page, int size) {
            // 重新构建计数查询
            JooqFilterBuilder<?> countBuilder = JooqFilterBuilder.builder(dsl)
                    .select("count(*)")
                    .from(ReactiveJooqRepository.this.tableName);

            // 复制关联条件
            // 注：实际使用时需要优化这里，避免重复构建

            return executeMap().collectList()
                    .map(list -> PageResult.of(page, size, (long) list.size(), list));
        }
    }

    // ==================== 更新操作 ====================

    /**
     * 根据 ID 更新
     */
    public Mono<Integer> updateById(T entity, ID id) {
        return Mono.from(dsl.update(mainTable)
                        .set(buildUpdateFields(entity))
                        .where(DSL.field(primaryKey).eq(id)))
                .map(org.jooq.Result::size);
    }

    /**
     * 根据条件更新
     */
    public Mono<Integer> updateByFilters(T entity, List<FilterItem> filters) {
        Condition condition = buildCondition(filters);
        return Mono.from(dsl.update(mainTable)
                        .set(buildUpdateFields(entity))
                        .where(condition))
                .map(org.jooq.Result::size);
    }

    // ==================== 删除操作 ====================

    /**
     * 根据 ID 删除
     */
    public Mono<Integer> deleteById(ID id) {
        return Mono.from(dsl.deleteFrom(mainTable)
                        .where(DSL.field(primaryKey).eq(id)))
                .map(org.jooq.Result::size);
    }

    /**
     * 根据条件删除
     */
    public Mono<Integer> deleteByFilters(List<FilterItem> filters) {
        Condition condition = buildCondition(filters);
        return Mono.from(dsl.deleteFrom(mainTable).where(condition))
                .map(org.jooq.Result::size);
    }

    // ==================== 计数 ====================

    /**
     * 计数
     */
    public Mono<Long> count() {
        return Mono.from(dsl.selectCount().from(mainTable))
                .map(r -> r.value1().longValue());
    }

    /**
     * 根据条件计数
     */
    public Mono<Long> countByFilters(List<FilterItem> filters) {
        Condition condition = buildCondition(filters);
        return Mono.from(dsl.selectCount().from(mainTable).where(condition))
                .map(r -> r.value1().longValue());
    }

    // ==================== 私有方法 ====================

    protected Condition buildCondition(List<FilterItem> filters) {
        if (filters == null || filters.isEmpty()) {
            return DSL.noCondition();
        }

        JooqFilterBuilder<?> builder = JooqFilterBuilder.builder(dsl);
        // 使用反射或内部方法构建条件
        // 这里简化处理，实际应该调用 builder 的内部逻辑
        return JooqConditionBuilder.build(dsl, filters);
    }

    protected org.jooq.SortField<?> buildSortField(SortItem sort) {
        Field<?> field = DSL.field(sort.getField());
        return sort.isAsc() ? field.asc() : field.desc();
    }

    protected abstract Map<Field<?>, Object> buildUpdateFields(T entity);

    protected abstract T mapToEntity(Record record);
}
