package com.jlhz.ug.dbcommon.core;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 排序项
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SortItem {

    /**
     * 排序字段
     */
    private String field;

    /**
     * 是否升序
     */
    private boolean asc;

    /**
     * 排序优先级（数字越小优先级越高）
     */
    private int priority;

    public static SortItem asc(String field) {
        return SortItem.builder()
                .field(field)
                .asc(true)
                .priority(0)
                .build();
    }

    public static SortItem desc(String field) {
        return SortItem.builder()
                .field(field)
                .asc(false)
                .priority(0)
                .build();
    }

    public static SortItem asc(String field, int priority) {
        return SortItem.builder()
                .field(field)
                .asc(true)
                .priority(priority)
                .build();
    }

    public static SortItem desc(String field, int priority) {
        return SortItem.builder()
                .field(field)
                .asc(false)
                .priority(priority)
                .build();
    }
}
