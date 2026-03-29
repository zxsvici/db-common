package com.jlhz.ug.dbcommon;

import com.jlhz.ug.dbcommon.core.FilterItem;
import com.jlhz.ug.dbcommon.core.FilterType;
import com.jlhz.ug.dbcommon.core.SortItem;
import com.jlhz.ug.dbcommon.util.FilterJsonUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * FilterJsonUtils 单元测试
 */
public class FilterJsonUtilsTest {

    @Test
    @DisplayName("测试解析简单等值查询 JSON")
    void testParseSimpleEq() {
        String json = "[{\"field\":\"status\",\"operator\":\"EQ\",\"values\":[1]}]";
        List<FilterItem> filters = FilterJsonUtils.parseFilters(json);

        assertEquals(1, filters.size());
        assertEquals("status", filters.get(0).getField());
        assertEquals(FilterType.EQ, filters.get(0).getOperator());
        assertEquals(1, filters.get(0).getValue());
    }

    @Test
    @DisplayName("测试解析范围查询 JSON")
    void testParseBetween() {
        String json = "[{\"field\":\"age\",\"operator\":\"BETWEEN\",\"values\":[18,60]}]";
        List<FilterItem> filters = FilterJsonUtils.parseFilters(json);

        assertEquals(1, filters.size());
        assertEquals("age", filters.get(0).getField());
        assertEquals(FilterType.BETWEEN, filters.get(0).getOperator());
        assertEquals(2, filters.get(0).getValues().size());
    }

    @Test
    @DisplayName("测试解析 IN 查询 JSON")
    void testParseIn() {
        String json = "[{\"field\":\"status\",\"operator\":\"IN\",\"values\":[1,2,3]}]";
        List<FilterItem> filters = FilterJsonUtils.parseFilters(json);

        assertEquals(1, filters.size());
        assertEquals(FilterType.IN, filters.get(0).getOperator());
        assertEquals(3, filters.get(0).getValues().size());
    }

    @Test
    @DisplayName("测试解析空 JSON")
    void testParseEmpty() {
        List<FilterItem> filters = FilterJsonUtils.parseFilters("");
        assertTrue(filters.isEmpty());

        List<FilterItem> filters2 = FilterJsonUtils.parseFilters(null);
        assertTrue(filters2.isEmpty());
    }

    @Test
    @DisplayName("测试序列化 FilterItem 列表")
    void testSerializeFilters() {
        List<FilterItem> filters = List.of(
                FilterItem.eq("status", 1),
                FilterItem.gt("age", 18)
        );

        String json = FilterJsonUtils.toJson(filters);
        assertNotNull(json);
        assertTrue(json.contains("status"));
        assertTrue(json.contains("age"));
    }

    @Test
    @DisplayName("测试序列化单个 FilterItem")
    void testSerializeSingleFilter() {
        FilterItem filter = FilterItem.eq("status", 1);
        String json = FilterJsonUtils.toJson(filter);

        assertNotNull(json);
        assertTrue(json.contains("EQ"));
    }

    @Test
    @DisplayName("测试解析排序 JSON")
    void testParseSorts() {
        String json = "[{\"field\":\"age\",\"asc\":true},{\"field\":\"name\",\"asc\":false}]";
        List<SortItem> sorts = FilterJsonUtils.parseSorts(json);

        assertEquals(2, sorts.size());
        assertEquals("age", sorts.get(0).getField());
        assertTrue(sorts.get(0).isAsc());
        assertEquals("name", sorts.get(1).getField());
        assertFalse(sorts.get(1).isAsc());
    }

    @Test
    @DisplayName("测试序列化排序列表")
    void testSerializeSorts() {
        List<SortItem> sorts = List.of(
                SortItem.asc("age"),
                SortItem.desc("name")
        );

        String json = FilterJsonUtils.sortsToJson(sorts);
        assertNotNull(json);
        assertTrue(json.contains("age"));
        assertTrue(json.contains("name"));
    }

    @Test
    @DisplayName("测试便捷方法 - eq")
    void testEqHelper() {
        String json = FilterJsonUtils.eq("status", 1);
        List<FilterItem> filters = FilterJsonUtils.parseFilters("[" + json + "]");

        assertEquals(1, filters.size());
        assertEquals("status", filters.get(0).getField());
    }

    @Test
    @DisplayName("测试便捷方法 - between")
    void testBetweenHelper() {
        String json = FilterJsonUtils.between("age", 18, 60);
        assertNotNull(json);
        assertTrue(json.contains("BETWEEN"));
    }

    @Test
    @DisplayName("测试便捷方法 - in")
    void testInHelper() {
        String json = FilterJsonUtils.in("status", 1, 2, 3);
        assertNotNull(json);
        assertTrue(json.contains("IN"));
    }

    @Test
    @DisplayName("测试便捷方法 - like")
    void testLikeHelper() {
        String json = FilterJsonUtils.like("name", "%test%");
        assertNotNull(json);
        assertTrue(json.contains("LIKE"));
    }

    @Test
    @DisplayName("测试便捷方法 - asc")
    void testAscHelper() {
        String json = FilterJsonUtils.asc("age");
        assertNotNull(json);
        assertTrue(json.contains("age"));
    }

    @Test
    @DisplayName("测试便捷方法 - desc")
    void testDescHelper() {
        String json = FilterJsonUtils.desc("createTime");
        assertNotNull(json);
        assertTrue(json.contains("createTime"));
    }

    @Test
    @DisplayName("测试解析嵌套条件")
    void testParseNestedConditions() {
        String json = "[{" +
                "\"field\":\"status\"," +
                "\"operator\":\"EQ\"," +
                "\"values\":[1]," +
                "\"logicType\":\"AND\"," +
                "\"children\":[" +
                "{\"field\":\"age\",\"operator\":\"GT\",\"values\":[18]}" +
                "]" +
                "}]";

        List<FilterItem> filters = FilterJsonUtils.parseFilters(json);
        assertEquals(1, filters.size());
        assertNotNull(filters.get(0).getChildren());
        assertEquals(1, filters.get(0).getChildren().size());
    }

    @Test
    @DisplayName("测试解析分组条件")
    void testParseGroupedCondition() {
        String json = "[{\"field\":\"status\",\"operator\":\"EQ\",\"values\":[1],\"grouped\":true}]";
        List<FilterItem> filters = FilterJsonUtils.parseFilters(json);

        assertEquals(1, filters.size());
        assertTrue(filters.get(0).isGrouped());
    }
}
