package com.torin.redis.adapter;

import java.time.Duration;

import org.springframework.data.redis.core.ReactiveStringRedisTemplate;

import com.torin.redis.port.RedisTemplatePort;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public class RedisTemplateAdapter implements RedisTemplatePort {

    private final ReactiveStringRedisTemplate redis;

    public RedisTemplateAdapter(ReactiveStringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public Mono<Boolean> set(String key, String value, Duration timeout) {
        return redis.opsForValue().set(key, value, timeout);
    }

    @Override
    public Mono<String> get(String key) {
        return redis.opsForValue().get(key);
    }

    @Override
    public Flux<String> getList(String key) {
        return redis.opsForList().range(key, 0, -1);
    }

    @Override
    public Mono<Long> righPush(String key, String value) {
        return redis.opsForList().rightPush(key, value);
    }

    @Override
    public Mono<Boolean> expire(String key, Duration ttl) {
        return redis.expire(key, ttl);
    }
}
