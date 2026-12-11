package com.torin.manager.kafka.consumer;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.torin.manager.service.EventService;

@Component
@ConditionalOnProperty(name = "kafka.enabled", havingValue = "true", matchIfMissing = true)
public class WorkerEventConsumer {

    private final EventService eventService;

    public WorkerEventConsumer(EventService eventService) {
        this.eventService = eventService;
    }

    @KafkaListener(topics = "${kafka.worker.events.topic.name}", groupId = "${kafka.worker.events.group}")
    public void onMessage(String message) {
        eventService.handle(message);
    }
}
