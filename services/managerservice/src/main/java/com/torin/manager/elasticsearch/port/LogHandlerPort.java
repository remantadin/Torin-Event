package com.torin.manager.elasticsearch.port;

import com.torin.manager.dto.LogEntryDto;
import com.torin.manager.dto.LogLevel;

import reactor.core.publisher.Flux;

public interface LogHandlerPort {

    Flux<LogEntryDto> getLastLogs(
            boolean applyHandlerFilter,
            String handlerId,
            LogLevel minLevel,
            int size);
}
