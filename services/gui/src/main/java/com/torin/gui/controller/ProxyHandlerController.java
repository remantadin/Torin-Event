package com.torin.gui.controller;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

import com.torin.gui.dto.HandlerViewDto;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("api/v1/handlers")
public class ProxyHandlerController {
    @Autowired
    private WebClient client;

    @GetMapping("/{id}")
    public Mono<ResponseEntity<HandlerViewDto>> getHandler(@PathVariable Long id) {
        return client.get()
                .uri(String.format("/api/v1/handlers/%s", id))
                .retrieve()
                .bodyToMono(HandlerViewDto.class).map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deleteHandler(@PathVariable Long id) {
        return client.delete()
                .uri(String.format("/api/v1/handlers/%s", id))
                .retrieve()
                .bodyToMono(Void.class).map(x -> ResponseEntity.noContent().build());
    }

    @PostMapping
    public Mono<ResponseEntity<HandlerViewDto>> postHandler(@RequestBody HandlerViewDto handlerDto) {
        return client.post()
                .uri("/api/v1/handlers")
                .bodyValue(handlerDto)
                .retrieve()
                .bodyToMono(HandlerViewDto.class).map(ResponseEntity::ok);
    }

    @PostMapping("/{id}/start")
    public Mono<ResponseEntity<UUID>> postHandlerStart(@PathVariable Long id) {
        return client.post()
                .uri(String.format("/api/v1/handlers/%s/start", id))
                .retrieve()
                .bodyToMono(UUID.class).map(ResponseEntity::ok);
    }

    @PostMapping("/{id}/stop")
    public Mono<ResponseEntity<UUID>> postHandlerStop(@PathVariable Long id) {
        return client.post()
                .uri(String.format("/api/v1/handlers/%s/stop", id))
                .retrieve()
                .bodyToMono(UUID.class).map(ResponseEntity::ok);
    }

    @PutMapping("/{id}")
    public Mono<ResponseEntity<HandlerViewDto>> putHandler(@PathVariable Long id,
            @RequestBody HandlerViewDto handlerDto) {
        if (!handlerDto.getId().equals(id)) {
            return Mono.error(new IllegalArgumentException("Id of entity and Id mismatch"));
        }
        return client.put()
                .uri(String.format("/api/v1/handlers/%s", id))
                .bodyValue(handlerDto)
                .retrieve()
                .bodyToMono(HandlerViewDto.class).map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }
}
