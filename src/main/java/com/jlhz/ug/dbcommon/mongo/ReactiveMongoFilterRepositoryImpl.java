package com.jlhz.ug.dbcommon.mongo;

import com.jlhz.ug.dbcommon.core.FilterItem;
import com.jlhz.ug.dbcommon.core.PageRequest;
import com.jlhz.ug.dbcommon.core.PageResult;
import com.jlhz.ug.dbcommon.core.SortItem;
import com.jlhz.ug.dbcommon.metadata.EntityMetadata;
import com.jlhz.ug.dbcommon.metadata.EntityMetadataCache;
import com.jlhz.ug.dbcommon.validator.FilterValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * MongoDB 响应式过滤器查询仓库实现
 *
 * @param <T> 实体类型
 * @param <ID> 主键类型
 */
public abstract class ReactiveMongoFilterRepositoryImpl<T, ID> implements ReactiveMongoFilterRepository<T, ID> {

    @Autowired
    protected ReactiveMongoTemplate template;

    @Autowired
    protected EntityMetadataCache metadataCache;

    @Autowired(required = false)
    protected FilterValidator filterValidator;

    protected final Class<T> entityClass;

    public ReactiveMongoFilterRepositoryImpl(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    @Override
    public Class<T> getEntityClass() {
        return entityClass;
    }

    @Override
    public ReactiveMongoTemplate getTemplate() {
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
                    MongoFilterBuilder builder = new MongoFilterBuilder(getMetadata())
                            .withFilters(filters);
                    Query query = builder.build();
                    return template.find(query, entityClass);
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
                    MongoFilterBuilder builder = new MongoFilterBuilder(getMetadata())
                            .withFilters(filters)
                            .withLimit(1);
                    Query query = builder.build();
                    return template.findOne(query, entityClass);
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
                    MongoFilterBuilder builder = new MongoFilterBuilder(getMetadata())
                            .withFilters(request.getFilters())
                            .withSorts(request.getSorts());

                    // 构建计数查询
                    Query countQuery = builder.buildCountQuery();
                    Mono<Long> countMono = template.count(countQuery, entityClass);

                    // 构建数据查询
                    builder.withPage(request.getPage(), request.getSize());
                    Query dataQuery = builder.build();
                    Flux<T> dataFlux = template.find(dataQuery, entityClass);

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
                    MongoFilterBuilder builder = new MongoFilterBuilder(getMetadata())
                            .withFilters(filters);
                    Query query = builder.buildCountQuery();
                    return template.count(query, entityClass);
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
                    MongoFilterBuilder builder = new MongoFilterBuilder(getMetadata())
                            .withFilters(filters);

                    if (sorts != null && sorts.length > 0) {
                        builder.withSorts(List.of(sorts));
                    }

                    Query query = builder.build();
                    return template.find(query, entityClass);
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
                    MongoFilterBuilder builder = new MongoFilterBuilder(getMetadata())
                            .withFilters(filters);
                    Query query = builder.buildCountQuery();

                    // 构建 Update
                    Update update = buildUpdate(entity);

                    return template.updateMulti(query, update, entityClass)
                            .map(result -> result.getModifiedCount());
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
                    MongoFilterBuilder builder = new MongoFilterBuilder(getMetadata())
                            .withFilters(filters);
                    Query query = builder.buildCountQuery();

                    // 如果有软删除配置，执行更新而不是删除
                    if (getMetadata().getFilterable().softDelete()) {
                        String deleteField = getMetadata().getFilterable().softDeleteField();
                        Update update = Update.update(deleteField, true);
                        return template.updateMulti(query, update, entityClass)
                                .map(result -> result.getModifiedCount());
                    } else {
                        return template.remove(query, entityClass)
                                .map(result -> result.getDeletedCount());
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
        Update update = new Update();

        // 使用反射获取所有非空字段
        java.lang.reflect.Field[] fields = entityClass.getDeclaredFields();
        for (java.lang.reflect.Field field : fields) {
            field.setAccessible(true);
            try {
                Object value = field.get(entity);
                if (value != null) {
                    update.set(field.getName(), value);
                }
            } catch (IllegalAccessException e) {
                // 忽略无法访问的字段
            }
        }

        return update;
    }
}
