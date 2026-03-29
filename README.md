# DB Common 模块

基于响应式编程的通用过滤器查询模块，支持 R2DBC（MySQL/PostgreSQL）和 Reactive MongoDB。

## 特性

- ✅ 响应式编程（Project Reactor）
- ✅ 支持 R2DBC 和 MongoDB
- ✅ 类型安全的 Filter API
- ✅ 字段权限控制（@Filterable/@FilterField）
- ✅ 查询复杂度限制
- ✅ 软删除自动处理
- ✅ 灵活的 AND/OR 嵌套查询
- ✅ 分页与排序支持

## 快速开始

### 1. 添加依赖

```xml
<dependency>
    <groupId>com.jlhz.ug</groupId>
    <artifactId>db-common</artifactId>
    <version>dev-1.2.1</version>
</dependency>
```

### 2. 实体类添加注解

```java
@Data
@Table("users")
@Filterable(
    allowFields = {"name", "email", "status", "createTime"},
    denyFields = {"password", "secretKey"},
    softDelete = true,
    softDeleteField = "deleted"
)
public class User {
    @Id
    private Long id;

    @FilterField(operators = {FilterType.EQ, FilterType.LIKE})
    private String name;

    @FilterField(operators = {FilterType.EQ, FilterType.IN})
    private String email;

    @FilterField
    private Integer status;

    private LocalDateTime createTime;
    private Boolean deleted;
}
```

### 3. 创建 Repository

```java
@Repository
public class UserRepository extends R2dbcFilterRepositoryImpl<User, Long> {
    public UserRepository() {
        super(User.class);
    }
}
```

### 4. 使用示例

```java
@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    // 简单查询
    public Flux<User> findActiveUsers() {
        return userRepository.findByFilters(
            FilterItem.eq("status", 1)
        );
    }

    // 复杂查询
    public Flux<User> findByNameOrEmail(String keyword) {
        return userRepository.findByFilters(
            FilterItem.like("name", keyword)
                .or(FilterItem.like("email", keyword))
        );
    }

    // 范围查询
    public Flux<User> findByCreateTimeRange(LocalDateTime start, LocalDateTime end) {
        return userRepository.findByFilters(
            FilterItem.between("createTime", start, end)
        );
    }

    // 分页查询
    public Mono<PageResult<User>> findPage(int page, int size, String keyword) {
        PageRequest request = PageRequest.of(page, size)
            .filter(FilterItem.contains("name", keyword))
            .sort("createTime", false);
        return userRepository.findPage(request);
    }
}
```

## API 参考

### FilterItem 工厂方法

```java
// 比较操作
FilterItem.eq("field", value);           // 等于
FilterItem.ne("field", value);           // 不等于
FilterItem.gt("field", value);           // 大于
FilterItem.gte("field", value);          // 大于等于
FilterItem.lt("field", value);           // 小于
FilterItem.lte("field", value);          // 小于等于

// 范围操作
FilterItem.between("field", start, end); // 范围

// 集合操作
FilterItem.in("field", v1, v2, v3);      // IN
FilterItem.nin("field", v1, v2);         // NOT IN

// 模糊查询
FilterItem.like("field", "%pattern%");   // LIKE
FilterItem.contains("field", "keyword"); // 包含
FilterItem.startsWith("field", "prefix");// 开头匹配
FilterItem.endsWith("field", "suffix");  // 结尾匹配

// 空值判断
FilterItem.isNull("field");              // IS NULL
FilterItem.isNotNull("field");           // IS NOT NULL
```

### 条件组合

```java
// AND 组合
FilterItem.eq("status", 1)
    .and(FilterItem.gte("age", 18));

// OR 组合
FilterItem.eq("status", 1)
    .or(FilterItem.eq("status", 2));

// 复杂嵌套
FilterItem.from(
    FilterItem.eq("type", "A")
        .and(FilterItem.gt("score", 80))
).or(
    FilterItem.eq("type", "B")
        .and(FilterItem.gt("score", 60))
);
```

### JSON 格式

前端传递的 filters 参数格式：

```json
[
  {
    "field": "status",
    "operator": "EQ",
    "values": [1],
    "logicType": "AND"
  },
  {
    "field": "createTime",
    "operator": "BETWEEN",
    "values": ["2024-01-01", "2024-12-31"],
    "logicType": "AND"
  },
  {
    "field": "name",
    "operator": "LIKE",
    "values": ["%test%"],
    "logicType": "OR",
    "grouped": true
  }
]
```

## 配置

### application.yml

```yaml
spring:
  r2dbc:
    url: r2dbc:mysql://localhost:3306/mydb
    username: root
    password: password
  data:
    mongodb:
      uri: mongodb://localhost:27017/mydb
```

## 注意事项

1. **字段权限**：使用 `@Filterable` 控制可查询字段
2. **性能限制**：默认限制 OR 条件最多 10 个，LIKE 条件最多 5 个
3. **软删除**：启用后自动添加 `deleted = false` 条件
4. **类型安全**：建议在 `@FilterField` 中指定支持的 `operators`

## License

MIT
