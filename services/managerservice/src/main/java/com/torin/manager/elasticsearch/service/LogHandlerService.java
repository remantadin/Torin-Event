package com.torin.manager.elasticsearch.service;

import org.springframework.stereotype.Service;

import com.torin.manager.dto.LogEntryDto;
import com.torin.manager.dto.LogLevel;
import com.torin.manager.elasticsearch.port.LogHandlerPort;

import reactor.core.publisher.Flux;

@Service
public class LogHandlerService {
        private final LogHandlerPort logHandlerPort;

        public LogHandlerService(LogHandlerPort logHandlerPort) {
                this.logHandlerPort = logHandlerPort;
        }

        public Flux<LogEntryDto> getLastLogs(boolean applyHandlerFilter, String handlerId, LogLevel minLevel,
                        int size) {
                return logHandlerPort.getLastLogs(applyHandlerFilter, handlerId, minLevel, size);
        }
}
