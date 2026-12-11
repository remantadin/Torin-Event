package com.torin.redis.adapter;

import java.time.Duration;

import com.torin.redis.port.RedisTemplatePort;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public class NoopRedisTemplateAdapter implements RedisTemplatePort {

    @Override
    public Mono<Boolean> set(String key, String value, Duration timeout) {
        return Mono.empty();
    }

    @Override
    public Mono<String> get(String key) {
        return Mono.empty();
    }

    @Override
    public Flux<String> getList(String key) {
        return Flux.empty();
    }

    @Override
    public Mono<Long> righPush(String key, String value) {
        return Mono.empty();
    }

    @Override
    public Mono<Boolean> expire(String key, Duration ttl) {
        return Mono.empty();
    }
    
}
