package com.torin.manager.service;

import org.springframework.stereotype.Service;

import com.torin.manager.event.HandlerFailedEvent;
import com.torin.manager.event.HandlerStartedEvent;
import com.torin.manager.event.HandlerStoppedEvent;
import com.torin.manager.event.SessionEvent;
import com.torin.manager.event.WorkerHeartbeatEvent;
import com.torin.manager.event.WorkerRegisteredEvent;
import com.torin.manager.event.WriterHeartbeatEvent;
import com.torin.manager.jpa.service.HandlerEventService;
import com.torin.manager.jpa.service.SessionEventService;
import com.torin.manager.jpa.service.WorkerService;
import com.torin.manager.jpa.service.WriterService;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Service
public class EventService {

        private final JsonMapper jsonMapper;
        private final HandlerEventService handlerEventService;
        private final WorkerService workerService;
        private final WriterService writerService;
        private final SessionEventService sessionEventService;

        public EventService(JsonMapper jsonMapper, HandlerEventService handlerEventService,
                        WorkerService workerService, SessionEventService sessionEventService,
                        WriterService writerService) {
                this.jsonMapper = jsonMapper;
                this.handlerEventService = handlerEventService;
                this.workerService = workerService;
                this.sessionEventService = sessionEventService;
                this.writerService = writerService;
        }

        public void handle(String json) {

                JsonNode node = jsonMapper.readTree(json);

                String type = node.get("type").asString();

                switch (type) {

                        case "HANDLER_STARTED" -> {
                                HandlerStartedEvent event = jsonMapper.treeToValue(
                                                node.get("payload"),
                                                HandlerStartedEvent.class);

                                handlerEventService
                                                .handleStarted(event);
                        }

                        case "HANDLER_STOPPED" -> {
                                HandlerStoppedEvent event = jsonMapper.treeToValue(
                                                node.get("payload"),
                                                HandlerStoppedEvent.class);

                                handlerEventService
                                                .handleStopped(event);
                        }

                        case "HANDLER_FAILED" -> {
                                HandlerFailedEvent event = jsonMapper.treeToValue(
                                                node.get("payload"),
                                                HandlerFailedEvent.class);

                                handlerEventService
                                                .handleFailed(event);
                        }

                        case "REGISTERED_WORKER" -> {
                                WorkerRegisteredEvent event = jsonMapper.treeToValue(
                                                node.get("payload"),
                                                WorkerRegisteredEvent.class);

                                workerService.registerWorker(event);
                        }

                        case "HEARTBEAT_WORKER" -> {
                                WorkerHeartbeatEvent event = jsonMapper.treeToValue(
                                                node.get("payload"),
                                                WorkerHeartbeatEvent.class);

                                workerService.handleHeartbeat(event);
                        }

                        case "HEARTBEAT_WRITER" -> {
                                WriterHeartbeatEvent event = jsonMapper.treeToValue(
                                                node.get("payload"),
                                                WriterHeartbeatEvent.class);

                                writerService.handleHeartbeat(event);
                        }

                        case "METRIC_WRITER" -> {
                                writerService.publishMetric(node.get("payload"));
                        }

                        case "SESSION_FAILED" -> {
                                SessionEvent event = jsonMapper.treeToValue(
                                                node.get("payload"),
                                                SessionEvent.class);

                                sessionEventService.handleSessionFailed(event);
                        }

                        case "SESSION_SUCCESS" -> {
                                SessionEvent event = jsonMapper.treeToValue(
                                                node.get("payload"),
                                                SessionEvent.class);

                                sessionEventService.handleSessionSuccess(event);
                        }

                        case "SESSION_CANCELED" -> {
                                SessionEvent event = jsonMapper.treeToValue(
                                                node.get("payload"),
                                                SessionEvent.class);

                                sessionEventService.handleSessionCanceled(event);
                        }

                        case "SESSION_REQUEST" -> {
                                SessionEvent event = jsonMapper.treeToValue(
                                                node.get("payload"),
                                                SessionEvent.class);

                                sessionEventService.handleSessionRequest(event);
                        }

                        case "SESSION_QR_CODE" -> {
                                SessionEvent event = jsonMapper.treeToValue(
                                                node.get("payload"),
                                                SessionEvent.class);

                                sessionEventService.handleSessionQRCode(event);
                        }
                        default -> {
                        }
                }
        }
}
