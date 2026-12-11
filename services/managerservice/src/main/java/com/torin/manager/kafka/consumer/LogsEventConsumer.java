package com.torin.manager.kafka.consumer;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.torin.manager.kafka.service.ReactiveLogService;

@Component
@ConditionalOnProperty(name = "kafka.enabled", havingValue = "true", matchIfMissing = true)
public class LogsEventConsumer {

    private final ReactiveLogService reactiveLogService;

    public LogsEventConsumer(ReactiveLogService reactiveLogService) {
        this.reactiveLogService = reactiveLogService;
    }

    @KafkaListener(topics = "${kafka.logs.events.topic.name}", 
            groupId = "${kafka.logs.events.group}", 
            concurrency = "${kafka.logs.events.concurrency}")
    public void listen(ConsumerRecord<String, String> record) {
        reactiveLogService.emit(record);
    }
}
