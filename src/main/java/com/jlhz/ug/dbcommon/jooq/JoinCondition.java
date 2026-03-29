package com.jlhz.ug.dbcommon.jooq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * 表关联条件定义
 *
 * <p>使用示例：</p>
 * <pre>
 * // 简单关联
 * JoinCondition.leftJoin("department", "dept_id", "id")
 *
 * // 多字段关联
 * JoinCondition.leftJoin("orders", "user_id", "id")
 *     .and("tenant_id", "tenant_id")
 *
 * // 选择关联表字段
 * JoinCondition.leftJoin("department", "dept_id", "id")
 *     .select("name", "code")
 * </pre>
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JoinCondition {

    /**
     * 关联类型
     */
    public enum Type {
        LEFT, RIGHT, INNER, FULL
    }

    /**
     * 关联类型
     */
    private Type type;

    /**
     * 关联表名
     */
    private String tableName;

    /**
     * 关联表别名（可选）
     */
    private String alias;

    /**
     * 主表关联字段
     */
    private String mainField;

    /**
     * 关联表关联字段
     */
    private String joinField;

    /**
     * 额外关联条件（多字段关联）
     */
    @Builder.Default
    private List<OnCondition> extraConditions = new ArrayList<>();

    /**
     * 要查询的关联表字段
     */
    @Builder.Default
    private List<String> selectFields = new ArrayList<>();

    /**
     * 关联条件
     */
    @Data
    @AllArgsConstructor
    public static class OnCondition {
        private String mainField;
        private String joinField;
    }

    // ==================== 静态工厂方法 ====================

    public static JoinCondition leftJoin(String tableName, String mainField, String joinField) {
        return JoinCondition.builder()
                .type(Type.LEFT)
                .tableName(tableName)
                .mainField(mainField)
                .joinField(joinField)
                .build();
    }

    public static JoinCondition rightJoin(String tableName, String mainField, String joinField) {
        return JoinCondition.builder()
                .type(Type.RIGHT)
                .tableName(tableName)
                .mainField(mainField)
                .joinField(joinField)
                .build();
    }

    public static JoinCondition innerJoin(String tableName, String mainField, String joinField) {
        return JoinCondition.builder()
                .type(Type.INNER)
                .tableName(tableName)
                .mainField(mainField)
                .joinField(joinField)
                .build();
    }

    public static JoinCondition fullJoin(String tableName, String mainField, String joinField) {
        return JoinCondition.builder()
                .type(Type.FULL)
                .tableName(tableName)
                .mainField(mainField)
                .joinField(joinField)
                .build();
    }

    // ==================== 链式方法 ====================

    public JoinCondition as(String alias) {
        this.alias = alias;
        return this;
    }

    public JoinCondition and(String mainField, String joinField) {
        if (this.extraConditions == null) {
            this.extraConditions = new ArrayList<>();
        }
        this.extraConditions.add(new OnCondition(mainField, joinField));
        return this;
    }

    public JoinCondition select(String... fields) {
        if (this.selectFields == null) {
            this.selectFields = new ArrayList<>();
        }
        for (String field : fields) {
            this.selectFields.add(field);
        }
        return this;
    }

    public JoinCondition select(List<String> fields) {
        if (this.selectFields == null) {
            this.selectFields = new ArrayList<>();
        }
        this.selectFields.addAll(fields);
        return this;
    }
}
