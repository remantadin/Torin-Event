package com.torin.writer.kafka.service;

import org.springframework.stereotype.Service;

import com.torin.writer.event.EventDto;
import com.torin.writer.event.EventType;
import com.torin.writer.kafka.port.KafkaSendPort;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Service
public class KafkaSendEvent {
    private final KafkaSendPort kafkaSendPort;
    private final JsonMapper jsonMapper;

    public KafkaSendEvent(KafkaSendPort kafkaSendPort, JsonMapper jsonMapper) {
        this.kafkaSendPort = kafkaSendPort;
        this.jsonMapper = jsonMapper;
    }

    public void send(String topic, String key, EventType type, Object event) {
        JsonNode payload = jsonMapper.valueToTree(event);

        EventDto eventDto = new EventDto(type, payload);
        kafkaSendPort.send(topic, key, jsonMapper.writeValueAsString(eventDto));
    }

}
