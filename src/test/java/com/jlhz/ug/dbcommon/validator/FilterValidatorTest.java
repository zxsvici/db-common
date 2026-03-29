package com.jlhz.ug.dbcommon.validator;

import com.jlhz.ug.dbcommon.annotation.Filterable;
import com.jlhz.ug.dbcommon.annotation.FilterField;
import com.jlhz.ug.dbcommon.core.FilterItem;
import com.jlhz.ug.dbcommon.core.FilterType;
import com.jlhz.ug.dbcommon.core.PageRequest;
import com.jlhz.ug.dbcommon.exception.FilterException;
import com.jlhz.ug.dbcommon.metadata.EntityMetadataCache;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.util.List;

/**
 * FilterValidator 单元测试
 */
public class FilterValidatorTest {

    private DefaultFilterValidator validator;
    private EntityMetadataCache metadataCache;

    // 测试实体
    @Filterable(
            allowFields = {"id", "name", "age", "status"},
            denyFields = {"password"},
            maxPageSize = 100
    )
    public static class TestEntity {
        @FilterField(operators = {FilterType.EQ, FilterType.LIKE})
        private String name;

        @FilterField(operators = {FilterType.EQ, FilterType.GT, FilterType.LT})
        private Integer age;

        private Integer status;
        private String password;
    }

    @BeforeEach
    void setUp() {
        metadataCache = new EntityMetadataCache();
        validator = new DefaultFilterValidator();
        // 手动注入 metadataCache
        try {
            java.lang.reflect.Field field = DefaultFilterValidator.class.getDeclaredField("metadataCache");
            field.setAccessible(true);
            field.set(validator, metadataCache);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("测试验证有效字段")
    void testValidateValidField() {
        validator.validateField("name", TestEntity.class)
                .as(StepVerifier::create)
                .verifyComplete();
    }

    @Test
    @DisplayName("测试验证不允许的字段")
    void testValidateDeniedField() {
        validator.validateField("password", TestEntity.class)
                .as(StepVerifier::create)
                .expectError(FilterException.class)
                .verify();
    }

    @Test
    @DisplayName("测试验证不存在的字段")
    void testValidateNonExistentField() {
        validator.validateField("nonexistent", TestEntity.class)
                .as(StepVerifier::create)
                .expectError(FilterException.class)
                .verify();
    }

    @Test
    @DisplayName("测试验证允许的操作符")
    void testValidateAllowedOperator() {
        validator.validateOperator("name", "EQ", TestEntity.class)
                .as(StepVerifier::create)
                .verifyComplete();
    }

    @Test
    @DisplayName("测试验证不允许的操作符")
    void testValidateNotAllowedOperator() {
        // age 字段不允许 LIKE
        validator.validateOperator("age", "LIKE", TestEntity.class)
                .as(StepVerifier::create)
                .expectError(FilterException.class)
                .verify();
    }

    @Test
    @DisplayName("测试验证有效的 FilterItem")
    void testValidateValidFilterItem() {
        FilterItem item = FilterItem.eq("name", "test");
        validator.validate(item, TestEntity.class)
                .as(StepVerifier::create)
                .verifyComplete();
    }

    @Test
    @DisplayName("测试验证无效的 FilterItem - 空字段")
    void testValidateInvalidFilterItemEmptyField() {
        FilterItem item = FilterItem.builder()
                .field("")
                .operator(FilterType.EQ)
                .values(List.of(1))
                .build();

        validator.validate(item, TestEntity.class)
                .as(StepVerifier::create)
                .expectError(FilterException.class)
                .verify();
    }

    @Test
    @DisplayName("测试验证 OR 条件过多")
    void testValidateTooManyOrConditions() {
        // 创建超过 10 个 OR 条件
        FilterItem item = FilterItem.eq("name", "test");
        for (int i = 0; i < 11; i++) {
            item = item.or(FilterItem.eq("name", "test" + i));
        }

        validator.validate(item, TestEntity.class)
                .as(StepVerifier::create)
                .expectError(FilterException.class)
                .verify();
    }

    @Test
    @DisplayName("测试验证 LIKE 条件过多")
    void testValidateTooManyLikeConditions() {
        // 创建超过 5 个 LIKE 条件
        List<FilterItem> filters = List.of(
                FilterItem.like("name", "%a%"),
                FilterItem.like("name", "%b%"),
                FilterItem.like("name", "%c%"),
                FilterItem.like("name", "%d%"),
                FilterItem.like("name", "%e%"),
                FilterItem.like("name", "%f%")
        );

        validator.validate(filters, TestEntity.class)
                .as(StepVerifier::create)
                .expectError(FilterException.class)
                .verify();
    }

    @Test
    @DisplayName("测试验证 IN 值过多")
    void testValidateTooManyInValues() {
        // 创建超过 1000 个 IN 值
        Object[] values = new Object[1001];
        for (int i = 0; i < 1001; i++) {
            values[i] = i;
        }

        FilterItem item = FilterItem.in("age", values);

        validator.validate(item, TestEntity.class)
                .as(StepVerifier::create)
                .expectError(FilterException.class)
                .verify();
    }

    @Test
    @DisplayName("测试验证分页参数")
    void testValidatePageRequest() {
        PageRequest request = PageRequest.of(1, 50)
                .filter(FilterItem.eq("name", "test"));

        validator.validate(request, TestEntity.class)
                .as(StepVerifier::create)
                .verifyComplete();
    }

    @Test
    @DisplayName("测试验证分页参数 - 页码过小")
    void testValidatePageRequestInvalidPage() {
        PageRequest request = PageRequest.of(0, 50);  // 页码应该 >= 1

        validator.validate(request, TestEntity.class)
                .as(StepVerifier::create)
                .expectError(FilterException.class)
                .verify();
    }

    @Test
    @DisplayName("测试验证分页参数 - 每页大小超过限制")
    void testValidatePageRequestExceedsMaxSize() {
        PageRequest request = PageRequest.of(1, 200);  // 超过 maxPageSize=100

        validator.validate(request, TestEntity.class)
                .as(StepVerifier::create)
                .expectError(FilterException.class)
                .verify();
    }

    @Test
    @DisplayName("测试验证有效的值类型")
    void testValidateValidValueType() {
        // age 是 Integer 类型
        validator.validateValue("age", 25, TestEntity.class)
                .as(StepVerifier::create)
                .verifyComplete();
    }

    @Test
    @DisplayName("测试验证可转换的值类型")
    void testValidateConvertibleValueType() {
        // 传入 String 类型的数字，应该可以转换为 Integer
        validator.validateValue("age", "25", TestEntity.class)
                .as(StepVerifier::create)
                .verifyComplete();
    }
}
