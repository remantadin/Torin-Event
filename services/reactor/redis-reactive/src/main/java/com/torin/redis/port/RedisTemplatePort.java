package com.torin.redis.port;

import java.time.Duration;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface RedisTemplatePort {
    Mono<Boolean> set(String key, String value, Duration timeout);

    Mono<String> get(String key);
    
    Flux<String> getList(String key);

    Mono<Long> righPush(String key, String value);

    Mono<Boolean> expire(String key, Duration ttl);
}
