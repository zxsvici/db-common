package com.jlhz.ug.dbcommon.r2dbc;

import com.jlhz.ug.dbcommon.core.FilterItem;
import com.jlhz.ug.dbcommon.core.PageRequest;
import com.jlhz.ug.dbcommon.core.PageResult;
import com.jlhz.ug.dbcommon.core.SortItem;
import com.jlhz.ug.dbcommon.metadata.EntityMetadata;
import com.jlhz.ug.dbcommon.metadata.EntityMetadataCache;
import com.jlhz.ug.dbcommon.validator.FilterValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.data.relational.core.query.Query;
import org.springframework.data.relational.core.query.Update;
import org.springframework.data.relational.core.sql.SqlIdentifier;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * R2DBC 响应式过滤器查询仓库实现
 *
 * @param <T> 实体类型
 * @param <ID> 主键类型
 */
public abstract class R2dbcFilterRepositoryImpl<T, ID> implements ReactiveFilterRepository<T, ID> {

    @Autowired
    protected R2dbcEntityTemplate template;

    @Autowired
    protected EntityMetadataCache metadataCache;

    @Autowired(required = false)
    protected FilterValidator filterValidator;

    protected final Class<T> entityClass;

    public R2dbcFilterRepositoryImpl(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    @Override
    public Class<T> getEntityClass() {
        return entityClass;
    }

    @Override
    public R2dbcEntityTemplate getTemplate() {
        return template;
    }

    protected EntityMetadata getMetadata() {
        return metadataCache.getMetadata(entityClass);
    }

    // ==================== 查询方法 ====================

    @Override
    public Flux<T> findByFilters(FilterItem... filters) {
        return findByFilters(List.of(filters));
    }

    @Override
    public Flux<T> findByFilters(List<FilterItem> filters) {
        return validateFilters(filters)
                .thenMany(Flux.defer(() -> {
                    R2dbcFilterBuilder builder = new R2dbcFilterBuilder(getMetadata())
                            .withFilters(filters);
                    Query query = builder.build();
                    return template.select(entityClass)
                            .matching(query)
                            .all();
                }));
    }

    @Override
    public Mono<T> findOneByFilters(FilterItem... filters) {
        return findOneByFilters(List.of(filters));
    }

    @Override
    public Mono<T> findOneByFilters(List<FilterItem> filters) {
        return validateFilters(filters)
                .then(Mono.defer(() -> {
                    R2dbcFilterBuilder builder = new R2dbcFilterBuilder(getMetadata())
                            .withFilters(filters)
                            .withLimit(1);
                    Query query = builder.build();
                    return template.select(entityClass)
                            .matching(query)
                            .first();
                }));
    }

    @Override
    public Mono<PageResult<T>> findPage(PageRequest pageRequest) {
        if (pageRequest == null) {
            pageRequest = PageRequest.of(1, getMetadata().getFilterable().defaultPageSize());
        }

        final PageRequest request = pageRequest;

        return validatePageRequest(request)
                .then(Mono.defer(() -> {
                    R2dbcFilterBuilder builder = new R2dbcFilterBuilder(getMetadata())
                            .withFilters(request.getFilters())
                            .withSorts(request.getSorts());

                    // 构建计数查询
                    Query countQuery = builder.buildCountQuery();
                    Mono<Long> countMono = template.select(entityClass)
                            .matching(countQuery)
                            .count();

                    // 构建数据查询
                    builder.withPage(request.getPage(), request.getSize());
                    Query dataQuery = builder.build();
                    Flux<T> dataFlux = template.select(entityClass)
                            .matching(dataQuery)
                            .all();

                    return countMono.zipWith(dataFlux.collectList())
                            .map(tuple -> PageResult.of(
                                    request.getPage(),
                                    request.getSize(),
                                    tuple.getT1(),
                                    tuple.getT2()
                            ));
                }));
    }

    @Override
    public Mono<PageResult<T>> findPage(int page, int size, FilterItem... filters) {
        PageRequest request = PageRequest.of(page, size, filters);
        return findPage(request);
    }

    @Override
    public Mono<Long> countByFilters(FilterItem... filters) {
        return countByFilters(List.of(filters));
    }

    @Override
    public Mono<Long> countByFilters(List<FilterItem> filters) {
        return validateFilters(filters)
                .then(Mono.defer(() -> {
                    R2dbcFilterBuilder builder = new R2dbcFilterBuilder(getMetadata())
                            .withFilters(filters);
                    Query query = builder.buildCountQuery();
                    return template.select(entityClass)
                            .matching(query)
                            .count();
                }));
    }

    @Override
    public Mono<Boolean> existsByFilters(FilterItem... filters) {
        return existsByFilters(List.of(filters));
    }

    @Override
    public Mono<Boolean> existsByFilters(List<FilterItem> filters) {
        return countByFilters(filters)
                .map(count -> count > 0);
    }

    @Override
    public Flux<T> streamByFilters(List<FilterItem> filters, SortItem... sorts) {
        return validateFilters(filters)
                .thenMany(Flux.defer(() -> {
                    R2dbcFilterBuilder builder = new R2dbcFilterBuilder(getMetadata())
                            .withFilters(filters);

                    if (sorts != null && sorts.length > 0) {
                        builder.withSorts(List.of(sorts));
                    }

                    Query query = builder.build();
                    return template.select(entityClass)
                            .matching(query)
                            .all();
                }));
    }

    // ==================== 更新方法 ====================

    @Override
    public Mono<Long> updateByFilters(T entity, FilterItem... filters) {
        return updateByFilters(entity, List.of(filters));
    }

    @Override
    public Mono<Long> updateByFilters(T entity, List<FilterItem> filters) {
        return validateFilters(filters)
                .then(Mono.defer(() -> {
                    R2dbcFilterBuilder builder = new R2dbcFilterBuilder(getMetadata())
                            .withFilters(filters);
                    Query query = builder.buildCountQuery();

                    // 构建 Update
                    Update update = buildUpdate(entity);

                    return template.update(entityClass)
                            .matching(query)
                            .apply(update);
                }));
    }

    // ==================== 删除方法 ====================

    @Override
    public Mono<Long> deleteByFilters(FilterItem... filters) {
        return deleteByFilters(List.of(filters));
    }

    @Override
    public Mono<Long> deleteByFilters(List<FilterItem> filters) {
        return validateFilters(filters)
                .then(Mono.defer(() -> {
                    R2dbcFilterBuilder builder = new R2dbcFilterBuilder(getMetadata())
                            .withFilters(filters);
                    Query query = builder.buildCountQuery();

                    // 如果有软删除配置，执行更新而不是删除
                    if (getMetadata().getFilterable().softDelete()) {
                        String deleteField = getMetadata().getFilterable().softDeleteField();
                        Update update = Update.update(SqlIdentifier.unquoted(deleteField).toString(), true);
                        return template.update(entityClass)
                                .matching(query)
                                .apply(update);
                    } else {
                        return template.delete(entityClass)
                                .matching(query)
                                .all();
                    }
                }));
    }

    // ==================== 私有方法 ====================

    private Mono<Void> validateFilters(List<FilterItem> filters) {
        if (filterValidator == null) {
            return Mono.empty();
        }
        return filterValidator.validate(filters, entityClass);
    }

    private Mono<Void> validatePageRequest(PageRequest request) {
        if (filterValidator == null) {
            return Mono.empty();
        }
        return filterValidator.validate(request, entityClass);
    }

    private Update buildUpdate(T entity) {
        Map<SqlIdentifier, Object> updateMap = new HashMap<>();

        // 使用反射获取所有非空字段
        java.lang.reflect.Field[] fields = entityClass.getDeclaredFields();
        for (java.lang.reflect.Field field : fields) {
            field.setAccessible(true);
            try {
                Object value = field.get(entity);
                if (value != null) {
                    updateMap.put(SqlIdentifier.unquoted(field.getName()), value);
                }
            } catch (IllegalAccessException e) {
                // 忽略无法访问的字段
            }
        }

        return Update.from(updateMap);
    }
}
