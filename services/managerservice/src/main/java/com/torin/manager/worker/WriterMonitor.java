package com.torin.manager.worker;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.torin.manager.jpa.service.WriterService;

@Component
public class WriterMonitor {
    private final WriterService writerService;

    public WriterMonitor(WriterService writerService) {
        this.writerService = writerService;
    }

    @Scheduled(fixedDelay = 5_000)
    public void monitor() {
        writerService.expiredHeartbeat();
    }
}
