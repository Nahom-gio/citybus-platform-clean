package com.citybus.dto;

import java.time.OffsetDateTime;

public class WorkflowTaskDto {
    private Long id;
    private Long instanceId;
    private String nodeKey;
    private String status;
    private OffsetDateTime dueAt;
    private boolean escalated;
    private String traceId;

    public WorkflowTaskDto(Long id, Long instanceId, String nodeKey, String status, OffsetDateTime dueAt, boolean escalated, String traceId) {
        this.id = id;
        this.instanceId = instanceId;
        this.nodeKey = nodeKey;
        this.status = status;
        this.dueAt = dueAt;
        this.escalated = escalated;
        this.traceId = traceId;
    }

    public Long getId() {
        return id;
    }

    public Long getInstanceId() {
        return instanceId;
    }

    public String getNodeKey() {
        return nodeKey;
    }

    public String getStatus() {
        return status;
    }

    public OffsetDateTime getDueAt() {
        return dueAt;
    }

    public boolean isEscalated() {
        return escalated;
    }

    public String getTraceId() {
        return traceId;
    }
}
