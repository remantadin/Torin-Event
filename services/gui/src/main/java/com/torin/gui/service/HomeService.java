package com.torin.gui.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.torin.gui.dto.HandlerViewDto;
import com.torin.gui.dto.WriterDto;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class HomeService {
    @Value("${api.manager.url}")
    private String apiUrl;

    private final WebClient client;

    public HomeService(WebClient client) {
        this.client = client;
    }

    public Mono<HandlerViewDto[]> getHandlersAndUpdateCache() {
        return client.get()
                .uri(String.format("%s/api/v1/handlers/all-with-routing", apiUrl))
                .retrieve()
                .bodyToMono(HandlerViewDto[].class);
    }

    public Flux<WriterDto> getWriterOnline() {
        return client.get()
                .uri(String.format("%s/api/v1/writer/online", apiUrl))
                .retrieve()
                .bodyToFlux(WriterDto.class);
    }

    public Mono<Long> getWorkerOnline() {
        return client.get()
                .uri(String.format("%s/api/v1/worker/online", apiUrl))
                .retrieve()
                .bodyToMono(Long.class);
    }
}
