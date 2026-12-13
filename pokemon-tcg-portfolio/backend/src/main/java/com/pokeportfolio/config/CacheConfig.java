package com.pokeportfolio.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import java.time.Duration;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.*;

@Configuration
public class CacheConfig {
  @Bean
  CacheManager cacheManager() {
    CaffeineCacheManager manager = new CaffeineCacheManager();
    manager.registerCustomCache("sales", Caffeine.newBuilder().expireAfterWrite(Duration.ofMinutes(5)).maximumSize(1000).build());
    manager.registerCustomCache("catalog", Caffeine.newBuilder().expireAfterWrite(Duration.ofHours(1)).maximumSize(1000).build());
    return manager;
  }
}
