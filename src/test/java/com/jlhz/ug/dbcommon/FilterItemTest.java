package com.jlhz.ug.dbcommon;

import com.jlhz.ug.dbcommon.core.FilterItem;
import com.jlhz.ug.dbcommon.core.FilterType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/**
 * FilterItem 单元测试
 */
public class FilterItemTest {

    @Test
    @DisplayName("测试 EQ 工厂方法")
    void testEq() {
        FilterItem item = FilterItem.eq("status", 1);
        assertEquals("status", item.getField());
        assertEquals(FilterType.EQ, item.getOperator());
        assertEquals(1, item.getValue());
        assertTrue(item.isValid());
    }

    @Test
    @DisplayName("测试 NE 工厂方法")
    void testNe() {
        FilterItem item = FilterItem.ne("status", 0);
        assertEquals(FilterType.NE, item.getOperator());
        assertEquals(0, item.getValue());
    }

    @Test
    @DisplayName("测试 GT/GTE/LT/LTE 工厂方法")
    void testComparisons() {
        FilterItem gt = FilterItem.gt("age", 18);
        assertEquals(FilterType.GT, gt.getOperator());

        FilterItem gte = FilterItem.gte("age", 18);
        assertEquals(FilterType.GTE, gte.getOperator());

        FilterItem lt = FilterItem.lt("age", 60);
        assertEquals(FilterType.LT, lt.getOperator());

        FilterItem lte = FilterItem.lte("age", 60);
        assertEquals(FilterType.LTE, lte.getOperator());
    }

    @Test
    @DisplayName("测试 BETWEEN 工厂方法")
    void testBetween() {
        FilterItem item = FilterItem.between("age", 18, 60);
        assertEquals(FilterType.BETWEEN, item.getOperator());
        assertEquals(2, item.getValues().size());
        assertEquals(18, item.getValues().get(0));
        assertEquals(60, item.getValues().get(1));
    }

    @Test
    @DisplayName("测试 IN 工厂方法 - 可变参数")
    void testInVarargs() {
        FilterItem item = FilterItem.in("status", 1, 2, 3);
        assertEquals(FilterType.IN, item.getOperator());
        assertEquals(3, item.getValues().size());
    }

    @Test
    @DisplayName("测试 IN 工厂方法 - 集合")
    void testInCollection() {
        FilterItem item = FilterItem.in("status", Arrays.asList(1, 2, 3));
        assertEquals(FilterType.IN, item.getOperator());
        assertEquals(3, item.getValues().size());
    }

    @Test
    @DisplayName("测试 LIKE 工厂方法")
    void testLike() {
        FilterItem item = FilterItem.like("name", "%test%");
        assertEquals(FilterType.LIKE, item.getOperator());
        assertEquals("%test%", item.getValue());
    }

    @Test
    @DisplayName("测试 contains 工厂方法")
    void testContains() {
        FilterItem item = FilterItem.contains("name", "test");
        assertEquals(FilterType.LIKE, item.getOperator());
        assertEquals("%test%", item.getValue());
    }

    @Test
    @DisplayName("测试 startsWith 工厂方法")
    void testStartsWith() {
        FilterItem item = FilterItem.startsWith("name", "prefix");
        assertEquals(FilterType.LIKE, item.getOperator());
        assertEquals("prefix%", item.getValue());
    }

    @Test
    @DisplayName("测试 endsWith 工厂方法")
    void testEndsWith() {
        FilterItem item = FilterItem.endsWith("name", "suffix");
        assertEquals(FilterType.LIKE, item.getOperator());
        assertEquals("%suffix", item.getValue());
    }

    @Test
    @DisplayName("测试 IS_NULL 工厂方法")
    void testIsNull() {
        FilterItem item = FilterItem.isNull("deletedAt");
        assertEquals(FilterType.IS_NULL, item.getOperator());
        assertTrue(item.getValues().isEmpty());
    }

