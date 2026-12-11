package com.torin.manager.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.torin.manager.dto.OperationSessionDTO;
import com.torin.manager.dto.ResponseSessionDTO;
import com.torin.manager.dto.SessionDTO;
import com.torin.manager.dto.SessionModalDTO;
import com.torin.manager.jpa.service.OperationService;
import com.torin.manager.jpa.service.SessionCommandService;
import com.torin.manager.jpa.service.SessionsService;

@RestController
@RequestMapping("/api/v1/sessions")
public class SessionController {

    private final SessionCommandService sessionCommandService;
    private final SessionsService sessionsService;
    private final OperationService operationService;

    public SessionController(SessionCommandService sessionCommandService, SessionsService sessionsService,
            OperationService operationService) {
        this.sessionCommandService = sessionCommandService;
        this.sessionsService = sessionsService;
        this.operationService = operationService;
    }

    @PostMapping("/start")
    public ResponseEntity<UUID> start(@RequestBody SessionModalDTO sessionModalDTO) {
        UUID operationId = sessionCommandService.start(sessionModalDTO);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(operationId);
    }

    @PostMapping("/stop")
    public ResponseEntity<UUID> stop() {
        return sessionCommandService.stop()
                .map(operationId -> ResponseEntity.status(HttpStatus.ACCEPTED).body(operationId))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/response")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void response(@RequestBody ResponseSessionDTO responseSessionDTO) {
        sessionCommandService.sessionResponse(responseSessionDTO);
    }

    @GetMapping("/free-sessions")
    public List<SessionDTO> findFreeSessions() {
        return sessionsService.findFreeSession();
    }

    @GetMapping("/active-stage")
    public ResponseEntity<OperationSessionDTO> getActiveStage() {
        return operationService.findActiveSessionStage()
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
