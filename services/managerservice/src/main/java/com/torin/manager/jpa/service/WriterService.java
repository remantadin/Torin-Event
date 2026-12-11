package com.torin.manager.jpa.service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.torin.manager.dto.AggregateType;
import com.torin.manager.dto.EventType;
import com.torin.manager.dto.NotificationsDto;
import com.torin.manager.dto.WriterDto;
import com.torin.manager.dto.WriterStatus;
import com.torin.manager.event.UiEvent;
import com.torin.manager.event.WriterHeartbeatEvent;
import com.torin.manager.event.data.WriterData;
import com.torin.manager.jpa.common.UiEventPublisher;
import com.torin.manager.jpa.entity.OutboxMessage;
import com.torin.manager.jpa.entity.Writer;
import com.torin.manager.jpa.port.OutboxPort;
import com.torin.manager.jpa.port.WriterPort;

import tools.jackson.databind.JsonNode;

@Service
public class WriterService {
    private static final Duration WRITER_TIMEOUT = Duration.ofSeconds(60);
    private final WriterPort writerPort;
    private final OutboxFactory outboxFactory;
    private final UiEventPublisher uiEventPublisher;
    private final OutboxPort outboxPort;
    private final NotificationsService notificationsService;

    public WriterService(WriterPort writerPort, OutboxFactory outboxFactory,
            UiEventPublisher uiEventPublisher, OutboxPort outboxPort, NotificationsService notificationsService) {
        this.writerPort = writerPort;
        this.outboxFactory = outboxFactory;
        this.uiEventPublisher = uiEventPublisher;
        this.outboxPort = outboxPort;
        this.notificationsService = notificationsService;
    }

    @Transactional(readOnly = true)
    public List<WriterDto> activeWriters() {
        return writerPort.findAllByStatus(WriterStatus.ONLINE).stream()
                .map(entity -> new WriterDto(entity.getWriterId())).toList();
    }

    public void publishMetric(JsonNode data) {
        uiEventPublisher.publish(new UiEvent(EventType.WRITER_METRIC, data));
    }

    @Transactional
    public void expiredHeartbeat() {
        Instant deadline = Instant.now().minus(WRITER_TIMEOUT);
        List<Writer> writers = writerPort.findByStatusAndLastHeartbeatBefore(WriterStatus.ONLINE, deadline);
        for (Writer writer : writers) {
            writer.setStatus(WriterStatus.OFFLINE);
            NotificationsDto notif = notificationsService.addNotifications(EventType.WRITER_OFFLINE,
                    writer.getWriterId());
            OutboxMessage outboxMessage = outboxFactory.create(EventType.WRITER_OFFLINE, AggregateType.ui_event,
                    writer.getWriterId(), new WriterData(writer.getWriterId()));
            OutboxMessage outboxMessageNotif = outboxFactory.create(
                    EventType.NOTIFICATION,
                    AggregateType.ui_event,
                    writer.getWriterId(), notif);

            outboxPort.persist(outboxMessageNotif);
            outboxPort.persist(outboxMessage);
        }
    }

    @Transactional
    public void handleHeartbeat(WriterHeartbeatEvent event) {

        WriterUpdate update = updateWriter(event);

        if (update.shouldPublishOnline()) {
            NotificationsDto notif = notificationsService.addNotifications(EventType.WRITER_ONLINE, event.writerId());
            OutboxMessage outboxMessage = outboxFactory.create(
                    EventType.WRITER_ONLINE,
                    AggregateType.ui_event,
                    event.writerId(),
                    new WriterData(event.writerId()));
            OutboxMessage outboxMessageNotif = outboxFactory.create(
                    EventType.NOTIFICATION,
                    AggregateType.ui_event,
                    event.writerId(), notif);

            outboxPort.persist(outboxMessageNotif);
            outboxPort.persist(outboxMessage);
        }
    }

    private WriterUpdate updateWriter(WriterHeartbeatEvent event) {

        Optional<Writer> writerOpt = writerPort.findByWriterIdForUpdate(event.writerId());

        Instant now = Instant.now();

        if (writerOpt.isPresent()) {
            Writer writer = writerOpt.get();

            boolean shouldPublishOnline = writer.getStatus() == WriterStatus.OFFLINE;

            writer.setLastHeartbeat(now);
            writer.setStatus(WriterStatus.ONLINE);

            return new WriterUpdate(writer, shouldPublishOnline);
        }

        Writer writer = new Writer();

        writer.setWriterId(event.writerId());
        writer.setStatus(WriterStatus.ONLINE);
        writer.setLastHeartbeat(now);

        writerPort.persist(writer);

        return new WriterUpdate(writer, true);
    }

    private record WriterUpdate(Writer writer, Boolean shouldPublishOnline) {
    }
}
