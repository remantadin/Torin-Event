package com.torin.gui.dto;

public record ErrorResponse(
        int status,
        String message
) {}
