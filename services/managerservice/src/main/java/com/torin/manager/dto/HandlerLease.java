package com.torin.manager.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record HandlerLease(
        @JsonProperty("HandlerId") long handlerId
) {}
