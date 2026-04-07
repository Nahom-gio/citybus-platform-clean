package com.citybus.service;

import com.citybus.dto.DiagnosticsAlertDto;
import com.citybus.dto.QueueStatsDto;
import com.citybus.entity.DiagnosticsReport;
import com.citybus.entity.MessageQueueEntry;
import com.citybus.entity.QueueStatus;
import com.citybus.repository.DiagnosticsReportRepository;
import com.citybus.repository.MessageQueueRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DiagnosticsService {
    private final DiagnosticsReportRepository diagnosticsReportRepository;
    private final MessageQueueRepository messageQueueRepository;
    private final ObjectMapper objectMapper;

    public DiagnosticsService(DiagnosticsReportRepository diagnosticsReportRepository,
                              MessageQueueRepository messageQueueRepository,
                              ObjectMapper objectMapper) {
        this.diagnosticsReportRepository = diagnosticsReportRepository;
        this.messageQueueRepository = messageQueueRepository;
        this.objectMapper = objectMapper;
    }

    public void recordSlowRequest(String path, long durationMs) {
        if (durationMs < 500) {
            return;
        }
        DiagnosticsReport report = new DiagnosticsReport();
        report.setType("SLOW_REQUEST");
        report.setSeverity("WARNING");
        report.setPayloadJson(writePayload(path, durationMs));
        report.setCreatedAt(OffsetDateTime.now());
        diagnosticsReportRepository.save(report);
    }

    public void recordQueueBacklog(long backlog) {
        if (backlog < 25) {
            return;
        }
        DiagnosticsReport report = new DiagnosticsReport();
        report.setType("QUEUE_BACKLOG");
        report.setSeverity("CRITICAL");
        report.setPayloadJson(writePayload("queue", backlog));
        report.setCreatedAt(OffsetDateTime.now());
        diagnosticsReportRepository.save(report);
    }

    public QueueStatsDto queueStats() {
        long pending = messageQueueRepository.countByStatus(QueueStatus.PENDING);
        long processing = messageQueueRepository.countByStatus(QueueStatus.PROCESSING);
        long failed = messageQueueRepository.countByStatus(QueueStatus.FAILED);
        return new QueueStatsDto(pending, processing, failed);
    }

    public List<DiagnosticsAlertDto> listAlerts() {
        return diagnosticsReportRepository.findAll().stream()
                .map(report -> new DiagnosticsAlertDto(report.getId(), report.getType(), report.getSeverity(),
                        report.getPayloadJson(), report.getCreatedAt()))
                .collect(Collectors.toList());
    }

    private String writePayload(Object key, Object value) {
        try {
            return objectMapper.writeValueAsString(java.util.Map.of("key", key, "value", value));
        } catch (Exception e) {
            return "{}";
        }
    }
}
