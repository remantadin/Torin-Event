package com.torin.writer.kafka.port;

import reactor.core.publisher.Mono;

public interface KafkaSendPort {
    Mono<Void> send(String topic, String key, String payload);
}
