package com.torin.manager.elasticsearch.adapter;

import java.util.Collections;

import org.springframework.data.domain.*;

import com.torin.manager.dto.LogEntryDto;
import com.torin.manager.dto.LogLevel;
import com.torin.manager.elasticsearch.port.LogHandlerPort;
import com.torin.manager.elasticsearch.repository.LogHandlerRepository;

import reactor.core.publisher.Flux;

public class LogHandlerAdapter implements LogHandlerPort {
        private final LogHandlerRepository repository;

        public LogHandlerAdapter(LogHandlerRepository repository) {
                this.repository = repository;
        }

        @Override
        public Flux<LogEntryDto> getLastLogs(boolean applyHandlerFilter, String handlerId, LogLevel minLevel,
                        int size) {
                Pageable pageable = PageRequest.of(0, size);
                if (applyHandlerFilter) {
                        return repository
                                        .findByHandlerIdAndLevelInOrderByTimestampDesc(handlerId, minLevel.esLevels(),
                                                        pageable)
                                        .collectList()
                                        .flatMapMany(list -> {
                                                Collections.reverse(list);
                                                return Flux.fromIterable(
                                                                list.stream()
                                                                                .map(log -> LogEntryDto.create(
                                                                                                log.getHandlerId(),
                                                                                                log.getInstanceId(),
                                                                                                log.getMessage(),
                                                                                                log.getLevel(),
                                                                                                log.getTimestamp()))
                                                                                .toList());
                                        });
                } else {
                        return repository.findByLevelInOrderByTimestampDesc(minLevel.esLevels(), pageable)
                                        .collectList()
                                        .flatMapMany(list -> {
                                                Collections.reverse(list);
                                                return Flux.fromIterable(
                                                                list.stream()
                                                                                .map(log -> LogEntryDto.create(
                                                                                                log.getHandlerId(),
                                                                                                log.getInstanceId(),
                                                                                                log.getMessage(),
                                                                                                log.getLevel(),
                                                                                                log.getTimestamp()))
                                                                                .toList());
                                        });
                }
        }
}
