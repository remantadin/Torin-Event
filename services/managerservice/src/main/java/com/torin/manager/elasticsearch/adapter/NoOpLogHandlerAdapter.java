package com.torin.manager.elasticsearch.adapter;


import com.torin.manager.dto.LogEntryDto;
import com.torin.manager.dto.LogLevel;
import com.torin.manager.elasticsearch.port.LogHandlerPort;

import reactor.core.publisher.Flux;

public class NoOpLogHandlerAdapter implements LogHandlerPort {
    @Override
    public Flux<LogEntryDto> getLastLogs(boolean applyHandlerFilter, String handlerId,
            LogLevel minLevel, int size) {
        return Flux.empty();
    }
}
