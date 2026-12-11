package com.torin.writer.kafka.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.torin.writer.config.InstanceProperties;
import com.torin.writer.event.EventType;
import com.torin.writer.event.WriterHeartbeatEvent;
import com.torin.writer.kafka.config.KafkaToDbProperties;

@Component
@EnableConfigurationProperties({ KafkaToDbProperties.class, InstanceProperties.class})
public class HeartbeatService {
    private final KafkaToDbProperties kafkaToDbProperties;
    private final KafkaSendEvent kafkaSendEvent;
    private final InstanceProperties instanceProperties;

    public HeartbeatService(KafkaToDbProperties kafkaToDbProperties,
            KafkaSendEvent kafkaSendEvent, InstanceProperties instanceProperties) {
        this.instanceProperties = instanceProperties;
        this.kafkaToDbProperties = kafkaToDbProperties;
        this.kafkaSendEvent = kafkaSendEvent;
    }

    @Scheduled(fixedDelay = 5_000)
    public void sendHeartbeat() {
        kafkaSendEvent.send(kafkaToDbProperties.getTopicForEvents(), instanceProperties.getId(),
                EventType.HEARTBEAT_WRITER,
                new WriterHeartbeatEvent(UUID.randomUUID(), instanceProperties.getId(), Instant.now()));
    }
}
