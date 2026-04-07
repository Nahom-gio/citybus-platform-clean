package com.citybus.repository;

import com.citybus.entity.WorkflowAction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkflowActionRepository extends JpaRepository<WorkflowAction, Long> {
}
