package com.torin.manager.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AccessHashDto(
        @JsonProperty("id_user") Long idUser,
        @JsonProperty("id_group") Long idGroup,
        @JsonProperty("hash") Long hash) {
}
