package com.torin.gui.dto;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HandlerViewDto {
    private Long id;

    private Long apiId;

    private String hash;

    private String phone;

    private String directoryForUserPhoto;

    private String directoryForMedia;

    private String category;

    private Integer countGroup;

    private String nameHandler;

    private HandlerDesiredState desiredState;

    private HandlerActualState actualState;

    private Instant createdAt;

    private Instant updatedAt;

    private Boolean operationInProgress;

    private String workerId;

    private String lastError;
}
