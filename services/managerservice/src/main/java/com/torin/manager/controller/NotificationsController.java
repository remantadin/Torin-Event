package com.torin.manager.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.torin.manager.dto.NotificationsDto;
import com.torin.manager.dto.NotificationsIdsDto;
import com.torin.manager.jpa.service.NotificationsService;

@RestController
@RequestMapping("api/v1/notifications")
public class NotificationsController {
    private final NotificationsService notificationsService;

    public NotificationsController(NotificationsService notificationsService) {
        this.notificationsService = notificationsService;
    }

    @GetMapping
    public List<NotificationsDto> getNotifications() {
        return notificationsService.getNotifications();
    }

    @PutMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void readNotifications(@RequestBody NotificationsIdsDto notificationsIds) {
        notificationsService.readNotifications(notificationsIds.ids());
    }
}
