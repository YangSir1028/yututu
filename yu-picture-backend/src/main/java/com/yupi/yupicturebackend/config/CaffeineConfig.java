package com.yupi.yupicturebackend.config;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * 构造一个本地缓存的实例
 */
@Configuration
public class CaffeineConfig {

    /**
     * 提供一个Bean
     * @return
     */
    @Bean
    public Cache<String, String> localCache() {
        return Caffeine.newBuilder()
                .initialCapacity(1024)
                .maximumSize(10_000L)
                .expireAfterWrite(Duration.ofMinutes(5))
                .build();
    }
}


