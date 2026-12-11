package com.torin.gui.dto;

public record NotificationsDto(
        Long id,
        String type,
        String message,
        String formattedDate
) {
}
