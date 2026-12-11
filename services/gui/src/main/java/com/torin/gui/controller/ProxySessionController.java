package com.torin.gui.controller;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

import com.torin.gui.dto.InputSessionModalDto;
import com.torin.gui.dto.OperationSessionDTO;
import com.torin.gui.dto.SessionDTO;
import com.torin.gui.dto.StartSessionModalDto;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("api/v1/sessions")
public class ProxySessionController {
        @Autowired
        private WebClient client;

        @PostMapping("/start")
        public Mono<ResponseEntity<UUID>> postSessionStart(@ModelAttribute StartSessionModalDto startSessionModalDto) {
                return client.post()
                                .uri("/api/v1/sessions/start")
                                .bodyValue(startSessionModalDto)
                                .retrieve()
                                .bodyToMono(UUID.class)
                                .map(ResponseEntity::ok);
        }

        @PostMapping("/response")
        public Mono<Void> postSessionInput(@ModelAttribute InputSessionModalDto inputSessionModalDto) {
                return client.post()
                                .uri("/api/v1/sessions/response")
                                .bodyValue(inputSessionModalDto)
                                .retrieve()
                                .bodyToMono(Void.class);
        }

        @PostMapping("/stop")
        public Mono<ResponseEntity<UUID>> postSessionStop() {
                return client.post()
                                .uri("/api/v1/sessions/stop")
                                .retrieve()
                                .bodyToMono(UUID.class)
                                .map(ResponseEntity::ok);
        }

        @GetMapping("/free-sessions")
        public Flux<SessionDTO> freeSessions() {
                return client.get()
                                .uri("/api/v1/sessions/free-sessions")
                                .retrieve()
                                .bodyToFlux(SessionDTO.class);
        }

        @GetMapping("/active-stage")
        public Mono<ResponseEntity<OperationSessionDTO>> getActiveStage() {
                return client.get()
                                .uri("/api/v1/sessions/active-stage")
                                .retrieve()
                                .toEntity(OperationSessionDTO.class);
        }
}
