package com.torin.manager.elasticsearch.converter;

import java.time.Instant;

import org.springframework.data.elasticsearch.core.mapping.PropertyValueConverter;

public class InstantPropertyConverter implements PropertyValueConverter {

    @Override
    public Object read(Object value) {
        return Instant.parse(value.toString());
    }

    @Override
    public Object write(Object value) {
        return value.toString();
    }
}
