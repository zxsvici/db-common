package com.jlhz.ug.dbcommon;

import com.jlhz.ug.dbcommon.config.TestConfig;
import com.jlhz.ug.dbcommon.core.FilterItem;
import com.jlhz.ug.dbcommon.core.PageRequest;
import com.jlhz.ug.dbcommon.core.PageResult;
import com.jlhz.ug.dbcommon.core.SortItem;
import com.jlhz.ug.dbcommon.entity.TestUser;
import com.jlhz.ug.dbcommon.repository.TestUserRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * R2DBC 过滤器查询测试
 */
@SpringBootTest(classes = TestConfig.class)
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class R2dbcFilterRepositoryTest {

    @Autowired
    private TestUserRepository userRepository;

    @BeforeEach
    void setUp() {
        // 显式清理数据并插入新数据
        userRepository.getTemplate().getDatabaseClient()
                .sql("DELETE FROM test_users")
                .fetch()
                .rowsUpdated()
                .onErrorResume(e -> reactor.core.publisher.Mono.just(0L))
                .block();

        insertTestData().blockLast();
    }

    private Flux<TestUser> insertTestData() {
        // 使用显式ID插入，覆盖可能存在的残留数据
        List<TestUser> users = Arrays.asList(
                TestUser.builder()
                        .id(1L)
                        .username("zhangsan")
                        .email("zhangsan@example.com")
                        .password("123456")
                        .status(1)
                        .age(25)
                        .salary(new BigDecimal("5000.00"))
                        .departmentId(1L)
                        .createTime(LocalDateTime.now())
                        .deleted(false)
                        .build(),
                TestUser.builder()
                        .id(2L)
                        .username("lisi")
                        .email("lisi@example.com")
                        .password("123456")
                        .status(1)
                        .age(30)
                        .salary(new BigDecimal("8000.00"))
                        .departmentId(1L)
                        .createTime(LocalDateTime.now())
                        .deleted(false)
                        .build(),
                TestUser.builder()
                        .id(3L)
                        .username("wangwu")
                        .email("wangwu@example.com")
                        .password("123456")
                        .status(0)
                        .age(28)
                        .salary(new BigDecimal("6000.00"))
                        .departmentId(2L)
                        .createTime(LocalDateTime.now())
                        .deleted(false)
                        .build(),
                TestUser.builder()
                        .id(4L)
                        .username("zhaoliu")
                        .email("zhaoliu@example.com")
                        .password("123456")
                        .status(1)
                        .age(35)
                        .salary(new BigDecimal("12000.00"))
                        .departmentId(2L)
                        .createTime(LocalDateTime.now())
                        .deleted(false)
                        .build(),
                TestUser.builder()
                        .id(5L)
                        .username("test_user")
                        .email("test@example.com")
                        .password("123456")
                        .status(1)
                        .age(22)
                        .salary(new BigDecimal("4500.00"))
                        .departmentId(3L)
                        .createTime(LocalDateTime.now())
                        .deleted(false)
                        .build()
        );

        return Flux.fromIterable(users)
                .flatMap(userRepository.getTemplate()::insert);
    }

    // ==================== 基础查询测试 ====================

    @Test
    @DisplayName("测试 EQ 等值查询")
    void testEqQuery() {
        userRepository.findByFilters(FilterItem.eq("status", 1))
                .collectList()
                .as(StepVerifier::create)
                .assertNext(list -> {
                    Assertions.assertEquals(4, list.size(), "应该有4个status=1的用户");
                    list.forEach(user -> {
                        Assertions.assertEquals(1, user.getStatus());
                    });
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("测试 NE 不等值查询")
    void testNeQuery() {
        userRepository.findByFilters(FilterItem.ne("status", 1))
                .collectList()
                .as(StepVerifier::create)
                .assertNext(list -> {
                    Assertions.assertEquals(1, list.size(), "应该有1个status!=1的用户");
                    Assertions.assertEquals("wangwu", list.get(0).getUsername());
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("测试 GT 大于查询")
    void testGtQuery() {
        userRepository.findByFilters(FilterItem.gt("age", 28))
                .collectList()
                .as(StepVerifier::create)
                .assertNext(list -> {
                    Assertions.assertEquals(2, list.size(), "应该有2个age>28的用户");
                    list.forEach(user ->{
                        Assertions.assertTrue(user.getAge() > 28);
                    });
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("测试 GTE 大于等于查询")
    void testGteQuery() {
        userRepository.findByFilters(FilterItem.gte("age", 30))
                .collectList()
                .as(StepVerifier::create)
                .assertNext(list -> {
                    Assertions.assertEquals(2, list.size(), "应该有2个age>=30的用户");
                    list.forEach(user -> {
                        Assertions.assertTrue(user.getAge() >= 30);
                    });
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("测试 LT 小于查询")
    void testLtQuery() {
        userRepository.findByFilters(FilterItem.lt("age", 25))
                .collectList()
                .as(StepVerifier::create)
                .assertNext(list -> {
                    Assertions.assertEquals(1, list.size(), "应该有1个age<25的用户");
                    Assertions.assertEquals("test_user", list.get(0).getUsername());
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("测试 LTE 小于等于查询")
    void testLteQuery() {
        userRepository.findByFilters(FilterItem.lte("age", 25))
                .collectList()
                .as(StepVerifier::create)
                .assertNext(list -> {
                    Assertions.assertEquals(2, list.size(), "应该有2个age<=25的用户");
                    list.forEach(user -> {
                        Assertions.assertTrue(user.getAge() <= 25);
                    });
                })
                .verifyComplete();
    }

    // ==================== 范围查询测试 ====================

    @Test
    @DisplayName("测试 BETWEEN 范围查询")
    void testBetweenQuery() {
        userRepository.findByFilters(FilterItem.between("age", 25, 30))
                .collectList()
                .as(StepVerifier::create)
                .assertNext(list -> {
                    Assertions.assertEquals(3, list.size(), "应该有3个age在25-30之间的用户");
                    list.forEach(user -> {
                        Assertions.assertTrue(user.getAge() >= 25 && user.getAge() <= 30);
                    });
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("测试 BETWEEN 薪资范围查询")
    void testBetweenSalaryQuery() {
        userRepository.findByFilters(FilterItem.between("salary", new BigDecimal("5000"), new BigDecimal("8000")))
                .collectList()
                .as(StepVerifier::create)
                .assertNext(list -> {
                    // salary 在 5000-8000 范围内的有: zhangsan(5000), wangwu(6000), lisi(8000) = 3条
                    Assertions.assertEquals(3, list.size(), "应该有3个薪资在5000-8000之间的用户");
                })
                .verifyComplete();
    }

    // ==================== 集合查询测试 ====================

    @Test
    @DisplayName("测试 IN 包含查询")
    void testInQuery() {
        userRepository.findByFilters(FilterItem.in("departmentId", 1L, 2L))
                .collectList()
                .as(StepVerifier::create)
                .assertNext(list -> {
                    Assertions.assertEquals(4, list.size(), "应该有4个部门为1或2的用户");
                    list.forEach(user -> {
                        Assertions.assertTrue(user.getDepartmentId() == 1L || user.getDepartmentId() == 2L);
                    });
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("测试 NIN 不包含查询")
    void testNinQuery() {
        userRepository.findByFilters(FilterItem.nin("departmentId", 1L, 2L))
                .collectList()
                .as(StepVerifier::create)
                .assertNext(list -> {
                    Assertions.assertEquals(1, list.size(), "应该有1个部门不为1或2的用户");
                    Assertions.assertTrue(list.get(0).getDepartmentId() == 3L);
                })
                .verifyComplete();
    }

    // ==================== 模糊查询测试 ====================

    @Test
    @DisplayName("测试 LIKE 模糊查询")
    void testLikeQuery() {
        userRepository.findByFilters(FilterItem.like("username", "%zhang%"))
                .collectList()
                .as(StepVerifier::create)
                .assertNext(list -> {
                    Assertions.assertEquals(1, list.size(), "应该找到1个用户");
                    Assertions.assertEquals("zhangsan", list.get(0).getUsername());
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("测试 contains 包含查询")
    void testContainsQuery() {
        userRepository.findByFilters(FilterItem.contains("email", "example"))
                .collectList()
                .as(StepVerifier::create)
                .assertNext(list -> {
                    Assertions.assertEquals(5, list.size(), "应该有5个email包含example的用户");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("测试 startsWith 开头匹配")
    void testStartsWithQuery() {
        userRepository.findByFilters(FilterItem.startsWith("username", "z"))
                .collectList()
                .as(StepVerifier::create)
                .assertNext(list -> {
                    Assertions.assertEquals(2, list.size(), "应该有2个username以z开头的用户");
                })
                .verifyComplete();
    }

    // ==================== 条件组合测试 ====================

    @Test
    @DisplayName("测试 AND 条件组合")
    void testAndCondition() {
        userRepository.findByFilters(
                        FilterItem.eq("status", 1)
                                .and(FilterItem.gt("age", 25))
                )
                .collectList()
                .as(StepVerifier::create)
                .assertNext(list -> {
                    Assertions.assertEquals(2, list.size(), "应该有2个status=1且age>25的用户");
                    list.forEach(user -> {
                        Assertions.assertEquals(1, user.getStatus());
                        Assertions.assertTrue(user.getAge() > 25, "age应该大于25");
                    });
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("测试 OR 条件组合")
    void testOrCondition() {
        userRepository.findByFilters(
                        FilterItem.eq("username", "zhangsan")
                                .or(FilterItem.eq("username", "lisi"))
                )
                .collectList()
                .as(StepVerifier::create)
                .assertNext(list -> {
                    Assertions.assertEquals(2, list.size(), "应该找到2个用户");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("测试复杂条件组合")
    void testComplexCondition() {
        userRepository.findByFilters(
                        FilterItem.eq("status", 1)
                                .and(FilterItem.between("age", 25, 35))
                                .and(FilterItem.gte("salary", new BigDecimal("5000")))
                )
                .collectList()
                .as(StepVerifier::create)
                .assertNext(list -> {
                    Assertions.assertEquals(3, list.size(), "应该找到3个符合条件的用户");
                })
                .verifyComplete();
    }

    // ==================== 分页查询测试 ====================

    @Test
    @DisplayName("测试分页查询")
    void testPageQuery() {
        PageRequest request = PageRequest.of(1, 2);

        userRepository.findPage(request)
                .as(StepVerifier::create)
                .assertNext(page -> {
                    Assertions.assertEquals(1, page.getPage(), "页码应为1");
                    Assertions.assertEquals(2, page.getSize(), "每页大小应为2");
                    Assertions.assertEquals(5, page.getTotal(), "总数应为5");
                    Assertions.assertEquals(3, page.getTotalPages(), "总页数应为3");
                    Assertions.assertEquals(2, page.getContent().size(), "内容大小应为2");
                    Assertions.assertTrue(page.isHasNext(), "应该有下一页");
                    Assertions.assertFalse(page.isHasPrevious(), "应该没有上一页");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("测试分页查询-第二页")
    void testPageQuerySecondPage() {
        PageRequest request = PageRequest.of(2, 2);

        userRepository.findPage(request)
                .as(StepVerifier::create)
                .assertNext(page -> {
                    Assertions.assertEquals(2, page.getPage(), "页码应为2");
                    Assertions.assertEquals(2, page.getContent().size(), "内容大小应为2");
                    Assertions.assertTrue(page.isHasNext(), "应该有下一页");
                    Assertions.assertTrue(page.isHasPrevious(), "应该有上一页");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("测试带条件的分页查询")
    void testPageQueryWithFilters() {
        PageRequest request = PageRequest.of(1, 10)
                .filter(FilterItem.eq("status", 1));

        userRepository.findPage(request)
                .as(StepVerifier::create)
                .assertNext(page -> {
                    Assertions.assertEquals(4, page.getTotal(), "总数应为4");
                    Assertions.assertEquals(4, page.getContent().size(), "内容大小应为4");
                })
                .verifyComplete();
    }

    // ==================== 排序测试 ====================

    @Test
    @DisplayName("测试升序排序")
    void testAscSort() {
        PageRequest request = PageRequest.of(1, 10)
                .sort("age", true);

        userRepository.findPage(request)
                .as(StepVerifier::create)
                .assertNext(page -> {
                    List<TestUser> content = page.getContent();
                    Assertions.assertEquals(5, content.size());
                    Assertions.assertEquals(22, content.get(0).getAge(), "第一个应该是年龄最小的");
                    Assertions.assertEquals(35, content.get(4).getAge(), "最后一个应该是年龄最大的");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("测试降序排序")
    void testDescSort() {
        PageRequest request = PageRequest.of(1, 10)
                .sort("age", false);

        userRepository.findPage(request)
                .as(StepVerifier::create)
                .assertNext(page -> {
                    List<TestUser> content = page.getContent();
                    Assertions.assertEquals(5, content.size());
                    Assertions.assertEquals(35, content.get(0).getAge(), "第一个应该是年龄最大的");
                    Assertions.assertEquals(22, content.get(4).getAge(), "最后一个应该是年龄最小的");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("测试多字段排序")
    void testMultiSort() {
        PageRequest request = PageRequest.of(1, 10)
                .sort(SortItem.desc("status"))
                .sort(SortItem.asc("age"));

        userRepository.findPage(request)
                .as(StepVerifier::create)
                .assertNext(page -> {
                    List<TestUser> content = page.getContent();
                    Assertions.assertEquals(5, content.size());
                    // status 降序，相同 status 按 age 升序
                })
                .verifyComplete();
    }

    // ==================== 单个查询测试 ====================

    @Test
    @DisplayName("测试查询单个实体")
    void testFindOne() {
        userRepository.findOneByFilters(FilterItem.eq("username", "zhangsan"))
                .as(StepVerifier::create)
                .assertNext(user -> {
                    Assertions.assertEquals("zhangsan", user.getUsername());
                    Assertions.assertEquals("zhangsan@example.com", user.getEmail());
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("测试查询单个实体-不存在")
    void testFindOneNotExists() {
        userRepository.findOneByFilters(FilterItem.eq("username", "notexist"))
                .as(StepVerifier::create)
                .verifyComplete(); // 应该返回 empty Mono
    }

    // ==================== 计数测试 ====================

    @Test
    @DisplayName("测试计数")
    void testCount() {
        userRepository.countByFilters(FilterItem.eq("status", 1))
                .as(StepVerifier::create)
                .assertNext(count -> Assertions.assertEquals(4L, count))
                .verifyComplete();
    }

    @Test
    @DisplayName("测试带条件的计数")
    void testCountWithCondition() {
        userRepository.countByFilters(
                        FilterItem.gte("salary", new BigDecimal("6000"))
                )
                .as(StepVerifier::create)
                .assertNext(count -> Assertions.assertEquals(3L, count))
                .verifyComplete();
    }

    @Test
    @DisplayName("测试存在性检查")
    void testExists() {
        userRepository.existsByFilters(FilterItem.eq("username", "zhangsan"))
                .as(StepVerifier::create)
                .assertNext(exists -> Assertions.assertTrue(exists))
                .verifyComplete();
    }

    @Test
    @DisplayName("测试不存在性检查")
    void testNotExists() {
        userRepository.existsByFilters(FilterItem.eq("username", "notexist"))
                .as(StepVerifier::create)
                .assertNext(exists -> Assertions.assertFalse(exists))
                .verifyComplete();
    }

    // ==================== 流式查询测试 ====================

    @Test
    @DisplayName("测试流式查询")
    void testStream() {
        userRepository.streamByFilters(
                        List.of(FilterItem.eq("status", 1)),
                        SortItem.asc("id")
                )
                .collectList()
                .as(StepVerifier::create)
                .assertNext(list -> Assertions.assertEquals(4, list.size()))
                .verifyComplete();
    }

    // ==================== 更新测试 ====================

    @Test
    @DisplayName("测试条件更新")
    void testUpdateByFilters() {
        TestUser update = new TestUser();
        update.setStatus(2);

        userRepository.updateByFilters(update, FilterItem.eq("username", "test_user"))
                .then(userRepository.findOneByFilters(FilterItem.eq("username", "test_user")))
                .as(StepVerifier::create)
                .assertNext(user -> {
                    Assertions.assertEquals(2, user.getStatus(), "status应该被更新为2");
                })
                .verifyComplete();
    }

    // ==================== 删除测试 ====================

    @Test
    @DisplayName("测试软删除")
    void testSoftDelete() {
        userRepository.deleteByFilters(FilterItem.eq("username", "test_user"))
                .then(userRepository.countByFilters(FilterItem.eq("username", "test_user")))
                .as(StepVerifier::create)
                .assertNext(count -> {
                    // 软删除后，通过正常查询应该查不到
                    Assertions.assertEquals(0L, count);
                })
                .verifyComplete();
    }
}
