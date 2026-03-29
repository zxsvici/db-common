package com.jlhz.ug.dbcommon.jooq;

import com.jlhz.ug.dbcommon.core.FilterItem;
import com.jlhz.ug.dbcommon.core.LambdaFilter;
import com.jlhz.ug.dbcommon.entity.TestUser;
import org.jooq.DSLContext;
import org.jooq.Record;
import org.jooq.Select;
import org.jooq.impl.DSL;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * jOOQ JOIN 生成的 SQL 示例测试
 * 展示多表关联生成的实际 SQL
 */
class JooqJoinSqlTest {

    private DSLContext dsl;

    @BeforeEach
    void setUp() {
        // 使用 H2 方言，实际项目根据数据库切换
        dsl = DSL.using(org.jooq.SQLDialect.H2);
    }

    @Test
    @DisplayName("示例1: LEFT JOIN 生成的 SQL")
    void testLeftJoinSql() {
        // 构建查询：用户 + 部门
        Select<Record> query = JooqFilterBuilder.builder(dsl)
                .select("u.id", "u.username", "u.email", "d.name as dept_name")
                .from("users", "u")
                .leftJoin("departments", "dept_id", "id")
                .where(LambdaFilter.eq(TestUser::getStatus, 1))
                .buildWithWhere();

        String sql = query.getSQL();
        System.out.println("【LEFT JOIN 生成的 SQL】");
        System.out.println(sql);
        System.out.println();

        // 断言验证
        assertTrue(sql.toLowerCase().contains("left join"));
        assertTrue(sql.contains("departments"));
        assertTrue(sql.contains("on"));
    }

    @Test
    @DisplayName("示例2: 多表关联生成的 SQL")
    void testMultipleJoinSql() {
        // 构建查询：用户 + 部门 + 角色
        Select<Record> query = JooqFilterBuilder.builder(dsl)
                .select(
                        "u.id",
                        "u.username",
                        "d.name as dept_name",
                        "r.role_name"
                )
                .from("users", "u")
                .leftJoin("departments", "dept_id", "id")
                .leftJoin("user_roles", "ur", "u.id", "user_id")
                .leftJoin("roles", "r", "ur.role_id", "id")
                .where(LambdaFilter.gt(TestUser::getAge, 18))
                .buildWithWhere();

        String sql = query.getSQL();
        System.out.println("【多表 LEFT JOIN 生成的 SQL】");
        System.out.println(sql);
        System.out.println();

        // 验证有 3 个 LEFT JOIN
        long joinCount = sql.toLowerCase().split("left join").length - 1;
        assertTrue(joinCount >= 3, "应该至少有 3 个 LEFT JOIN");
    }

    @Test
    @DisplayName("示例3: INNER JOIN 生成的 SQL")
    void testInnerJoinSql() {
        // 构建查询：只返回有订单的用户
        Select<Record> query = JooqFilterBuilder.builder(dsl)
                .select("u.id", "u.username", "o.order_no", "o.total_amount")
                .from("users", "u")
                .innerJoin("orders", "o", "u.id", "user_id")
                .where(FilterItem.gt("o.total_amount", 100))
                .buildWithWhere();

        String sql = query.getSQL();
        System.out.println("【INNER JOIN 生成的 SQL】");
        System.out.println(sql);
        System.out.println();

        assertTrue(sql.toLowerCase().contains("inner join"));
    }

    @Test
    @DisplayName("示例4: 复杂条件 + JOIN 生成的 SQL")
    void testComplexConditionWithJoin() {
        // 构建复杂查询
        List<FilterItem> filters = Arrays.asList(
                LambdaFilter.eq(TestUser::getStatus, 1),
                LambdaFilter.between(TestUser::getAge, 18, 60),
                LambdaFilter.like(TestUser::getUsername, "%admin%")
        );

        Select<Record> query = JooqFilterBuilder.builder(dsl)
                .select("u.id", "u.username", "u.age", "d.name as dept_name")
                .from("test_users", "u")
                .leftJoin("departments", "d", "department_id", "id")
                .where(filters)
                .orderBy(LambdaFilter.asc(TestUser::getId))
                .page(2, 10)
                .buildFull();

        String sql = query.getSQL();
        System.out.println("【复杂条件 + JOIN + 分页 生成的 SQL】");
        System.out.println(sql);
        System.out.println();

        assertTrue(sql.toLowerCase().contains("left join"));
        assertTrue(sql.toLowerCase().contains("where"));
        assertTrue(sql.toLowerCase().contains("order by"));
        assertTrue(sql.toLowerCase().contains("limit") || sql.toLowerCase().contains("offset"));
    }

    @Test
    @DisplayName("示例5: 使用 JoinCondition 构建")
    void testJoinConditionBuilder() {
        // 使用 JoinCondition 链式构建
        JoinCondition deptJoin = JoinCondition
                .leftJoin("departments", "dept_id", "id")
                .as("d")
                .select("name", "code");

        Select<Record> query = JooqFilterBuilder.builder(dsl)
                .select("u.id", "u.username")
                .from("users", "u")
                .join(deptJoin)
                .where(LambdaFilter.eq(TestUser::getStatus, 1))
                .buildWithWhere();

        String sql = query.getSQL();
        System.out.println("【JoinCondition 构建的 SQL】");
        System.out.println(sql);
        System.out.println();

        assertNotNull(sql);
    }

    @Test
    @DisplayName("示例6: 打印各种 JOIN 的 SQL 对比")
    void testAllJoinTypes() {
        System.out.println("========== 各种 JOIN 类型生成的 SQL 对比 ==========\n");

        // LEFT JOIN
        String leftSql = JooqFilterBuilder.builder(dsl)
                .from("users", "u")
                .leftJoin("orders", "u.id", "user_id")
                .buildWithWhere()
                .getSQL();
        System.out.println("【1. LEFT JOIN】");
        System.out.println(formatSql(leftSql));
        System.out.println();

        // RIGHT JOIN
        String rightSql = JooqFilterBuilder.builder(dsl)
                .from("users", "u")
                .rightJoin("orders", "u.id", "user_id")
                .buildWithWhere()
                .getSQL();
        System.out.println("【2. RIGHT JOIN】");
        System.out.println(formatSql(rightSql));
        System.out.println();

        // INNER JOIN
        String innerSql = JooqFilterBuilder.builder(dsl)
                .from("users", "u")
                .innerJoin("orders", "u.id", "user_id")
                .buildWithWhere()
                .getSQL();
        System.out.println("【3. INNER JOIN】");
        System.out.println(formatSql(innerSql));
        System.out.println();
    }

    /**
     * 简单格式化 SQL（添加换行）
     */
    private String formatSql(String sql) {
        return sql
                .replaceAll("(?i)select ", "SELECT ")
                .replaceAll("(?i) from ", "\nFROM ")
                .replaceAll("(?i) left join ", "\nLEFT JOIN ")
                .replaceAll("(?i) right join ", "\nRIGHT JOIN ")
                .replaceAll("(?i) inner join ", "\nINNER JOIN ")
                .replaceAll("(?i) on ", "\n  ON ")
                .replaceAll("(?i) where ", "\nWHERE ")
                .replaceAll("(?i) order by ", "\nORDER BY ")
                .replaceAll("(?i) limit ", "\nLIMIT ");
    }
}
