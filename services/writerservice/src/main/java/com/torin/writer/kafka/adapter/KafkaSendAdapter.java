package com.torin.writer.kafka.adapter;

import org.springframework.kafka.core.KafkaTemplate;

import com.torin.writer.kafka.port.KafkaSendPort;

import reactor.core.publisher.Mono;

public class KafkaSendAdapter implements KafkaSendPort {
    private final KafkaTemplate<String, String> kafkaTemplate;

    public KafkaSendAdapter(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public Mono<Void> send(String topic, String key, String payload) {
        return Mono.fromFuture(kafkaTemplate.send(topic, key, payload)).then();
    }
}
