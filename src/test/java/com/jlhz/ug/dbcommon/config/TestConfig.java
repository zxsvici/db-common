package com.jlhz.ug.dbcommon.config;

import com.jlhz.ug.dbcommon.metadata.EntityMetadataCache;
import com.jlhz.ug.dbcommon.validator.DefaultFilterValidator;
import com.jlhz.ug.dbcommon.validator.FilterValidator;
import io.r2dbc.h2.H2ConnectionFactory;
import io.r2dbc.spi.ConnectionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.r2dbc.config.AbstractR2dbcConfiguration;
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories;
import org.springframework.r2dbc.connection.init.ConnectionFactoryInitializer;
import org.springframework.r2dbc.connection.init.ResourceDatabasePopulator;

/**
 * 测试配置
 */
@Configuration
@ComponentScan(basePackages = "com.jlhz.ug.dbcommon")
@EnableR2dbcRepositories(basePackages = "com.jlhz.ug.dbcommon")
public class TestConfig extends AbstractR2dbcConfiguration {

    @Override
    public ConnectionFactory connectionFactory() {
        return H2ConnectionFactory.inMemory("testdb");
    }

    @Bean
    public ConnectionFactoryInitializer initializer(ConnectionFactory connectionFactory) {
        ConnectionFactoryInitializer initializer = new ConnectionFactoryInitializer();
        initializer.setConnectionFactory(connectionFactory);

        ResourceDatabasePopulator populator = new ResourceDatabasePopulator(
                new ClassPathResource("schema.sql")
        );
        initializer.setDatabasePopulator(populator);

        return initializer;
    }

    @Bean
    public EntityMetadataCache entityMetadataCache() {
        return new EntityMetadataCache();
    }

    @Bean
    public FilterValidator filterValidator(EntityMetadataCache cache) {
        DefaultFilterValidator validator = new DefaultFilterValidator();
        // 使用反射注入 metadataCache
        try {
            java.lang.reflect.Field field = DefaultFilterValidator.class.getDeclaredField("metadataCache");
            field.setAccessible(true);
            field.set(validator, cache);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return validator;
    }
}
