package com.torin.manager.kafka.adapter;

import com.torin.manager.kafka.port.KafkaSendPort;

import reactor.core.publisher.Mono;

public class NoOpKafkaSendAdapter implements KafkaSendPort {
    @Override
    public Mono<Void> send(String topic, String key, String payload) {
        return Mono.empty();
    }
}
