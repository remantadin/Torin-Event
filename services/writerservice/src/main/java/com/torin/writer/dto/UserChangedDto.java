package com.torin.writer.dto;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor 
public class UserChangedDto {

    private Long id;

    private Long idUser;

    private String firstName;

    private String lastName;

    private String username;

    private String number;

    private String userPhoto;

    private Instant date;

    private String birthday;

    private String flags;

    private String flags2;

    private String flagsFull;

    private String flags2Full;

    private String about;

    private String botInfo;

    private Long personalChannelId;

    private String locationAddress;

    private Double locationLat;

    private Double locationLon;

    private Integer locationRadius;
}
