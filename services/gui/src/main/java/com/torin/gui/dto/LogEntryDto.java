package com.torin.gui.dto;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class LogEntryDto {
    @JsonProperty("handler_id")
    private String handlerId;
    @JsonProperty("timestamp")
    private Instant timestamp;
    @JsonProperty("formatter_timestamp")
    public String formatterTimestamp;
    @JsonProperty("message")
    public String message;
    @JsonProperty("level")
    public String level;
    @JsonProperty("mode")
    public Integer mode;
    @JsonProperty("instance_id")
    private String instanceId;

    public LogEntryDto(String handlerId, Integer mode) {
        this.handlerId = handlerId;
        this.mode = mode;
    }
}
