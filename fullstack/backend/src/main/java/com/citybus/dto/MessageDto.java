package com.citybus.dto;

import java.time.OffsetDateTime;

public class MessageDto {
    private Long id;
    private String category;
    private String content;
    private boolean read;
    private OffsetDateTime createdAt;

    public MessageDto(Long id, String category, String content, boolean read, OffsetDateTime createdAt) {
        this.id = id;
        this.category = category;
        this.content = content;
        this.read = read;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getCategory() {
        return category;
    }

    public String getContent() {
        return content;
    }

    public boolean isRead() {
        return read;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
