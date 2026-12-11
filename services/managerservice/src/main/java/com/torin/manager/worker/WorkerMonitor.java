package com.torin.manager.worker;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.torin.manager.jpa.service.WorkerService;

@Component
public class WorkerMonitor {
        private final WorkerService workerService;

        public WorkerMonitor(WorkerService workerService) {
                this.workerService = workerService;
        }

        @Scheduled(fixedDelay = 5_000)
        public void checkWorkers() {
                workerService.markOffline();
        }
}
