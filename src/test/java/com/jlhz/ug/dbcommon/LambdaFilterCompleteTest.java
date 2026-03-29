package com.jlhz.ug.dbcommon;

import com.jlhz.ug.dbcommon.core.FilterItem;
import com.jlhz.ug.dbcommon.core.FilterType;
import com.jlhz.ug.dbcommon.core.LambdaFilter;
import com.jlhz.ug.dbcommon.core.LambdaSort;
import com.jlhz.ug.dbcommon.core.LogicType;
import com.jlhz.ug.dbcommon.core.SortItem;
import com.jlhz.ug.dbcommon.entity.TestUser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * LambdaFilter 和 LambdaSort 完整单元测试
 * 类似于 FilterItemTest 的测试覆盖
 */
public class LambdaFilterCompleteTest {

    // ==================== 基础比较操作测试 ====================

    @Test
    @DisplayName("测试 Lambda EQ 工厂方法")
    void testLambdaEq() {
        FilterItem item = LambdaFilter.eq(TestUser::getStatus, 1);
        assertEquals("status", item.getField());
        assertEquals(FilterType.EQ, item.getOperator());
        assertEquals(1, item.getValue());
        assertTrue(item.isValid());
    }

    @Test
    @DisplayName("测试 Lambda NE 工厂方法")
    void testLambdaNe() {
        FilterItem item = LambdaFilter.ne(TestUser::getStatus, 0);
        assertEquals("status", item.getField());
        assertEquals(FilterType.NE, item.getOperator());
        assertEquals(0, item.getValue());
        assertTrue(item.isValid());
    }

    @Test
    @DisplayName("测试 Lambda GT/GTE/LT/LTE 工厂方法")
    void testLambdaComparisons() {
        FilterItem gt = LambdaFilter.gt(TestUser::getAge, 18);
        assertEquals("age", gt.getField());
        assertEquals(FilterType.GT, gt.getOperator());
        assertEquals(18, gt.getValue());

        FilterItem gte = LambdaFilter.gte(TestUser::getAge, 18);
        assertEquals(FilterType.GTE, gte.getOperator());
        assertEquals("age", gte.getField());

        FilterItem lt = LambdaFilter.lt(TestUser::getAge, 60);
        assertEquals(FilterType.LT, lt.getOperator());
        assertEquals(60, lt.getValue());

        FilterItem lte = LambdaFilter.lte(TestUser::getAge, 60);
        assertEquals(FilterType.LTE, lte.getOperator());
        assertEquals(60, lte.getValue());
    }

    @Test
    @DisplayName("测试 Lambda BETWEEN 工厂方法")
    void testLambdaBetween() {
        FilterItem item = LambdaFilter.between(TestUser::getAge, 18, 60);
        assertEquals("age", item.getField());
        assertEquals(FilterType.BETWEEN, item.getOperator());
        assertEquals(2, item.getValues().size());
        assertEquals(18, item.getValues().get(0));
        assertEquals(60, item.getValues().get(1));
        assertTrue(item.isValid());
    }

