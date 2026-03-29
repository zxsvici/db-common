package com.jlhz.ug.dbcommon.metadata;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * 实体元数据缓存
 */
@Component
public class EntityMetadataCache {

    private final LoadingCache<Class<?>, EntityMetadata> metadataCache;

    public EntityMetadataCache() {
        this.metadataCache = Caffeine.newBuilder()
                .maximumSize(1000)
                .expireAfterWrite(Duration.ofHours(1))
                .build(EntityMetadata::new);
    }

    public EntityMetadata getMetadata(Class<?> entityClass) {
        return metadataCache.get(entityClass);
    }

    public void invalidate(Class<?> entityClass) {
        metadataCache.invalidate(entityClass);
    }

    public void invalidateAll() {
        metadataCache.invalidateAll();
    }
}
