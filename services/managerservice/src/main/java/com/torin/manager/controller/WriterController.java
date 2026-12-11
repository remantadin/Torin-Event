package com.torin.manager.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.torin.manager.dto.WriterDto;
import com.torin.manager.jpa.service.WriterService;

@RestController
@RequestMapping("api/v1/writer")
public class WriterController {
    private final WriterService writerService;

    public WriterController(WriterService writerService) {
        this.writerService = writerService;
    }

    @GetMapping("/online")
    public List<WriterDto> getWriterOnline() {
        return writerService.activeWriters();
    }
}
