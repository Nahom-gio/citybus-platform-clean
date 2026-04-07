package com.citybus.service;

import com.citybus.entity.MessageQueueEntry;
import com.citybus.entity.QueueStatus;
import com.citybus.repository.MessageQueueRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class QueueService {
    private static final Logger log = LoggerFactory.getLogger(QueueService.class);

    private final MessageQueueRepository messageQueueRepository;
    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    public QueueService(MessageQueueRepository messageQueueRepository,
                        NotificationService notificationService,
                        ObjectMapper objectMapper) {
        this.messageQueueRepository = messageQueueRepository;
        this.notificationService = notificationService;
        this.objectMapper = objectMapper;
    }

    public void enqueue(String eventType, Map<String, Object> payload, String traceId) {
        MessageQueueEntry entry = new MessageQueueEntry();
        entry.setEventType(eventType);
        entry.setStatus(QueueStatus.PENDING);
        entry.setRetries(0);
        entry.setNextAttemptAt(OffsetDateTime.now());
        entry.setTraceId(traceId != null ? traceId : UUID.randomUUID().toString());
        try {
            entry.setPayloadJson(objectMapper.writeValueAsString(payload));
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Invalid payload");
        }
        messageQueueRepository.save(entry);
    }

    @Transactional
    public void processPending() {
        List<MessageQueueEntry> entries = messageQueueRepository
                .findTop20ByStatusAndNextAttemptAtBeforeOrderByNextAttemptAtAsc(QueueStatus.PENDING, OffsetDateTime.now());
        for (MessageQueueEntry entry : entries) {
            try {
                entry.setStatus(QueueStatus.PROCESSING);
                Map payload = objectMapper.readValue(entry.getPayloadJson(), HashMap.class);
                handlePayload(entry.getEventType(), payload);
                entry.setStatus(QueueStatus.COMPLETED);
            } catch (Exception ex) {
                log.error("Queue processing failed", ex);
                entry.setRetries(entry.getRetries() + 1);
                entry.setStatus(QueueStatus.PENDING);
                entry.setNextAttemptAt(OffsetDateTime.now().plusMinutes(5));
                if (entry.getRetries() >= 5) {
                    entry.setStatus(QueueStatus.FAILED);
                }
            }
            messageQueueRepository.save(entry);
        }
    }

    @SuppressWarnings("unchecked")
    private void handlePayload(String eventType, Map<String, Object> payload) {
        if ("REMINDER_DUE".equals(eventType)) {
            Long userId = ((Number) payload.get("userId")).longValue();
            String message = (String) payload.getOrDefault("message", "Reminder ready");
            notificationService.createNotification(userId, "REMINDER", message, "LOW");
        } else if ("WORKFLOW_ESCALATION".equals(eventType)) {
            Long userId = ((Number) payload.get("userId")).longValue();
            notificationService.createNotification(userId, "WORKFLOW", "Workflow task escalated", "MEDIUM");
        }
    }
}
