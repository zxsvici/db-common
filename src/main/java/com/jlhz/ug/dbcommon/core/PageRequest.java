package com.jlhz.ug.dbcommon.core;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * 分页请求
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PageRequest {

    /**
     * 页码（从1开始）
     */
    private int page;

    /**
     * 每页大小
     */
    private int size;

    /**
     * 过滤条件
     */
    private List<FilterItem> filters;

    /**
     * 排序条件
     */
    private List<SortItem> sorts;

    public static PageRequest of(int page, int size) {
        return PageRequest.builder()
                .page(page)
                .size(size)
                .filters(new ArrayList<>())
                .sorts(new ArrayList<>())
                .build();
    }

    public static PageRequest of(int page, int size, List<FilterItem> filters) {
        return PageRequest.builder()
                .page(page)
                .size(size)
                .filters(filters != null ? filters : new ArrayList<>())
                .sorts(new ArrayList<>())
                .build();
    }

    public static PageRequest of(int page, int size, FilterItem... filters) {
        List<FilterItem> filterList = new ArrayList<>();
        if (filters != null) {
            filterList.addAll(List.of(filters));
        }
        return PageRequest.builder()
                .page(page)
                .size(size)
                .filters(filterList)
                .sorts(new ArrayList<>())
                .build();
    }

    public PageRequest filter(FilterItem filter) {
        if (this.filters == null) {
            this.filters = new ArrayList<>();
        }
        this.filters.add(filter);
        return this;
    }

    public PageRequest sort(SortItem sort) {
        if (this.sorts == null) {
            this.sorts = new ArrayList<>();
        }
        this.sorts.add(sort);
        return this;
    }

    public PageRequest sort(String field, boolean asc) {
        return sort(asc ? SortItem.asc(field) : SortItem.desc(field));
    }

    public int getOffset() {
        return (page - 1) * size;
    }

    public int getLimit() {
        return size;
    }

    public boolean hasFilters() {
        return filters != null && !filters.isEmpty();
    }

    public boolean hasSorts() {
        return sorts != null && !sorts.isEmpty();
    }

    // 显式 getter 方法（兼容 Lombok 可能未生成的情况）
    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }

    public List<FilterItem> getFilters() {
        return filters;
    }

    public List<SortItem> getSorts() {
        return sorts;
    }
}
