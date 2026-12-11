package com.torin.manager.dto;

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

    private HandlerCategory category;

    private Integer countGroup;

    private String nameHandler;

    private String workerId;

    private HandlerDesiredState desiredState;

    private HandlerActualState actualState;

    private Boolean operationInProgress;

    private Instant createdAt;

    private Instant updatedAt;

    private Instant routingcreatedAt;
}
