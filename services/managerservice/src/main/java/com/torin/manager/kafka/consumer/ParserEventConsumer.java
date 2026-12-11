package com.torin.manager.kafka.consumer;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.torin.manager.service.EventService;

@Component
@ConditionalOnProperty(name = "kafka.enabled", havingValue = "true", matchIfMissing = true)
public class ParserEventConsumer {

    private final EventService eventService;

    public ParserEventConsumer(EventService eventService) {
        this.eventService = eventService;
    }

    @KafkaListener(topics = "${kafka.events.topic.name}", groupId = "${kafka.events.group}")
    public void consume(String message) {
        eventService.handle(message);
    }
}
