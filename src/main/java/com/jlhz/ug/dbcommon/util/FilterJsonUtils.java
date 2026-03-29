package com.jlhz.ug.dbcommon.util;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.jlhz.ug.dbcommon.core.FilterItem;
import com.jlhz.ug.dbcommon.core.FilterType;
import com.jlhz.ug.dbcommon.core.LogicType;
import com.jlhz.ug.dbcommon.core.SortItem;

import java.util.ArrayList;
import java.util.List;

/**
 * Filter JSON 工具类
 * 用于前后端之间传递 Filter 条件
 */
public class FilterJsonUtils {

    /**
     * 将 JSON 字符串解析为 FilterItem 列表
     */
    public static List<FilterItem> parseFilters(String json) {
        if (json == null || json.isBlank()) {
            return new ArrayList<>();
        }

        JSONArray array = JSON.parseArray(json);
        return parseFilterArray(array);
    }

    /**
     * 将 FilterItem 列表序列化为 JSON 字符串
     */
    public static String toJson(List<FilterItem> filters) {
        if (filters == null || filters.isEmpty()) {
            return "[]";
        }
        return JSON.toJSONString(filters);
    }

    /**
     * 将单个 FilterItem 序列化为 JSON 字符串
     */
    public static String toJson(FilterItem filter) {
        if (filter == null) {
            return "{}";
        }
        return JSON.toJSONString(filter);
    }

    /**
     * 解析排序条件
     */
    public static List<SortItem> parseSorts(String json) {
        if (json == null || json.isBlank()) {
            return new ArrayList<>();
        }

        JSONArray array = JSON.parseArray(json);
        List<SortItem> sorts = new ArrayList<>();

        for (int i = 0; i < array.size(); i++) {
            JSONObject obj = array.getJSONObject(i);
            SortItem sort = SortItem.builder()
                    .field(obj.getString("field"))
                    .asc(obj.getBooleanValue("asc", true))
                    .priority(obj.getIntValue("priority", 0))
                    .build();
            sorts.add(sort);
        }

        return sorts;
    }

    /**
     * 将排序条件序列化为 JSON
     */
    public static String sortsToJson(List<SortItem> sorts) {
        if (sorts == null || sorts.isEmpty()) {
            return "[]";
        }
        return JSON.toJSONString(sorts);
    }

    /**
     * 解析嵌套的 FilterItem
     */
    private static List<FilterItem> parseFilterArray(JSONArray array) {
        List<FilterItem> filters = new ArrayList<>();

        for (int i = 0; i < array.size(); i++) {
            JSONObject obj = array.getJSONObject(i);
            FilterItem filter = parseFilterObject(obj);
            if (filter != null) {
                filters.add(filter);
            }
        }

        return filters;
    }

    private static FilterItem parseFilterObject(JSONObject obj) {
        if (obj == null) {
            return null;
        }

        FilterItem.FilterItemBuilder builder = FilterItem.builder();

        // 基础字段
        builder.field(obj.getString("field"));

        // 操作符
        String operatorStr = obj.getString("operator");
        if (operatorStr != null && !operatorStr.isEmpty()) {
            builder.operator(FilterType.fromCode(operatorStr));
        }

        // 值
        JSONArray valuesArray = obj.getJSONArray("values");
        if (valuesArray != null) {
            List<Object> values = new ArrayList<>();
            for (int i = 0; i < valuesArray.size(); i++) {
                values.add(valuesArray.get(i));
            }
            builder.values(values);
        }

        // 逻辑类型
        String logicTypeStr = obj.getString("logicType");
        if (logicTypeStr != null) {
            builder.logicType(LogicType.valueOf(logicTypeStr));
        }

        // 分组标记
        builder.grouped(obj.getBooleanValue("grouped", false));

        // 子条件
        JSONArray childrenArray = obj.getJSONArray("children");
        if (childrenArray != null && !childrenArray.isEmpty()) {
            builder.children(parseFilterArray(childrenArray));
        }

        return builder.build();
    }

    // ==================== 便捷方法 ====================

    /**
     * 创建简单的相等过滤条件 JSON
     */
    public static String eq(String field, Object value) {
        return toJson(FilterItem.eq(field, value));
    }

    /**
     * 创建范围过滤条件 JSON
     */
    public static String between(String field, Object start, Object end) {
        return toJson(FilterItem.between(field, start, end));
    }

    /**
     * 创建 IN 过滤条件 JSON
     */
    public static String in(String field, Object... values) {
        return toJson(FilterItem.in(field, values));
    }

    /**
     * 创建模糊查询条件 JSON
     */
    public static String like(String field, String pattern) {
        return toJson(FilterItem.like(field, pattern));
    }

    /**
     * 创建升序排序 JSON
     */
    public static String asc(String field) {
        return JSON.toJSONString(SortItem.asc(field));
    }

    /**
     * 创建降序排序 JSON
     */
    public static String desc(String field) {
        return JSON.toJSONString(SortItem.desc(field));
    }
}
