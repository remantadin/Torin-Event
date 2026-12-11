package com.torin.gui.controller;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

import com.torin.gui.dto.LogEntryDto;
import com.torin.gui.dto.UiEvent;

import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/v1/events")
public class EventStreamController {

        @Autowired
        private WebClient client;

        private static final Logger log = LoggerFactory.getLogger(EventStreamController.class);

        @GetMapping(value = "/management", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
        public Flux<UiEvent> streamEvents() {

                return client.get()
                                .uri("/api/v1/events/management")
                                .retrieve()
                                .bodyToFlux(UiEvent.class)
                                .doOnSubscribe(s -> log.info("GUI -> DB SSE SUBSCRIBED"));
        }

        @GetMapping(value = "/logs", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
        public Flux<LogEntryDto> streamLogs(@RequestParam(required = false) String filter,
                        @RequestParam(required = false) String handlerId) {
                return client.get()
                                .uri(uriBuilder -> uriBuilder
                                                .path("/api/v1/events/logs")
                                                .queryParamIfPresent("handlerId", Optional.ofNullable(handlerId))
                                                .queryParamIfPresent("filter", Optional.ofNullable(filter))
                                                .build())
                                .accept(MediaType.TEXT_EVENT_STREAM)
                                .retrieve()
                                .bodyToFlux(LogEntryDto.class)
                                .doOnSubscribe(s -> log.info("GUI -> DB SSE SUBSCRIBED"))
                                .doOnError(e -> log.error("GUI -> DB SSE ERROR", e));
        }
}
