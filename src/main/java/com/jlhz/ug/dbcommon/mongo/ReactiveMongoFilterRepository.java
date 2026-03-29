package com.jlhz.ug.dbcommon.mongo;

import com.jlhz.ug.dbcommon.core.FilterItem;
import com.jlhz.ug.dbcommon.core.PageRequest;
import com.jlhz.ug.dbcommon.core.PageResult;
import com.jlhz.ug.dbcommon.core.SortItem;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * MongoDB 响应式过滤器查询仓库接口
 *
 * @param <T> 实体类型
 * @param <ID> 主键类型
 */
public interface ReactiveMongoFilterRepository<T, ID> {

    /**
     * 根据过滤器查询列表
     */
    Flux<T> findByFilters(FilterItem... filters);

    /**
     * 根据过滤器查询列表
     */
    Flux<T> findByFilters(List<FilterItem> filters);

    /**
     * 根据过滤器查询单个实体
     */
    Mono<T> findOneByFilters(FilterItem... filters);

    /**
     * 根据过滤器查询单个实体
     */
    Mono<T> findOneByFilters(List<FilterItem> filters);

    /**
     * 分页查询
     */
    Mono<PageResult<T>> findPage(PageRequest pageRequest);

    /**
     * 分页查询（简化版）
     */
    Mono<PageResult<T>> findPage(int page, int size, FilterItem... filters);

    /**
     * 查询总数
     */
    Mono<Long> countByFilters(FilterItem... filters);

    /**
     * 查询总数
     */
    Mono<Long> countByFilters(List<FilterItem> filters);

    /**
     * 根据过滤器删除
     */
    Mono<Long> deleteByFilters(FilterItem... filters);

    /**
     * 根据过滤器删除
     */
    Mono<Long> deleteByFilters(List<FilterItem> filters);

    /**
     * 根据过滤器更新
     */
    Mono<Long> updateByFilters(T entity, FilterItem... filters);

    /**
     * 根据过滤器更新
     */
    Mono<Long> updateByFilters(T entity, List<FilterItem> filters);

    /**
     * 检查是否存在
     */
    Mono<Boolean> existsByFilters(FilterItem... filters);

    /**
     * 检查是否存在
     */
    Mono<Boolean> existsByFilters(List<FilterItem> filters);

    /**
     * 流式查询（大数据量）
     */
    Flux<T> streamByFilters(List<FilterItem> filters, SortItem... sorts);

    /**
     * 获取 ReactiveMongoTemplate
     */
    ReactiveMongoTemplate getTemplate();

    /**
     * 获取实体类
     */
    Class<T> getEntityClass();
}
