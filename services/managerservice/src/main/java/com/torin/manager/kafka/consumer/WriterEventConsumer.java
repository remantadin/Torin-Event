package com.torin.manager.kafka.consumer;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.torin.manager.service.EventService;

@Component
@ConditionalOnProperty(name = "kafka.enabled", havingValue = "true", matchIfMissing = true)
public class WriterEventConsumer {
    private final EventService eventService;


    public WriterEventConsumer(EventService eventService) {
        this.eventService = eventService;
    }

    @KafkaListener(topics = "${kafka.writer.events.topic.name}", groupId = "${kafka.writer.events.group}")
    public void listener(String json) {
        eventService.handle(json);
    }
}
