package com.jlhz.ug.dbcommon;

import com.jlhz.ug.dbcommon.core.PageResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * PageResult 单元测试
 */
public class PageResultTest {

    @Test
    @DisplayName("测试创建空分页结果")
    void testEmpty() {
        com.jlhz.ug.dbcommon.core.PageRequest request = com.jlhz.ug.dbcommon.core.PageRequest.of(1, 20);
        PageResult<String> result = PageResult.empty(request);

        assertEquals(1, result.getPage());
        assertEquals(20, result.getSize());
        assertEquals(0, result.getTotal());
        assertEquals(0, result.getTotalPages());
        assertTrue(result.getContent().isEmpty());
        assertTrue(result.isEmpty());
        assertFalse(result.isHasNext());
        assertFalse(result.isHasPrevious());
    }

    @Test
    @DisplayName("测试创建分页结果")
    void testOf() {
        List<String> content = Arrays.asList("a", "b", "c");
        PageResult<String> result = PageResult.of(1, 10, 25L, content);

        assertEquals(1, result.getPage());
        assertEquals(10, result.getSize());
        assertEquals(25L, result.getTotal());
        assertEquals(3, result.getTotalPages());  // 25/10 = 3 pages
        assertEquals(3, result.getContent().size());
        assertFalse(result.isEmpty());
        assertTrue(result.isHasNext());  // 有下一页
        assertFalse(result.isHasPrevious());  // 没有上一页（第一页）
    }

    @Test
    @DisplayName("测试分页结果 - 最后一页")
    void testOfLastPage() {
        List<String> content = Arrays.asList("x", "y");
        PageResult<String> result = PageResult.of(3, 10, 22L, content);

        assertEquals(3, result.getPage());
        assertEquals(3, result.getTotalPages());  // 22/10 = 3 pages
        assertFalse(result.isHasNext());  // 没有下一页（最后一页）
        assertTrue(result.isHasPrevious());  // 有上一页
    }

    @Test
    @DisplayName("测试分页结果 - 中间页")
    void testOfMiddlePage() {
        List<String> content = Arrays.asList("a", "b", "c", "d");
        PageResult<String> result = PageResult.of(2, 10, 35L, content);

        assertEquals(2, result.getPage());
        assertEquals(4, result.getTotalPages());  // 35/10 = 4 pages
        assertTrue(result.isHasNext());  // 有下一页
        assertTrue(result.isHasPrevious());  // 有上一页
    }

    @Test
    @DisplayName("测试分页结果 - 空内容")
    void testOfEmptyContent() {
        PageResult<String> result = PageResult.of(1, 10, 0L, Collections.emptyList());

        assertEquals(0, result.getTotal());
        assertEquals(0, result.getTotalPages());
        assertTrue(result.isEmpty());
        assertTrue(result.getContent().isEmpty());
    }

    @Test
    @DisplayName("测试分页结果 - null 内容转为空列表")
    void testOfNullContent() {
        PageResult<String> result = PageResult.of(1, 10, 0L, null);

        assertNotNull(result.getContent());
        assertTrue(result.getContent().isEmpty());
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("测试 map 转换")
    void testMap() {
        List<Integer> content = Arrays.asList(1, 2, 3);
        PageResult<Integer> intResult = PageResult.of(1, 10, 25L, content);

        PageResult<String> strResult = intResult.map(String::valueOf);

        assertEquals(intResult.getPage(), strResult.getPage());
        assertEquals(intResult.getSize(), strResult.getSize());
        assertEquals(intResult.getTotal(), strResult.getTotal());
        assertEquals(intResult.getTotalPages(), strResult.getTotalPages());

        assertEquals("1", strResult.getContent().get(0));
        assertEquals("2", strResult.getContent().get(1));
        assertEquals("3", strResult.getContent().get(2));
    }

    @Test
    @DisplayName("测试 map 转换 - 空列表")
    void testMapEmpty() {
        PageResult<Integer> intResult = PageResult.of(1, 10, 0L, Collections.emptyList());
        PageResult<String> strResult = intResult.map(String::valueOf);

        assertTrue(strResult.getContent().isEmpty());
    }

    @Test
    @DisplayName("测试 getTotalElements 别名")
    void testGetTotalElements() {
        PageResult<String> result = PageResult.of(1, 10, 100L, Arrays.asList("a"));
        assertEquals(100L, result.getTotalElements());
        assertEquals(result.getTotal(), result.getTotalElements());
    }

    @Test
    @DisplayName("测试 getNumber 别名")
    void testGetNumber() {
        PageResult<String> result = PageResult.of(5, 10, 100L, Arrays.asList("a"));
        assertEquals(5, result.getNumber());
        assertEquals(result.getPage(), result.getNumber());
    }

    @Test
    @DisplayName("测试总页数计算")
    void testTotalPagesCalculation() {
        // 正好整除
        PageResult<String> result1 = PageResult.of(1, 10, 30L, Arrays.asList("a"));
        assertEquals(3, result1.getTotalPages());

        // 有余数
        PageResult<String> result2 = PageResult.of(1, 10, 35L, Arrays.asList("a"));
        assertEquals(4, result2.getTotalPages());  // 35/10 = 3.5 -> 4 pages

        // 为0
        PageResult<String> result3 = PageResult.of(1, 10, 0L, Collections.emptyList());
        assertEquals(0, result3.getTotalPages());

        // 小于一页
        PageResult<String> result4 = PageResult.of(1, 10, 5L, Arrays.asList("a"));
        assertEquals(1, result4.getTotalPages());
    }

    @Test
    @DisplayName("测试 PageResult Builder")
    void testBuilder() {
        PageResult<String> result = PageResult.<String>builder()
                .page(2)
                .size(20)
                .total(100L)
                .totalPages(5)
                .content(Arrays.asList("a", "b"))
                .hasNext(true)
                .hasPrevious(true)
                .empty(false)
                .build();

        assertEquals(2, result.getPage());
        assertEquals(20, result.getSize());
        assertEquals(100L, result.getTotal());
        assertEquals(5, result.getTotalPages());
        assertEquals(2, result.getContent().size());
        assertTrue(result.isHasNext());
        assertTrue(result.isHasPrevious());
        assertFalse(result.isEmpty());
    }
}
