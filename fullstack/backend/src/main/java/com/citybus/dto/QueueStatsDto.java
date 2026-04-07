package com.citybus.dto;

public class QueueStatsDto {
    private long pending;
    private long processing;
    private long failed;

    public QueueStatsDto(long pending, long processing, long failed) {
        this.pending = pending;
        this.processing = processing;
        this.failed = failed;
    }

    public long getPending() {
        return pending;
    }

    public long getProcessing() {
        return processing;
    }

    public long getFailed() {
        return failed;
    }
}
