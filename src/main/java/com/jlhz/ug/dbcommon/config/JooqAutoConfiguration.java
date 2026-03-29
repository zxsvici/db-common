package com.jlhz.ug.dbcommon.config;

import io.r2dbc.spi.ConnectionFactory;
import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.r2dbc.core.DatabaseClient;

/**
 * jOOQ 自动配置
 */
@Configuration
@ConditionalOnClass({DSLContext.class, ConnectionFactory.class})
public class JooqAutoConfiguration {

    /**
     * 创建 DSLContext
     * 注意：jOOQ R2DBC 需要通过 DatabaseClient 获取连接
     */
    @Bean
    @ConditionalOnMissingBean(DSLContext.class)
    public DSLContext dslContext(DatabaseClient databaseClient) {
        // 默认使用标准 SQL 方言
        // 实际项目中可以根据数据库类型配置不同方言
        return DSL.using(SQLDialect.DEFAULT);
    }
}