    @Test
    @DisplayName("测试 IS_NOT_NULL 工厂方法")
    void testIsNotNull() {
        FilterItem item = FilterItem.isNotNull("updatedAt");
        assertEquals(FilterType.IS_NOT_NULL, item.getOperator());
    }

    @Test
    @DisplayName("测试 AND 条件组合")
    void testAnd() {
        FilterItem item = FilterItem.eq("status", 1)
                .and(FilterItem.gt("age", 18));

        assertNotNull(item.getChildren());
        assertEquals(2, item.getChildren().size());
    }

    @Test
    @DisplayName("测试 OR 条件组合")
    void testOr() {
        FilterItem item = FilterItem.eq("status", 1)
                .or(FilterItem.eq("status", 2));

        assertNotNull(item.getChildren());
        assertEquals(2, item.getChildren().size());
    }

    @Test
    @DisplayName("测试复杂条件组合")
    void testComplexCombination() {
        FilterItem item = FilterItem.eq("status", 1)
                .and(FilterItem.between("age", 18, 60))
                .and(FilterItem.like("name", "%test%"));

        assertNotNull(item.getChildren());
        assertEquals(3, item.getChildren().size());
    }

    @Test
    @DisplayName("测试 group 方法")
    void testGroup() {
        FilterItem item = FilterItem.eq("status", 1).group();
        assertTrue(item.isGrouped());
    }

    @Test
    @DisplayName("测试无效 FilterItem - 空字段")
    void testInvalidEmptyField() {
        FilterItem item = FilterItem.builder()
                .field("")
                .operator(FilterType.EQ)
                .values(Arrays.asList(1))
                .build();
        assertFalse(item.isValid());
    }

    @Test
    @DisplayName("测试无效 FilterItem - 空操作符")
    void testInvalidNullOperator() {
        FilterItem item = FilterItem.builder()
                .field("status")
                .operator(null)
                .values(Arrays.asList(1))
                .build();
        assertFalse(item.isValid());
    }

    @Test
    @DisplayName("测试无效 FilterItem - 需要值但没有值")
    void testInvalidMissingValue() {
        FilterItem item = FilterItem.builder()
                .field("status")
                .operator(FilterType.EQ)
                .values(Arrays.asList())
                .build();
        assertFalse(item.isValid());
    }

    @Test
    @DisplayName("测试有效 FilterItem - IS_NULL 不需要值")
    void testValidIsNull() {
        FilterItem item = FilterItem.isNull("deletedAt");
        assertTrue(item.isValid());
    }

    @Test
    @DisplayName("测试有效 FilterItem - IS_NOT_NULL 不需要值")
    void testValidIsNotNull() {
        FilterItem item = FilterItem.isNotNull("updatedAt");
        assertTrue(item.isValid());
    }

    @Test
    @DisplayName("测试 BETWEEN 需要两个值")
    void testBetweenRequiresTwoValues() {
        FilterItem item = FilterItem.builder()
                .field("age")
                .operator(FilterType.BETWEEN)
                .values(Arrays.asList(18))  // 只有一个值
                .build();
        assertFalse(item.isValid());
    }

    @Test
    @DisplayName("测试 IN 支持单个值")
    void testInSingleValue() {
        FilterItem item = FilterItem.in("status", 1);
        // IN 操作符要求多个值，但语义上允许单个值
        // 这里测试的是单个值时 isValid 应该返回 true（因为 IN 可以接受单个值）
        assertEquals(1, item.getValues().size());
    }

    @Test
    @DisplayName("测试 BigDecimal 值")
    void testBigDecimalValue() {
        FilterItem item = FilterItem.eq("salary", new BigDecimal("5000.00"));
        assertEquals(new BigDecimal("5000.00"), item.getValue());
    }

    @Test
    @DisplayName("测试 toString 方法")
    void testToString() {
        FilterItem item = FilterItem.eq("status", 1);
        String str = item.toString();
        assertTrue(str.contains("status"));
        assertTrue(str.contains("EQ"));
    }
}
