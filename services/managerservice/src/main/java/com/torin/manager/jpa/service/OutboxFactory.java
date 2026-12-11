package com.torin.manager.jpa.service;

import java.time.Instant;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.torin.manager.dto.AggregateType;
import com.torin.manager.dto.EventType;
import com.torin.manager.jpa.common.TraceContextSerializer;
import com.torin.manager.jpa.entity.OutboxMessage;

import tools.jackson.databind.json.JsonMapper;

@Component
public class OutboxFactory {

    private final JsonMapper jsonMapper;

    public OutboxFactory(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    public OutboxMessage create(EventType type, AggregateType aggregateType, String aggregateId, Object payload) {

        OutboxMessage message = new OutboxMessage();

        message.setAggregateType(aggregateType);

        message.setAggregateId(aggregateId);

        message.setType(type);

        message.setPayload(jsonMapper.valueToTree(payload));

        Map<String, String> traceContext = TraceContextSerializer.serializeCurrentContext();

        message.setTraceparent(traceContext.get("traceparent"));

        message.setCreatedAt(Instant.now());

        return message;
    }
}
