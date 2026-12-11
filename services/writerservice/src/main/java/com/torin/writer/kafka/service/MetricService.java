package com.torin.writer.kafka.service;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.torin.writer.config.InstanceProperties;
import com.torin.writer.event.EventType;
import com.torin.writer.kafka.config.KafkaToDbProperties;

@Component
@EnableConfigurationProperties({ KafkaToDbProperties.class, InstanceProperties.class })
public class MetricService {
    private final KafkaToDbProperties kafkaToDbProperties;
    private final InstanceProperties instanceProperties;
    private final WriterTotalService writerTotalService;
    private final KafkaSendEvent kafkaSendEvent;

    public MetricService(KafkaToDbProperties kafkaToDbProperties, InstanceProperties instanceProperties,
            WriterTotalService writerTotalService, KafkaSendEvent kafkaSendEvent) {
        this.instanceProperties = instanceProperties;
        this.writerTotalService = writerTotalService;
        this.kafkaToDbProperties = kafkaToDbProperties;
        this.kafkaSendEvent = kafkaSendEvent;
    }

    @Scheduled(fixedDelay = 1500)
    public void sendMetric() {
        var metric = writerTotalService.create(instanceProperties.getId());
        kafkaSendEvent.send(kafkaToDbProperties.getTopicForEvents(), metric.writerId(), EventType.METRIC_WRITER,
                metric);
    }
}
