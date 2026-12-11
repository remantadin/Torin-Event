package com.torin.manager.kafka.service;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.stereotype.Service;

import com.torin.manager.dto.LogEntryDto;
import com.torin.manager.dto.LogLevel;
import com.torin.manager.dto.LogStatusReceive;
import com.torin.manager.elasticsearch.service.LogHandlerService;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;
import tools.jackson.databind.json.JsonMapper;

@Service
public class ReactiveLogService {

    private final Sinks.Many<ConsumerRecord<String, String>> sink = Sinks.many().multicast().directBestEffort();
    private final Flux<ConsumerRecord<String, String>> flux = sink.asFlux();
    private final JsonMapper jsonMapper;
    private final LogHandlerService logHandlerService;

    public ReactiveLogService(JsonMapper jsonMapper, LogHandlerService logHandlerService) {
        this.jsonMapper = jsonMapper;
        this.logHandlerService = logHandlerService;
    }

    public void emit(ConsumerRecord<String, String> record) {
        sink.tryEmitNext(record);
    }

    public Flux<LogEntryDto> streamLogs(String handlerId, String filter) {
        LogLevel minLevel = LogLevel.from(filter);
        boolean applyHandlerFilter = handlerId != null;
        Flux<LogEntryDto> lastLogs = logHandlerService.getLastLogs(applyHandlerFilter, handlerId, minLevel, 50)
                .map(log -> {
                    log.setMode(LogStatusReceive.OLD_MESSAGE.status());
                    return log;
                })
                .concatWith(Flux.just(new LogEntryDto()).map(log -> {
                    log.setMode(LogStatusReceive.OLD_MESSAGE_OFF.status());
                    return log;
                }));

        return Flux.concat(lastLogs, flux
                .filter(log -> !applyHandlerFilter || handlerId.equals(log.key()))
                .concatMap(record -> Mono
                        .fromCallable(() -> jsonMapper.readValue(record.value(), LogEntryDto.class))
                        .onErrorResume(e -> {
                            System.err.println("Deserialization error: " + record.value());
                            return Mono.empty();
                        }))
                .filter(log -> LogLevel.from(log.level).priority() >= minLevel.priority())
                .map(log -> {
                    log.setMode(LogStatusReceive.NEW_MESSAGE.status());
                    return log;
                }).doOnCancel(() -> System.out.println("Stream closed for handlerId " + handlerId)));
    }
}