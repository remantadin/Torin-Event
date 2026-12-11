package com.torin.writer.kafka.service;

import java.time.Instant;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Service;

import com.torin.writer.config.InstanceProperties;
import com.torin.writer.dto.LogEntryDto;
import com.torin.writer.dto.LogLevel;
import com.torin.writer.kafka.config.KafkaToDbProperties;
import com.torin.writer.kafka.port.KafkaSendPort;

import tools.jackson.databind.json.JsonMapper;

@Service
@EnableConfigurationProperties({ KafkaToDbProperties.class, InstanceProperties.class })
public class SendLogService {

    private final KafkaSendPort kafkaSendPort;
    private final JsonMapper jsonMapper;
    private final KafkaToDbProperties kafkaToDbProperties;
    private final InstanceProperties instanceProperties;

    public SendLogService(KafkaSendPort kafkaSendPort, KafkaToDbProperties kafkaToDbProperties,
            JsonMapper jsonMapper, InstanceProperties instanceProperties) {
        this.kafkaSendPort = kafkaSendPort;
        this.kafkaToDbProperties = kafkaToDbProperties;
        this.jsonMapper = jsonMapper;
        this.instanceProperties = instanceProperties;
    }

    public void send(String message, LogLevel level) {
        kafkaSendPort.send(kafkaToDbProperties.getTopicForLogs(), kafkaToDbProperties.getKeyForLogs(),
                jsonMapper.writeValueAsString(
                        LogEntryDto.create(
                                kafkaToDbProperties.getKeyForLogs(),
                                instanceProperties.getId(),
                                message,
                                level.toString(),
                                Instant.now())));
    }
}
