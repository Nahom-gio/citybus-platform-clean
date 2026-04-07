package com.citybus.scheduler;

import com.citybus.service.WorkflowService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class WorkflowEscalationScheduler {
    private final WorkflowService workflowService;

    public WorkflowEscalationScheduler(WorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @Scheduled(fixedDelayString = "PT1H")
    public void escalate() {
        workflowService.escalateOverdueTasks();
    }
}
