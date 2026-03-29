package com.jlhz.ug.dbcommon;

import com.jlhz.ug.dbcommon.core.FilterItem;
import com.jlhz.ug.dbcommon.core.FilterType;
import com.jlhz.ug.dbcommon.core.LambdaFilter;
import com.jlhz.ug.dbcommon.core.LambdaSort;
import com.jlhz.ug.dbcommon.core.SortItem;
import com.jlhz.ug.dbcommon.entity.TestUser;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Lambda 过滤器测试
 */
class LambdaFilterTest {

    @Test
    void testEq() {
        FilterItem item = LambdaFilter.eq(TestUser::getUsername, "zhangsan");
        assertEquals("username", item.getField());
        assertEquals(FilterType.EQ, item.getOperator());
        assertEquals("zhangsan", item.getValue());
    }

    @Test
    void testNe() {
        FilterItem item = LambdaFilter.ne(TestUser::getStatus, 0);
        assertEquals("status", item.getField());
        assertEquals(FilterType.NE, item.getOperator());
        assertEquals(0, item.getValue());
    }

    @Test
    void testGt() {
        FilterItem item = LambdaFilter.gt(TestUser::getAge, 18);
        assertEquals("age", item.getField());
        assertEquals(FilterType.GT, item.getOperator());
        assertEquals(18, item.getValue());
    }

    @Test
    void testGte() {
        FilterItem item = LambdaFilter.gte(TestUser::getSalary, new BigDecimal("5000.0"));
        assertEquals("salary", item.getField());
        assertEquals(FilterType.GTE, item.getOperator());
        assertEquals(new BigDecimal("5000.0"), item.getValue());
    }

    @Test
    void testLt() {
        FilterItem item = LambdaFilter.lt(TestUser::getAge, 60);
        assertEquals("age", item.getField());
        assertEquals(FilterType.LT, item.getOperator());
    }

    @Test
    void testLte() {
        FilterItem item = LambdaFilter.lte(TestUser::getSalary, new BigDecimal("10000.0"));
        assertEquals("salary", item.getField());
        assertEquals(FilterType.LTE, item.getOperator());
    }

    @Test
    void testBetween() {
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2024, 12, 31, 23, 59);
        FilterItem item = LambdaFilter.between(TestUser::getCreateTime, start, end);
        assertEquals("createTime", item.getField());
        assertEquals(FilterType.BETWEEN, item.getOperator());
        assertEquals(2, item.getValues().size());
    }

    @Test
    void testIn() {
        FilterItem item = LambdaFilter.in(TestUser::getStatus, 1, 2, 3);
        assertEquals("status", item.getField());
        assertEquals(FilterType.IN, item.getOperator());
        assertEquals(3, item.getValues().size());
    }

    @Test
    void testInCollection() {
        List<Integer> statuses = Arrays.asList(1, 2, 3);
        FilterItem item = LambdaFilter.in(TestUser::getStatus, statuses);
        assertEquals("status", item.getField());
        assertEquals(3, item.getValues().size());
    }

    @Test
    void testNin() {
        FilterItem item = LambdaFilter.nin(TestUser::getStatus, 0, -1);
        assertEquals("status", item.getField());
        assertEquals(FilterType.NIN, item.getOperator());
    }

    @Test
    void testLike() {
        FilterItem item = LambdaFilter.like(TestUser::getUsername, "%zhang%");
        assertEquals("username", item.getField());
        assertEquals(FilterType.LIKE, item.getOperator());
        assertEquals("%zhang%", item.getValue());
    }

    @Test
    void testContains() {
        FilterItem item = LambdaFilter.contains(TestUser::getEmail, "@example.com");
        assertEquals("email", item.getField());
        assertEquals(FilterType.LIKE, item.getOperator());
        assertEquals("%@example.com%", item.getValue());
    }

    @Test
    void testStartsWith() {
        FilterItem item = LambdaFilter.startsWith(TestUser::getUsername, "zhang");
        assertEquals("username", item.getField());
        assertEquals("zhang%", item.getValue());
    }

    @Test
    void testEndsWith() {
        FilterItem item = LambdaFilter.endsWith(TestUser::getUsername, "san");
        assertEquals("username", item.getField());
        assertEquals("%san", item.getValue());
    }

    @Test
    void testIsNull() {
        FilterItem item = LambdaFilter.isNull(TestUser::getEmail);
        assertEquals("email", item.getField());
        assertEquals(FilterType.IS_NULL, item.getOperator());
    }

    @Test
    void testIsNotNull() {
        FilterItem item = LambdaFilter.isNotNull(TestUser::getEmail);
        assertEquals("email", item.getField());
        assertEquals(FilterType.IS_NOT_NULL, item.getOperator());
    }

    // ==================== 排序测试 ====================

    @Test
    void testSortAsc() {
        SortItem item = LambdaSort.asc(TestUser::getCreateTime);
        assertEquals("createTime", item.getField());
        assertTrue(item.isAsc());
    }

    @Test
    void testSortDesc() {
        SortItem item = LambdaSort.desc(TestUser::getAge);
        assertEquals("age", item.getField());
        assertFalse(item.isAsc());
    }

    @Test
    void testSortWithPriority() {
        SortItem item = LambdaSort.asc(TestUser::getStatus, 1);
        assertEquals("status", item.getField());
        assertTrue(item.isAsc());
        assertEquals(1, item.getPriority());
    }
}
