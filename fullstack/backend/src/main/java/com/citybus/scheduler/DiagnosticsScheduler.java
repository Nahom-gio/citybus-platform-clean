package com.citybus.scheduler;

import com.citybus.service.DiagnosticsService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DiagnosticsScheduler {
    private final DiagnosticsService diagnosticsService;

    public DiagnosticsScheduler(DiagnosticsService diagnosticsService) {
        this.diagnosticsService = diagnosticsService;
    }

    @Scheduled(fixedDelayString = "PT5M")
    public void monitorQueue() {
        diagnosticsService.recordQueueBacklog(diagnosticsService.queueStats().getPending());
    }
}
