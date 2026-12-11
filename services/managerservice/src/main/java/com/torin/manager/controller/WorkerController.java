package com.torin.manager.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.torin.manager.jpa.service.WorkerService;

@RestController
@RequestMapping("api/v1/worker")
public class WorkerController {
    private final WorkerService workerService;

    public WorkerController(WorkerService workerService) {
        this.workerService = workerService;
    }

    @GetMapping("/online")
    public Long getOnlineWorker() {
        return workerService.getOnlineWorkers();
    }
}
