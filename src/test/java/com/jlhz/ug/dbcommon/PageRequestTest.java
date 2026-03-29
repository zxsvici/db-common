package com.jlhz.ug.dbcommon;

import com.jlhz.ug.dbcommon.core.FilterItem;
import com.jlhz.ug.dbcommon.core.PageRequest;
import com.jlhz.ug.dbcommon.core.SortItem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * PageRequest 和 SortItem 单元测试
 */
public class PageRequestTest {

    @Test
    @DisplayName("测试创建分页请求")
    void testOf() {
        PageRequest request = PageRequest.of(1, 20);

        assertEquals(1, request.getPage());
        assertEquals(20, request.getSize());
        assertEquals(0, request.getOffset());
        assertTrue(request.getFilters().isEmpty());
        assertTrue(request.getSorts().isEmpty());
    }

    @Test
    @DisplayName("测试创建分页请求 - 带过滤条件")
    void testOfWithFilters() {
        List<FilterItem> filters = List.of(FilterItem.eq("status", 1));
        PageRequest request = PageRequest.of(2, 10, filters);

        assertEquals(2, request.getPage());
        assertEquals(10, request.getSize());
        assertEquals(10, request.getOffset());
        assertEquals(1, request.getFilters().size());
    }

    @Test
    @DisplayName("测试创建分页请求 - 可变参数过滤器")
    void testOfWithVarargsFilters() {
        PageRequest request = PageRequest.of(1, 10,
                FilterItem.eq("status", 1),
                FilterItem.gt("age", 18)
        );

        assertEquals(2, request.getFilters().size());
    }

    @Test
    @DisplayName("测试添加过滤器")
    void testFilter() {
        PageRequest request = PageRequest.of(1, 10)
                .filter(FilterItem.eq("status", 1));

        assertEquals(1, request.getFilters().size());

        request.filter(FilterItem.gt("age", 18));
        assertEquals(2, request.getFilters().size());
    }

    @Test
    @DisplayName("测试添加排序")
    void testSort() {
        PageRequest request = PageRequest.of(1, 10)
                .sort(SortItem.asc("name"));

        assertEquals(1, request.getSorts().size());

        request.sort(SortItem.desc("createTime"));
        assertEquals(2, request.getSorts().size());
    }

    @Test
    @DisplayName("测试添加排序 - 简化方法")
    void testSortSimplified() {
        PageRequest request = PageRequest.of(1, 10)
                .sort("name", true)   // 升序
                .sort("age", false);  // 降序

        assertEquals(2, request.getSorts().size());
        assertTrue(request.getSorts().get(0).isAsc());
        assertFalse(request.getSorts().get(1).isAsc());
    }

    @Test
    @DisplayName("测试偏移量计算")
    void testOffsetCalculation() {
        PageRequest request1 = PageRequest.of(1, 20);
        assertEquals(0, request1.getOffset());  // 第一页从0开始

        PageRequest request2 = PageRequest.of(2, 20);
        assertEquals(20, request2.getOffset());  // 第二页从20开始

        PageRequest request3 = PageRequest.of(3, 10);
        assertEquals(20, request3.getOffset());  // 第三页从20开始
    }

    @Test
    @DisplayName("测试限制值")
    void testLimit() {
        PageRequest request = PageRequest.of(1, 50);
        assertEquals(50, request.getLimit());
    }

    @Test
    @DisplayName("测试是否有过滤器")
    void testHasFilters() {
        PageRequest request1 = PageRequest.of(1, 10);
        assertFalse(request1.hasFilters());

        PageRequest request2 = PageRequest.of(1, 10, FilterItem.eq("status", 1));
        assertTrue(request2.hasFilters());
    }

    @Test
    @DisplayName("测试是否有排序")
    void testHasSorts() {
        PageRequest request1 = PageRequest.of(1, 10);
        assertFalse(request1.hasSorts());

        PageRequest request2 = PageRequest.of(1, 10)
                .sort("name", true);
        assertTrue(request2.hasSorts());
    }

    @Test
    @DisplayName("测试链式调用")
    void testChaining() {
        PageRequest request = PageRequest.of(1, 20)
                .filter(FilterItem.eq("status", 1))
                .filter(FilterItem.gt("age", 18))
                .sort("name", true)
                .sort("createTime", false);

        assertEquals(2, request.getFilters().size());
        assertEquals(2, request.getSorts().size());
    }

    // ==================== SortItem 测试 ====================

    @Test
    @DisplayName("测试创建升序排序")
    void testSortItemAsc() {
        SortItem sort = SortItem.asc("name");

        assertEquals("name", sort.getField());
        assertTrue(sort.isAsc());
        assertEquals(0, sort.getPriority());
    }

    @Test
    @DisplayName("测试创建降序排序")
    void testSortItemDesc() {
        SortItem sort = SortItem.desc("createTime");

        assertEquals("createTime", sort.getField());
        assertFalse(sort.isAsc());
        assertEquals(0, sort.getPriority());
    }

    @Test
    @DisplayName("测试创建带优先级的升序排序")
    void testSortItemAscWithPriority() {
        SortItem sort = SortItem.asc("name", 1);

        assertEquals("name", sort.getField());
        assertTrue(sort.isAsc());
        assertEquals(1, sort.getPriority());
    }

    @Test
    @DisplayName("测试创建带优先级的降序排序")
    void testSortItemDescWithPriority() {
        SortItem sort = SortItem.desc("createTime", 2);

        assertEquals("createTime", sort.getField());
        assertFalse(sort.isAsc());
        assertEquals(2, sort.getPriority());
    }

    @Test
    @DisplayName("测试 SortItem Builder")
    void testSortItemBuilder() {
        SortItem sort = SortItem.builder()
                .field("age")
                .asc(false)
                .priority(5)
                .build();

        assertEquals("age", sort.getField());
        assertFalse(sort.isAsc());
        assertEquals(5, sort.getPriority());
    }
}
