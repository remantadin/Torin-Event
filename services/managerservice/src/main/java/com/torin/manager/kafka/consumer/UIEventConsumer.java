package com.torin.manager.kafka.consumer;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import com.torin.manager.dto.EventType;
import com.torin.manager.event.UiEvent;
import com.torin.manager.jpa.common.UiEventPublisher;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Component
@ConditionalOnProperty(name = "kafka.enabled", havingValue = "true", matchIfMissing = true)
public class UIEventConsumer {
    private final UiEventPublisher uiEventPublisher;
    private final JsonMapper jsonMapper;

    public UIEventConsumer(UiEventPublisher uiEventPublisher, JsonMapper jsonMapper) {
        this.uiEventPublisher = uiEventPublisher;
        this.jsonMapper = jsonMapper;
    }

    @KafkaListener(topics = "${kafka.ui.events.topic.name}", groupId = "${kafka.ui.events.group}")
    public void consume(String payload, @Header("type") String type) {

        JsonNode data = jsonMapper.readTree(payload);
        EventType eventType = EventType.from(type);
        uiEventPublisher.publish(new UiEvent(eventType, data));
    }
}
