package com.torin.manager.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.torin.manager.dto.LogEntryDto;
import com.torin.manager.event.UiEvent;
import com.torin.manager.jpa.common.UiEventPublisher;
import com.torin.manager.kafka.service.ReactiveLogService;

import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/v1/events")
public class SseController {

        private final UiEventPublisher uiEventPublisher;
        private final ReactiveLogService reactiveLogService;

        public SseController(UiEventPublisher uiEventPublisher, ReactiveLogService reactiveLogService) {
                this.uiEventPublisher = uiEventPublisher;
                this.reactiveLogService = reactiveLogService;
        }

        @GetMapping(value = "/management", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
        public Flux<UiEvent> stream() {
                return uiEventPublisher.events();
        }

        @GetMapping(value = "/logs", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
        public Flux<LogEntryDto> streamLogs(@RequestParam(required = false) String filter,
                        @RequestParam(required = false) String handlerId) {
                return reactiveLogService.streamLogs(handlerId, filter);
        }
}
