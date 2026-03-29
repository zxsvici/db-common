package com.jlhz.ug.dbcommon.entity;

import com.jlhz.ug.dbcommon.annotation.FilterField;
import com.jlhz.ug.dbcommon.annotation.Filterable;
import com.jlhz.ug.dbcommon.core.FilterType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 测试用户实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("test_users")
@Filterable(
    allowFields = {"id", "username", "email", "status", "age", "salary", "departmentId", "createTime"},
    denyFields = {"password", "secretKey"},
    defaultSortField = "createTime",
    defaultSortDesc = true,
    maxPageSize = 100,
    softDelete = true,
    softDeleteField = "deleted"
)
public class TestUser {

    @Id
    private Long id;

    @FilterField(operators = {FilterType.EQ, FilterType.LIKE, FilterType.IN})
    private String username;

    @FilterField(operators = {FilterType.EQ, FilterType.LIKE})
    private String email;

    @FilterField
    private String password;

    @FilterField(operators = {FilterType.EQ, FilterType.IN, FilterType.NIN})
    private Integer status;

    @FilterField(operators = {FilterType.EQ, FilterType.GT, FilterType.GTE, FilterType.LT, FilterType.LTE, FilterType.BETWEEN})
    private Integer age;

    @FilterField(operators = {FilterType.EQ, FilterType.GT, FilterType.LT, FilterType.BETWEEN})
    private BigDecimal salary;

    @FilterField(operators = {FilterType.EQ, FilterType.IN})
    private Long departmentId;

    private LocalDateTime createTime;

    private Boolean deleted;
}
