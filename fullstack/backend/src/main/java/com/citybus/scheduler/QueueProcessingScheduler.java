package com.citybus.scheduler;

import com.citybus.service.QueueService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class QueueProcessingScheduler {
    private final QueueService queueService;

    public QueueProcessingScheduler(QueueService queueService) {
        this.queueService = queueService;
    }

    @Scheduled(fixedDelayString = "PT30S")
    public void processQueue() {
        queueService.processPending();
    }
}
