package com.torin.redis.autoconfigure;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Import;

import com.torin.redis.config.RedisConfig;

@AutoConfiguration
@Import(RedisConfig.class)
public class RedisAutoConfiguration {
    
}
