package com.torin.manager.jpa.common;

import com.torin.manager.event.UiEvent;

import reactor.core.publisher.Flux;

public interface UiEventPublisher {

    void publish(UiEvent event);

    Flux<UiEvent> events();
}
