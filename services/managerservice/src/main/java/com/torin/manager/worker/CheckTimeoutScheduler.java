package com.torin.manager.worker;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.torin.manager.jpa.service.OperationService;


@Component 
public class CheckTimeoutScheduler {
    private final OperationService operationService;

    public CheckTimeoutScheduler(OperationService operationService) {
        this.operationService = operationService;
    }

    @Scheduled(fixedDelay = 5_000)
    public void checkTimeouts() {

        operationService.timeout();
    }
}
