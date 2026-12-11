package com.torin.manager.jpa.common;

import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.propagation.TextMapPropagator;

import java.util.HashMap;
import java.util.Map;

public class TraceContextSerializer {

    private static final TextMapPropagator PROPAGATOR = GlobalOpenTelemetry.getPropagators().getTextMapPropagator();

    public static Map<String, String> serializeCurrentContext() {
        Map<String, String> carrier = new HashMap<>();

        PROPAGATOR.inject(Context.current(), carrier, Map::put);

        return carrier;
    }
}
