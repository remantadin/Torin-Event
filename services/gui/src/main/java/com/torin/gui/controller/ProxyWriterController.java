package com.torin.gui.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.torin.gui.dto.WriterDto;
import com.torin.gui.service.HomeService;

import reactor.core.publisher.Flux;

@RestController
@RequestMapping("api/v1/writer")
public class ProxyWriterController {
    private final HomeService homeService;

    public ProxyWriterController(HomeService homeService) {
        this.homeService = homeService;
    }

    @GetMapping("/online")
    public Flux<WriterDto> getOnline() {
        return homeService.getWriterOnline();
    }
}
