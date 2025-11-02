package org.reynolds.uniaffordables.modules.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager();

        // Configure cache with limits
        cacheManager.setCaffeine(Caffeine.newBuilder()
                .maximumSize(500)                              // Max 500 entries
                .expireAfterWrite(10, TimeUnit.MINUTES)        // Expire after 10 min
                .expireAfterAccess(5, TimeUnit.MINUTES)        // Expire if not accessed
                .recordStats());                                // Enable monitoring

        return cacheManager;
    }
}