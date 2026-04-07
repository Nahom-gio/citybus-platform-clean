package com.citybus.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "parsed_records")
public class ParsedRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private SourceImport sourceImport;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String rawPayload;

    @Column(columnDefinition = "TEXT")
    private String cleanedPayload;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private OffsetDateTime processedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public SourceImport getSourceImport() {
        return sourceImport;
    }

    public void setSourceImport(SourceImport sourceImport) {
        this.sourceImport = sourceImport;
    }

    public String getRawPayload() {
        return rawPayload;
    }

    public void setRawPayload(String rawPayload) {
        this.rawPayload = rawPayload;
    }

    public String getCleanedPayload() {
        return cleanedPayload;
    }

    public void setCleanedPayload(String cleanedPayload) {
        this.cleanedPayload = cleanedPayload;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public OffsetDateTime getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(OffsetDateTime processedAt) {
        this.processedAt = processedAt;
    }
}
