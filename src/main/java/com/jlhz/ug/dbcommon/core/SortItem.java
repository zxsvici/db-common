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

    // 显式 getter 方法
    public String getField() {
        return field;
    }

    public boolean isAsc() {
        return asc;
    }

    public int getPriority() {
        return priority;
    }

    // Builder 方法
    public static SortItemBuilder builder() {
        return new SortItemBuilder();
    }

    public static class SortItemBuilder {
        private String field;
        private boolean asc;
        private int priority;

        public SortItemBuilder field(String field) {
            this.field = field;
            return this;
        }

        public SortItemBuilder asc(boolean asc) {
            this.asc = asc;
            return this;
        }

        public SortItemBuilder priority(int priority) {
            this.priority = priority;
            return this;
        }

        public SortItem build() {
            SortItem item = new SortItem();
            item.field = this.field;
            item.asc = this.asc;
            item.priority = this.priority;
            return item;
        }
    }
}
