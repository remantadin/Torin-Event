package com.torin.writer.kafka.service;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.kafka.listener.MessageListenerContainer;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

import com.torin.writer.dto.KafkaObjectDto;
import com.torin.writer.dto.LogLevel;
import com.torin.writer.kafka.batch.buffer.BatchBuffer;
import com.torin.writer.kafka.batch.buffer.BatchBufferRegistry;
import com.torin.writer.model.ProcessResult;
import com.torin.writer.model.StatisticByTopic;

import jakarta.annotation.PreDestroy;
import tools.jackson.databind.ObjectReader;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.type.CollectionType;

import java.sql.SQLException;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class KafkaToDbService {
    private final KafkaListenerEndpointRegistry registry;
    private AtomicBoolean atomicBoolean = new AtomicBoolean(false);
    private final BatchBufferRegistry batchBufferRegistry;
    private final ObjectReader kafkaObjectReader;
    private final JsonMapper jsonMapper;
    private final SendLogService sendLogService;
    private final WriterTotalService writerTotalService;

    public KafkaToDbService(
            KafkaListenerEndpointRegistry registry,
            JsonMapper jsonMapper,
            BatchBufferRegistry batchBufferRegistry,
            SendLogService sendLogService,
            WriterTotalService writerTotalService) {

        this.registry = registry;
        this.batchBufferRegistry = batchBufferRegistry;
        this.sendLogService = sendLogService;
        this.writerTotalService = writerTotalService;

        this.kafkaObjectReader = jsonMapper.readerFor(KafkaObjectDto.class);
        this.jsonMapper = jsonMapper;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void start() {
        startListeners();
    }

    @PreDestroy
    public void stop() {
        stopListeners();
    }

    private void stopListeners() {
        if (!atomicBoolean.get()) {
            return;
        }
        atomicBoolean.set(false);
        registry.getListenerContainersMatching(id -> id.startsWith("kafkaToDb"))
                .forEach(MessageListenerContainer::stop);
        batchBufferRegistry.clearAll();

        writerTotalService.clean();
        sendLogService.send("Слушатели остановлены", LogLevel.INFO);
    }

    private void startListeners() {
        if (atomicBoolean.get()) {
            return;
        }
        atomicBoolean.set(true);
        registry.getListenerContainersMatching(id -> id.startsWith("kafkaToDb"))
                .forEach(MessageListenerContainer::start);
        sendLogService.send("Слушатели запущены", LogLevel.INFO);
    }

    public Boolean getRunning() {
        return atomicBoolean.get();
    }

    public <T> void process(List<ConsumerRecord<String, String>> records, Acknowledgment ack, Class<T> clazz)
            throws Exception {
        if (!atomicBoolean.get()) {
            return;
        }
        try {
            BatchBuffer<T> buffer = batchBufferRegistry.get(clazz);
            CollectionType type = jsonMapper.getTypeFactory()
                    .constructCollectionType(List.class, clazz);
            for (ConsumerRecord<String, String> record : records) {
                KafkaObjectDto kafkaObject = kafkaObjectReader.readValue(record.value());
                List<T> parsed = jsonMapper.readValue(kafkaObject.serializeObjects(), type);
                if (parsed != null && !parsed.isEmpty()) {

                    Instant lastUpdate = Instant.ofEpochMilli(record.timestamp());
                    Optional<ProcessResult> result = buffer.add(parsed);

                    if (result.isPresent()) {
                        ProcessResult res = result.get();
                        writerTotalService.updateStatistics(clazz, res.recordSize(), lastUpdate);
                        Optional<StatisticByTopic> stata = writerTotalService.getTotalByTopic(clazz);
                        long lastTotal = stata.isEmpty() ? 0 : stata.get().getMessages();
                        String message = res.message() + """

                                всего %s, дата последнего %s
                                """.formatted(lastTotal,
                                lastUpdate.atOffset(ZoneOffset.UTC));
                        sendLogService.send(message, LogLevel.INFO);
                    }
                }
            }
            buffer.setAcknowledgment(ack);
        } catch (SQLException se) {
            writerTotalService.incrementError(clazz);
            sendLogService.send("SQLException: " + se, LogLevel.ERROR);
            throw new SQLException();
        } catch (Exception e) {
            writerTotalService.incrementError(clazz);
            sendLogService.send("Exception: " + e, LogLevel.ERROR);
            throw new Exception();
        }
    }
}
