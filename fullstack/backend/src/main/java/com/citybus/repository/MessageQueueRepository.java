package com.citybus.repository;

import com.citybus.entity.MessageQueueEntry;
import com.citybus.entity.QueueStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.List;

public interface MessageQueueRepository extends JpaRepository<MessageQueueEntry, Long> {
    List<MessageQueueEntry> findTop20ByStatusAndNextAttemptAtBeforeOrderByNextAttemptAtAsc(QueueStatus status, OffsetDateTime now);
    long countByStatus(QueueStatus status);
}
