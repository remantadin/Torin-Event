package com.torin.gui.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

import com.torin.gui.dto.NotificationsDto;
import com.torin.gui.dto.NotificationsIdsDto;
import com.torin.gui.dto.OperationStatusDto;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("api/v1/notifications")
public class ProxyNotificationsController {
    @Autowired
    private WebClient client;

    @PutMapping
    public Mono<ResponseEntity<OperationStatusDto>> updateNotifications(
            @RequestBody NotificationsIdsDto notificationsIdsDto) {
        return client.put()
                .uri("/api/v1/notifications")
                .bodyValue(notificationsIdsDto)
                .retrieve()
                .bodyToMono(OperationStatusDto.class).map(ResponseEntity::ok);
    }

    @GetMapping
    public Flux<NotificationsDto> getNotifications() {
        return client.get()
                .uri("/api/v1/notifications")
                .retrieve()
                .bodyToFlux(NotificationsDto.class);
    }
}