    @Test
    @DisplayName("测试 Lambda BETWEEN 带时间类型")
    void testLambdaBetweenWithDateTime() {
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2024, 12, 31, 23, 59);
        FilterItem item = LambdaFilter.between(TestUser::getCreateTime, start, end);
        assertEquals("createTime", item.getField());
        assertEquals(FilterType.BETWEEN, item.getOperator());
        assertEquals(2, item.getValues().size());
        assertEquals(start, item.getValues().get(0));
        assertEquals(end, item.getValues().get(1));
    }

    // ==================== IN/NIN 测试 ====================

    @Test
    @DisplayName("测试 Lambda IN 工厂方法 - 可变参数")
    void testLambdaInVarargs() {
        FilterItem item = LambdaFilter.in(TestUser::getStatus, 1, 2, 3);
        assertEquals("status", item.getField());
        assertEquals(FilterType.IN, item.getOperator());
        assertEquals(3, item.getValues().size());
        assertTrue(item.isValid());
    }

    @Test
    @DisplayName("测试 Lambda IN 工厂方法 - 集合")
    void testLambdaInCollection() {
        List<Integer> statuses = Arrays.asList(1, 2, 3);
        FilterItem item = LambdaFilter.in(TestUser::getStatus, statuses);
        assertEquals("status", item.getField());
        assertEquals(FilterType.IN, item.getOperator());
        assertEquals(3, item.getValues().size());
        assertTrue(item.isValid());
    }

    @Test
    @DisplayName("测试 Lambda NIN 工厂方法 - 可变参数")
    void testLambdaNinVarargs() {
        FilterItem item = LambdaFilter.nin(TestUser::getStatus, 0, -1);
        assertEquals("status", item.getField());
        assertEquals(FilterType.NIN, item.getOperator());
        assertEquals(2, item.getValues().size());
        assertTrue(item.isValid());
    }

    @Test
    @DisplayName("测试 Lambda IN 支持单个值")
    void testLambdaInSingleValue() {
        FilterItem item = LambdaFilter.in(TestUser::getStatus, 1);
        assertEquals("status", item.getField());
        assertEquals(1, item.getValues().size());
        assertEquals(1, item.getValues().get(0));
    }

    // ==================== LIKE 测试 ====================

    @Test
    @DisplayName("测试 Lambda LIKE 工厂方法")
    void testLambdaLike() {
        FilterItem item = LambdaFilter.like(TestUser::getUsername, "%test%");
        assertEquals("username", item.getField());
        assertEquals(FilterType.LIKE, item.getOperator());
        assertEquals("%test%", item.getValue());
        assertTrue(item.isValid());
    }

    @Test
    @DisplayName("测试 Lambda contains 工厂方法")
    void testLambdaContains() {
        FilterItem item = LambdaFilter.contains(TestUser::getUsername, "test");
        assertEquals("username", item.getField());
        assertEquals(FilterType.LIKE, item.getOperator());
        assertEquals("%test%", item.getValue());
    }

    @Test
    @DisplayName("测试 Lambda startsWith 工厂方法")
    void testLambdaStartsWith() {
        FilterItem item = LambdaFilter.startsWith(TestUser::getUsername, "prefix");
        assertEquals("username", item.getField());
        assertEquals(FilterType.LIKE, item.getOperator());
        assertEquals("prefix%", item.getValue());
    }

    @Test
    @DisplayName("测试 Lambda endsWith 工厂方法")
    void testLambdaEndsWith() {
        FilterItem item = LambdaFilter.endsWith(TestUser::getUsername, "suffix");
        assertEquals("username", item.getField());
        assertEquals(FilterType.LIKE, item.getOperator());
        assertEquals("%suffix", item.getValue());
    }

    // ==================== NULL 测试 ====================

    @Test
    @DisplayName("测试 Lambda IS_NULL 工厂方法")
    void testLambdaIsNull() {
        FilterItem item = LambdaFilter.isNull(TestUser::getEmail);
        assertEquals("email", item.getField());
        assertEquals(FilterType.IS_NULL, item.getOperator());
        assertTrue(item.getValues().isEmpty());
        assertTrue(item.isValid());
    }

    @Test
    @DisplayName("测试 Lambda IS_NOT_NULL 工厂方法")
    void testLambdaIsNotNull() {
        FilterItem item = LambdaFilter.isNotNull(TestUser::getEmail);
        assertEquals("email", item.getField());
        assertEquals(FilterType.IS_NOT_NULL, item.getOperator());
        assertTrue(item.isValid());
    }

    // ==================== 复杂类型测试 ====================

    @Test
    @DisplayName("测试 Lambda 带 BigDecimal 值")
    void testLambdaBigDecimalValue() {
        BigDecimal salary = new BigDecimal("5000.00");
        FilterItem item = LambdaFilter.eq(TestUser::getSalary, salary);
        assertEquals("salary", item.getField());
        assertEquals(salary, item.getValue());
        assertTrue(item.isValid());
    }

    @Test
    @DisplayName("测试 Lambda 带 String 值")
    void testLambdaStringValue() {
        FilterItem item = LambdaFilter.eq(TestUser::getUsername, "zhangsan");
        assertEquals("username", item.getField());
        assertEquals("zhangsan", item.getValue());
    }

    @Test
    @DisplayName("测试 Lambda 带 Long 值")
    void testLambdaLongValue() {
        FilterItem item = LambdaFilter.eq(TestUser::getDepartmentId, 100L);
        assertEquals("departmentId", item.getField());
        assertEquals(100L, item.getValue());
    }

    @Test
    @DisplayName("测试 Lambda 带 Boolean 值")
    void testLambdaBooleanValue() {
        FilterItem item = LambdaFilter.eq(TestUser::getDeleted, true);
        assertEquals("deleted", item.getField());
        assertEquals(true, item.getValue());
    }

    // ==================== 排序测试 ====================

    @Test
    @DisplayName("测试 LambdaSort asc 工厂方法")
    void testLambdaSortAsc() {
        SortItem item = LambdaSort.asc(TestUser::getCreateTime);
        assertEquals("createTime", item.getField());
        assertTrue(item.isAsc());
        assertEquals(0, item.getPriority());
    }

    @Test
    @DisplayName("测试 LambdaSort desc 工厂方法")
    void testLambdaSortDesc() {
        SortItem item = LambdaSort.desc(TestUser::getAge);
        assertEquals("age", item.getField());
        assertFalse(item.isAsc());
        assertEquals(0, item.getPriority());
    }

    @Test
    @DisplayName("测试 LambdaSort asc 带优先级")
    void testLambdaSortAscWithPriority() {
        SortItem item = LambdaSort.asc(TestUser::getStatus, 1);
        assertEquals("status", item.getField());
        assertTrue(item.isAsc());
        assertEquals(1, item.getPriority());
    }

    @Test
    @DisplayName("测试 LambdaSort desc 带优先级")
    void testLambdaSortDescWithPriority() {
        SortItem item = LambdaSort.desc(TestUser::getId, 2);
        assertEquals("id", item.getField());
        assertFalse(item.isAsc());
        assertEquals(2, item.getPriority());
    }

    @Test
    @DisplayName("测试 LambdaSort 多种字段类型")
    void testLambdaSortVariousFields() {
        SortItem sortById = LambdaSort.asc(TestUser::getId);
        assertEquals("id", sortById.getField());

        SortItem sortByName = LambdaSort.desc(TestUser::getUsername);
        assertEquals("username", sortByName.getField());

        SortItem sortBySalary = LambdaSort.asc(TestUser::getSalary);
        assertEquals("salary", sortBySalary.getField());
    }

    // ==================== 组合条件测试 ====================

    @Test
    @DisplayName("测试 LambdaFilter 构建复杂查询条件")
    void testLambdaComplexQuery() {
        // 模拟: status = 1 AND age >= 18 AND age <= 60 AND username LIKE '%test%'
        FilterItem statusFilter = LambdaFilter.eq(TestUser::getStatus, 1);
        FilterItem ageFilter = LambdaFilter.between(TestUser::getAge, 18, 60);
        FilterItem nameFilter = LambdaFilter.contains(TestUser::getUsername, "test");

        assertNotNull(statusFilter);
        assertNotNull(ageFilter);
        assertNotNull(nameFilter);

        // 验证每个条件独立正确
        assertEquals("status", statusFilter.getField());
        assertEquals("age", ageFilter.getField());
        assertEquals("username", nameFilter.getField());
    }

    @Test
    @DisplayName("测试 LambdaFilter 与 PageRequest 结合")
    void testLambdaWithPageRequest() {
        List<FilterItem> filters = Arrays.asList(
                LambdaFilter.eq(TestUser::getStatus, 1),
                LambdaFilter.gt(TestUser::getAge, 18)
        );

        assertEquals(2, filters.size());
        assertEquals("status", filters.get(0).getField());
        assertEquals("age", filters.get(1).getField());
    }

    @Test
    @DisplayName("测试 LambdaSort 多字段排序")
    void testLambdaMultiSort() {
        List<SortItem> sorts = Arrays.asList(
                LambdaSort.desc(TestUser::getCreateTime, 0),
                LambdaSort.asc(TestUser::getUsername, 1)
        );

        assertEquals(2, sorts.size());
        assertEquals("createTime", sorts.get(0).getField());
        assertFalse(sorts.get(0).isAsc());
        assertEquals("username", sorts.get(1).getField());
        assertTrue(sorts.get(1).isAsc());
    }

    // ==================== 边界条件测试 ====================

    @Test
    @DisplayName("测试 LambdaFilter 空字符串值")
    void testLambdaEmptyStringValue() {
        FilterItem item = LambdaFilter.eq(TestUser::getUsername, "");
        assertEquals("username", item.getField());
        assertEquals("", item.getValue());
    }

    @Test
    @DisplayName("测试 LambdaFilter 零值")
    void testLambdaZeroValue() {
        FilterItem item = LambdaFilter.eq(TestUser::getAge, 0);
        assertEquals("age", item.getField());
        assertEquals(0, item.getValue());
    }

    @Test
    @DisplayName("测试 LambdaFilter 负数")
    void testLambdaNegativeValue() {
        FilterItem item = LambdaFilter.lt(TestUser::getStatus, -1);
        assertEquals("status", item.getField());
        assertEquals(-1, item.getValue());
    }

    @Test
    @DisplayName("测试 Lambda IN 空集合")
    void testLambdaInEmptyCollection() {
        List<Integer> emptyList = Arrays.asList();
        FilterItem item = LambdaFilter.in(TestUser::getStatus, emptyList);
        assertEquals("status", item.getField());
        assertEquals(0, item.getValues().size());
        // IN 操作符需要值，所以空集合时 isValid 应该返回 false
        assertFalse(item.isValid());
    }

    @Test
    @DisplayName("测试 Lambda BETWEEN 相同值")
    void testLambdaBetweenSameValue() {
        FilterItem item = LambdaFilter.between(TestUser::getAge, 18, 18);
        assertEquals("age", item.getField());
        assertEquals(2, item.getValues().size());
        assertEquals(18, item.getValues().get(0));
        assertEquals(18, item.getValues().get(1));
    }

    // ==================== 对比测试：Lambda vs 字符串 ====================

    @Test
    @DisplayName("对比：LambdaFilter 与 FilterItem 字符串方式结果一致")
    void testLambdaVsStringConsistency() {
        // Lambda 方式
        FilterItem lambdaItem = LambdaFilter.eq(TestUser::getStatus, 1);

        // 字符串方式
        FilterItem stringItem = FilterItem.eq("status", 1);

        // 验证结果一致
        assertEquals(stringItem.getField(), lambdaItem.getField());
        assertEquals(stringItem.getOperator(), lambdaItem.getOperator());
        assertEquals(stringItem.getValue(), lambdaItem.getValue());
    }

    @Test
    @DisplayName("对比：LambdaSort 与 SortItem 字符串方式结果一致")
    void testLambdaSortVsStringConsistency() {
        // Lambda 方式
        SortItem lambdaSort = LambdaSort.asc(TestUser::getCreateTime);

        // 字符串方式
        SortItem stringSort = SortItem.asc("createTime");

        // 验证结果一致
        assertEquals(stringSort.getField(), lambdaSort.getField());
        assertEquals(stringSort.isAsc(), lambdaSort.isAsc());
    }

    // ==================== 性能/缓存相关（说明性）====================

    @Test
    @DisplayName("测试 Lambda 字段名提取正确性")
    void testLambdaFieldNameExtraction() {
        // 测试各种 getter 方法名转换为字段名
        assertEquals("id", getFieldName(TestUser::getId));
        assertEquals("username", getFieldName(TestUser::getUsername));
        assertEquals("email", getFieldName(TestUser::getEmail));
        assertEquals("status", getFieldName(TestUser::getStatus));
        assertEquals("age", getFieldName(TestUser::getAge));
        assertEquals("salary", getFieldName(TestUser::getSalary));
        assertEquals("departmentId", getFieldName(TestUser::getDepartmentId));
        assertEquals("createTime", getFieldName(TestUser::getCreateTime));
        assertEquals("deleted", getFieldName(TestUser::getDeleted));
    }

    private <R> String getFieldName(com.jlhz.ug.dbcommon.util.SFunction<TestUser, R> func) {
        return com.jlhz.ug.dbcommon.util.SFunction.getFieldName(func);
    }
}
