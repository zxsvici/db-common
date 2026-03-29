package com.jlhz.ug.dbcommon.metadata;

import com.jlhz.ug.dbcommon.annotation.FilterField;
import com.jlhz.ug.dbcommon.annotation.Filterable;
import lombok.Data;

import java.lang.reflect.Field;
import java.util.*;

/**
 * 实体元数据
 */
@Data
public class EntityMetadata {

    private final Class<?> entityClass;
    private final Filterable filterable;
    private final Map<String, FieldInfo> fieldMap;
    private final Set<String> allowFields;
    private final Set<String> denyFields;

    public EntityMetadata(Class<?> entityClass) {
        this.entityClass = entityClass;
        this.filterable = entityClass.getAnnotation(Filterable.class);
        this.fieldMap = new HashMap<>();
        this.allowFields = new HashSet<>();
        this.denyFields = new HashSet<>();

        parseMetadata();
    }

    private void parseMetadata() {
        // 解析 @Filterable 注解
        if (filterable != null) {
            allowFields.addAll(Arrays.asList(filterable.allowFields()));
            denyFields.addAll(Arrays.asList(filterable.denyFields()));
        }

        // 解析字段
        Class<?> currentClass = entityClass;
        while (currentClass != null && currentClass != Object.class) {
            for (Field field : currentClass.getDeclaredFields()) {
                String fieldName = field.getName();
                FilterField filterField = field.getAnnotation(FilterField.class);

                String columnName = filterField != null && !filterField.column().isEmpty()
                        ? filterField.column()
                        : camelToUnderscore(fieldName);

                fieldMap.put(fieldName, new FieldInfo(
                        fieldName,
                        columnName,
                        field.getType(),
                        filterField,
                        field
                ));
            }
            currentClass = currentClass.getSuperclass();
        }
    }

    public boolean hasField(String fieldName) {
        return fieldMap.containsKey(fieldName);
    }

    public Class<?> getFieldType(String fieldName) {
        FieldInfo info = fieldMap.get(fieldName);
        return info != null ? info.getType() : null;
    }

    public String getColumnName(String fieldName) {
        FieldInfo info = fieldMap.get(fieldName);
        return info != null ? info.getColumnName() : camelToUnderscore(fieldName);
    }

    public FilterField getFilterField(String fieldName) {
        FieldInfo info = fieldMap.get(fieldName);
        return info != null ? info.getFilterField() : null;
    }

    public Set<String> getAllFieldNames() {
        return new HashSet<>(fieldMap.keySet());
    }

    public Filterable getFilterable() {
        return filterable != null ? filterable
                : getDefaultFilterable();
    }

    private Filterable getDefaultFilterable() {
        // 返回默认的 Filterable 配置
        return new Filterable() {
            @Override
            public Class<? extends java.lang.annotation.Annotation> annotationType() {
                return Filterable.class;
            }
            @Override public String[] allowFields() { return new String[0]; }
            @Override public String[] denyFields() { return new String[0]; }
            @Override public String defaultSortField() { return ""; }
            @Override public boolean defaultSortDesc() { return true; }
            @Override public int maxPageSize() { return 1000; }
            @Override public int defaultPageSize() { return 20; }
            @Override public boolean softDelete() { return true; }
            @Override public String softDeleteField() { return "deleted"; }
        };
    }

    private String camelToUnderscore(String camel) {
        StringBuilder sb = new StringBuilder();
        for (char c : camel.toCharArray()) {
            if (Character.isUpperCase(c)) {
                sb.append('_').append(Character.toLowerCase(c));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    @Data
    public static class FieldInfo {
        private final String fieldName;
        private final String columnName;
        private final Class<?> type;
        private final FilterField filterField;
        private final Field field;
    }
}
