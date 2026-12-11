package com.torin.manager.service;

import org.springframework.stereotype.Service;

import com.torin.manager.event.UiEvent;
import com.torin.manager.jpa.common.UiEventPublisher;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

@Service
public class SseEventService implements UiEventPublisher {

    private final Sinks.Many<UiEvent> sink = Sinks.many().multicast().directBestEffort();

    public Flux<UiEvent> events() {
        return sink.asFlux();
    }

    public void publish(UiEvent event) {
        sink.tryEmitNext(event);
    }
}
