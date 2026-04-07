package com.citybus.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "parsed_record_audit")
public class ParsedRecordAudit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private ParsedRecord record;

    @ManyToOne(optional = false)
    private CleaningRule rule;

    @Column(nullable = false)
    private String result;

    @Column(nullable = false)
    private OffsetDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ParsedRecord getRecord() {
        return record;
    }

    public void setRecord(ParsedRecord record) {
        this.record = record;
    }

    public CleaningRule getRule() {
        return rule;
    }

    public void setRule(CleaningRule rule) {
        this.rule = rule;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
