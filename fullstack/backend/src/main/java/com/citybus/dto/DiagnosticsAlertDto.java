package com.citybus.dto;

import java.time.OffsetDateTime;

public class DiagnosticsAlertDto {
    private Long id;
    private String type;
    private String severity;
    private String payload;
    private OffsetDateTime createdAt;

    public DiagnosticsAlertDto(Long id, String type, String severity, String payload, OffsetDateTime createdAt) {
        this.id = id;
        this.type = type;
        this.severity = severity;
        this.payload = payload;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String getSeverity() {
        return severity;
    }

    public String getPayload() {
        return payload;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
