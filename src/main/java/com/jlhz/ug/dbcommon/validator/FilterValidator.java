package com.jlhz.ug.dbcommon.validator;

import com.jlhz.ug.dbcommon.core.FilterItem;
import com.jlhz.ug.dbcommon.core.PageRequest;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 过滤器验证器接口
 */
public interface FilterValidator {

    /**
     * 验证单个 FilterItem
     */
    Mono<Void> validate(FilterItem filterItem, Class<?> entityClass);

    /**
     * 验证 FilterItem 列表
     */
    Mono<Void> validate(List<FilterItem> filterItems, Class<?> entityClass);

    /**
     * 验证完整分页请求
     */
    Mono<Void> validate(PageRequest pageRequest, Class<?> entityClass);

    /**
     * 验证字段是否存在且可访问
     */
    Mono<Void> validateField(String field, Class<?> entityClass);

    /**
     * 验证操作符是否支持
     */
    Mono<Void> validateOperator(String field, String operator, Class<?> entityClass);

    /**
     * 验证值类型是否匹配
     */
    Mono<Void> validateValue(String field, Object value, Class<?> entityClass);
}
