package com.torin.manager.elasticsearch.entity;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;
import org.springframework.data.elasticsearch.annotations.ValueConverter;

import com.torin.manager.elasticsearch.converter.InstantPropertyConverter;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(indexName = "logs_handlers_read")
public class LogHandler {

    @Id
    private String id;

    @Field(name = "level", type = FieldType.Keyword)
    private String level;

    @Field(name = "handler_id", type = FieldType.Keyword)
    private String handlerId;

    @Field(name = "instance_id", type = FieldType.Keyword)
    private String instanceId;

    @Field(name = "message", type = FieldType.Text)
    private String message;

    @Field(name = "timestamp", type = FieldType.Date)
    @ValueConverter (InstantPropertyConverter.class)
    private Instant timestamp;
}
