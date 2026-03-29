package com.jlhz.ug.dbcommon.repository;

import com.jlhz.ug.dbcommon.entity.TestUser;
import com.jlhz.ug.dbcommon.r2dbc.R2dbcFilterRepositoryImpl;
import org.springframework.stereotype.Repository;

/**
 * 测试用户 Repository
 */
@Repository
public class TestUserRepository extends R2dbcFilterRepositoryImpl<TestUser, Long> {

    public TestUserRepository() {
        super(TestUser.class);
    }
}
