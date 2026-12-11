package com.torin.writer.dto;

import java.time.Instant;

public record ChatDto(
        Long idUser,
        Long idGroup,
        Instant dateJoined
) {
}
