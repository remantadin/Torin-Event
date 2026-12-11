package com.torin.manager.dto;

public record NotificationsDto(
        Long id,
        String type,
        String message,
        String formattedDate
) {
}
