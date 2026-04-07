package com.citybus.dto;

public class ParsedRecordDto {
    private Long id;
    private String rawPayload;
    private String cleanedPayload;
    private String status;

    public ParsedRecordDto(Long id, String rawPayload, String cleanedPayload, String status) {
        this.id = id;
        this.rawPayload = rawPayload;
        this.cleanedPayload = cleanedPayload;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public String getRawPayload() {
        return rawPayload;
    }

    public String getCleanedPayload() {
        return cleanedPayload;
    }

    public String getStatus() {
        return status;
    }
}
