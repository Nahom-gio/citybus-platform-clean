package com.citybus.repository;

import com.citybus.entity.WorkflowTask;
import com.citybus.entity.WorkflowTaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.List;

public interface WorkflowTaskRepository extends JpaRepository<WorkflowTask, Long> {
    List<WorkflowTask> findByAssigneeRoleAndStatus(String role, WorkflowTaskStatus status);
    List<WorkflowTask> findByStatusAndDueAtBefore(WorkflowTaskStatus status, OffsetDateTime time);
    List<WorkflowTask> findByInstanceId(Long instanceId);
}
