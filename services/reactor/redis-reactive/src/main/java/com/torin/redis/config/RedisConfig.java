package com.torin.redis.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;

import com.torin.redis.adapter.NoopRedisTemplateAdapter;
import com.torin.redis.adapter.RedisTemplateAdapter;
import com.torin.redis.port.RedisTemplatePort;
import com.torin.redis.service.CacheService;

import tools.jackson.databind.json.JsonMapper;

@Configuration 
public class RedisConfig {
    @Bean
    @ConditionalOnProperty(name = "redis.enabled", havingValue = "true", matchIfMissing = true)
    public RedisTemplatePort redisTemplateAdapter(ReactiveStringRedisTemplate redisTemplate) {
        return new RedisTemplateAdapter(redisTemplate);
    }
    
    @Bean
    @ConditionalOnMissingBean(RedisTemplatePort.class)
    public RedisTemplatePort noopRedisTemplateAdapter() {
        return new NoopRedisTemplateAdapter();
    }


    @Bean 
    public CacheService cacheService(RedisTemplatePort redis, JsonMapper jsonMapper) {
        return new CacheService(redis, jsonMapper);
    }
}
