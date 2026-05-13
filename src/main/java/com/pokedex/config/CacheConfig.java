package com.pokedex.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Configuration
public class CacheConfig {

    @Value("${cache.ttl-minutes:30}")
    private int ttlMinutes;

    @Value("${cache.max-size:500}")
    private int maxSize;

    /**
     * Caffeine cache with:
     * - TTL (time-to-live): entries expire after configured minutes
     * - Max size: LRU eviction when limit is reached
     * - Stats recording for observability
     */
    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager("pokemon", "pokemonList", "pokemonSpecies");
        manager.setCaffeine(
            Caffeine.newBuilder()
                .expireAfterWrite(ttlMinutes, TimeUnit.MINUTES)
                .maximumSize(maxSize)
                .recordStats()
        );
        return manager;
    }
}
