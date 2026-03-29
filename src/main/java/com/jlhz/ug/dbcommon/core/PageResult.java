package com.jlhz.ug.dbcommon.core;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 分页结果
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PageResult<T> {

    /**
     * 当前页码
     */
    private int page;

    /**
     * 每页大小
     */
    private int size;

    /**
     * 总记录数
     */
    private long total;

    /**
     * 总页数
     */
    private int totalPages;

    /**
     * 数据列表
     */
    private List<T> content;

    /**
     * 是否有下一页
     */
    private boolean hasNext;

    /**
     * 是否有上一页
     */
    private boolean hasPrevious;

    /**
     * 是否为空
     */
    private boolean empty;

    public static <T> PageResult<T> empty(PageRequest request) {
        return PageResult.<T>builder()
                .page(request.getPage())
                .size(request.getSize())
                .total(0)
                .totalPages(0)
                .content(Collections.emptyList())
                .hasNext(false)
                .hasPrevious(false)
                .empty(true)
                .build();
    }

    public static <T> PageResult<T> of(int page, int size, long total, List<T> content) {
        int totalPages = size > 0 ? (int) Math.ceil((double) total / size) : 0;
        return PageResult.<T>builder()
                .page(page)
                .size(size)
                .total(total)
                .totalPages(totalPages)
                .content(content != null ? content : Collections.emptyList())
                .hasNext(page < totalPages)
                .hasPrevious(page > 1)
                .empty(content == null || content.isEmpty())
                .build();
    }

    public <R> PageResult<R> map(Function<T, R> mapper) {
        return PageResult.<R>builder()
                .page(this.page)
                .size(this.size)
                .total(this.total)
                .totalPages(this.totalPages)
                .content(this.content.stream().map(mapper).collect(Collectors.toList()))
                .hasNext(this.hasNext)
                .hasPrevious(this.hasPrevious)
                .empty(this.empty)
                .build();
    }

    public long getTotalElements() {
        return total;
    }

    public int getNumber() {
        return page;
    }

    public int getSize() {
        return size;
    }

    public List<T> getContent() {
        return content;
    }
}
