package com.torin.redis.service;

import java.time.Duration;
import java.util.function.Supplier;

import com.torin.redis.port.RedisTemplatePort;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import tools.jackson.databind.json.JsonMapper;

public class CacheService {

        private final RedisTemplatePort redis;
        private final JsonMapper jsonMapper;

        public CacheService(
                        RedisTemplatePort redis,
                        JsonMapper jsonMapper) {
                this.redis = redis;
                this.jsonMapper = jsonMapper;
        }

        public <T> Mono<T> getOrCompute(
                        String key,
                        Class<T> type,
                        Duration ttl,
                        Supplier<Mono<T>> computation) {

                return redis.get(key)
                                .flatMap(json -> deserialize(json, type))
                                .switchIfEmpty(
                                                Mono.defer(computation)
                                                                .flatMap(value -> serialize(value)
                                                                                .flatMap(json -> redis.set(key, json,
                                                                                                ttl))
                                                                                .thenReturn(value)));
        }

        public <T> Flux<T> getOrComputeFlux(
                        String key,
                        Class<T> type,
                        Duration ttl,
                        Supplier<Flux<T>> computation) {

                return redis.getList(key)
                                .flatMap(json -> deserialize(json, type))
                                .switchIfEmpty(
                                                Flux.defer(computation)
                                                                .flatMap(value -> serialize(value)
                                                                                .flatMap(json -> redis.righPush(key,
                                                                                                json))
                                                                                .thenReturn(value))
                                                                .doOnComplete(() -> redis.expire(key, ttl)));
        }

        private <T> Mono<T> deserialize(String json, Class<T> type) {
                return Mono.fromCallable(() -> jsonMapper.readValue(json, type));
        }

        private Mono<String> serialize(Object value) {
                return Mono.fromCallable(() -> jsonMapper.writeValueAsString(value));
        }
}