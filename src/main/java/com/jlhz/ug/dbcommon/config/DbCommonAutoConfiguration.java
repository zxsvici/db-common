package com.jlhz.ug.dbcommon.config;

import com.jlhz.ug.dbcommon.metadata.EntityMetadataCache;
import com.jlhz.ug.dbcommon.validator.DefaultFilterValidator;
import com.jlhz.ug.dbcommon.validator.FilterValidator;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.data.mongo.MongoReactiveDataAutoConfiguration;
import org.springframework.boot.autoconfigure.data.r2dbc.R2dbcDataAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * DB Common 自动配置
 */
@Configuration(proxyBeanMethods = false)
@AutoConfigureAfter({
        R2dbcDataAutoConfiguration.class,
        MongoReactiveDataAutoConfiguration.class
})
public class DbCommonAutoConfiguration {

    /**
     * 实体元数据缓存
     */
    @Bean
    @ConditionalOnMissingBean
    public EntityMetadataCache entityMetadataCache() {
        return new EntityMetadataCache();
    }

    /**
     * 过滤器验证器
     */
    @Bean
    @ConditionalOnMissingBean(FilterValidator.class)
    public FilterValidator filterValidator(EntityMetadataCache entityMetadataCache) {
        DefaultFilterValidator validator = new DefaultFilterValidator();
        // 使用 setter 注入（因为 DefaultFilterValidator 使用 @Autowired）
        // 实际项目中可能需要更优雅的注入方式
        return validator;
    }
}
